// Builds an AI study guide from a student's own notes on one subject.
// The Gemini key only lives in this function's secrets; the app calls it with the user's JWT.
import { createClient } from "jsr:@supabase/supabase-js@2";

const MAX_ENTRIES = 200;
const MIN_ENTRIES = 3;
const DAILY_LIMIT = 10;
const TIMEOUT_MS = 30_000;
const DATE = /^\d{4}-\d{2}-\d{2}$/;
const UUID = /^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$/i;

const cors = {
  "Access-Control-Allow-Origin": "*",
  "Access-Control-Allow-Headers": "authorization, x-client-info, apikey, content-type",
  "Access-Control-Allow-Methods": "POST, OPTIONS",
};

const json = (status: number, body: unknown) =>
  new Response(JSON.stringify(body), { status, headers: { ...cors, "Content-Type": "application/json" } });

const error = (status: number, message: string) => json(status, { error: message });

const pair = (a: string, b: string) => ({
  type: "OBJECT",
  properties: { [a]: { type: "STRING" }, [b]: { type: "STRING" } },
  required: [a, b],
});

const responseSchema = {
  type: "OBJECT",
  properties: {
    summary: { type: "STRING" },
    keyConcepts: { type: "ARRAY", items: pair("title", "explanation") },
    glossary: { type: "ARRAY", items: pair("term", "definition") },
    quiz: { type: "ARRAY", items: pair("question", "answer") },
    openQuestions: { type: "ARRAY", items: pair("question", "hint") },
  },
  required: ["summary", "keyConcepts", "glossary", "quiz", "openQuestions"],
};

type Guide = {
  summary: string;
  keyConcepts: { title: string; explanation: string }[];
  glossary: { term: string; definition: string }[];
  quiz: { question: string; answer: string }[];
  openQuestions: { question: string; hint: string }[];
};

function isValidGuide(value: unknown): value is Guide {
  const g = value as Guide;
  const strings = (items: unknown, keys: string[], min: number) =>
    Array.isArray(items) && items.length >= min &&
    items.every((item) => keys.every((k) => typeof item?.[k] === "string" && item[k].length > 0));
  return typeof g?.summary === "string" && g.summary.length > 40 &&
    strings(g.keyConcepts, ["title", "explanation"], 2) &&
    strings(g.glossary, ["term", "definition"], 2) &&
    strings(g.quiz, ["question", "answer"], 3) &&
    strings(g.openQuestions, ["question", "hint"], 0);
}

async function callGemini(system: string, user: string): Promise<Guide | null> {
  const key = Deno.env.get("GEMINI_API_KEY");
  const model = Deno.env.get("GEMINI_MODEL") ?? "gemini-flash-latest";
  const controller = new AbortController();
  const timer = setTimeout(() => controller.abort(), TIMEOUT_MS);
  try {
    const response = await fetch(
      `https://generativelanguage.googleapis.com/v1beta/models/${model}:generateContent`,
      {
        method: "POST",
        signal: controller.signal,
        headers: { "Content-Type": "application/json", "x-goog-api-key": key ?? "" },
        body: JSON.stringify({
          systemInstruction: { parts: [{ text: system }] },
          contents: [{ role: "user", parts: [{ text: user }] }],
          generationConfig: { temperature: 0.4, responseMimeType: "application/json", responseSchema },
        }),
      },
    );
    if (!response.ok) {
      console.error("Gemini error", response.status, await response.text());
      return null;
    }
    const data = await response.json();
    const text = data?.candidates?.[0]?.content?.parts?.map((p: { text?: string }) => p.text ?? "").join("") ?? "";
    const parsed = JSON.parse(text);
    return isValidGuide(parsed) ? parsed : null;
  } catch (e) {
    console.error("Gemini call failed", e);
    return null;
  } finally {
    clearTimeout(timer);
  }
}

