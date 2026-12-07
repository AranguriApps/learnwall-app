# LearnWall — Contest essay

I'm Jonathan Aranguri, a Computer Science student in Argentina. Like many of my classmates, I started working as a
developer early in my degree. Working while studying taught me a lot, but my courses fell
behind during the semester, and I ended up cramming everything in the week before each exam. I passed, but a month later
most of it was gone.

Learning research explains why. The spacing effect shows that distributing study over time produces much better
long-term retention than cramming, and retrieval practice shows that recalling an idea and explaining it in your own
words strengthens memory more than re-reading it. I wanted a tool that turns those findings into a daily habit.

LearnWall is a social learning journal. Every day, students write a short note about what they learned in a course or
a self-study topic, rate their confidence and record what is still unclear. Their notes build a personal knowledge
wall, and every day the app brings back a few older notes with the text hidden, so students practice recalling them at
growing intervals. Logging earns points and
keeps a streak alive; missing a day costs points. Students follow classmates and compete on global and country
leaderboards that reward consistency, not volume. Before an exam, one tap turns a subject's notes into a compendium or
an AI study guide with a summary, key concepts, a glossary and a quiz built from the student's own words.

LearnWall is built with Kotlin Multiplatform and Compose Multiplatform, sharing the UI, navigation, view models and
domain logic across Android, iOS and desktop. It uses Koin, Ktor, kotlinx.serialization and kotlinx-datetime, with
Supabase for authentication, PostgreSQL with row-level security, and an Edge Function that calls Gemini.

Building it showed me how far a single Kotlin codebase can go, and I now log what I learn every day.