Deno.serve(async (req) => {
  if (req.method === "OPTIONS") return new Response("ok", { headers: cors });
  if (req.method !== "POST") return error(405, "Only POST is allowed.");

  const admin = createClient(Deno.env.get("SUPABASE_URL")!, Deno.env.get("SUPABASE_SERVICE_ROLE_KEY")!);
  const token = req.headers.get("Authorization")?.replace(/^Bearer\s+/i, "") ?? "";
  const { data: auth, error: authError } = await admin.auth.getUser(token);
  if (authError || !auth?.user) return error(401, "Please sign in again.");
  const userId = auth.user.id;

  let body: { subjectId?: string; fromDate?: string; toDate?: string };
  try {
    body = await req.json();
  } catch {
    return error(400, "Invalid JSON body.");
  }
  const { subjectId, fromDate, toDate } = body;
  if (!subjectId || !UUID.test(subjectId)) return error(400, "subjectId must be a UUID.");
  if ((fromDate && !DATE.test(fromDate)) || (toDate && !DATE.test(toDate))) {
    return error(400, "Dates must use the YYYY-MM-DD format.");
  }

  const { data: subject } = await admin.from("subjects").select("id, name, user_id").eq("id", subjectId).maybeSingle();
  if (!subject) return error(404, "Subject not found.");
  if (subject.user_id !== userId) return error(403, "This subject belongs to someone else.");

  const since = new Date(Date.now() - 24 * 60 * 60 * 1000).toISOString();
  const { count } = await admin.from("study_guides").select("id", { count: "exact", head: true })
    .eq("user_id", userId).gte("created_at", since);
  if ((count ?? 0) >= DAILY_LIMIT) {
    return error(429, "You've generated a lot of guides today. Try again tomorrow or open the compendium.");
  }

  let query = admin.from("entries").select("entry_date, content, open_question, confidence")
    .eq("subject_id", subjectId).order("entry_date", { ascending: true }).limit(MAX_ENTRIES);
  if (fromDate) query = query.gte("entry_date", fromDate);
  if (toDate) query = query.lte("entry_date", toDate);
  const { data: entries, error: entriesError } = await query;
  if (entriesError) return error(500, "Could not read your entries.");
  if (!entries || entries.length < MIN_ENTRIES) {
    return error(422, "Log at least 3 entries in this subject to generate a study guide.");
  }
  if (!Deno.env.get("GEMINI_API_KEY")) return error(503, "The AI study guide is not available right now.");

  const system = `You are a study coach for a university student preparing for an exam in "${subject.name}". ` +
    "Build a study guide using ONLY the student's own daily notes below. Do not introduce topics that are not in the notes. " +
    'If a note contains a factual mistake, explain the correct idea in the relevant key concept and start that sentence with "Note:". ' +
    "Prioritize topics where the student's confidence was low (1-2) in the quiz. " +
    "For each open question the student wrote, give a short hint that guides them to the answer without fully solving it. " +
    "Write in clear, friendly English. The summary has 120-200 words. Give 4-8 key concepts (2-3 sentences each), " +
    "5-12 glossary terms (1 sentence each), 6-10 quiz questions and at most 8 open questions. Return JSON that matches the schema.";
  const user = entries.map((e) =>
    `[${e.entry_date}] (confidence ${e.confidence}/5) ${e.content}` + (e.open_question ? ` | Unclear: ${e.open_question}` : "")
  ).join("\n");

  const guide = (await callGemini(system, user)) ?? (await callGemini(system, user));
  if (!guide) return error(502, "The AI could not build your guide this time. Try again in a moment.");

  const from = entries[0].entry_date;
  const to = entries[entries.length - 1].entry_date;
  const { data: saved, error: saveError } = await admin.from("study_guides").insert({
    user_id: userId,
    subject_id: subjectId,
    from_date: from,
    to_date: to,
    entry_count: entries.length,
    content: guide,
  }).select("id, created_at").single();
  if (saveError || !saved) return error(500, "Could not save your study guide.");

  return json(200, {
    id: saved.id,
    createdAt: saved.created_at,
    entryCount: entries.length,
    fromDate: from,
    toDate: to,
    content: guide,
  });
});
