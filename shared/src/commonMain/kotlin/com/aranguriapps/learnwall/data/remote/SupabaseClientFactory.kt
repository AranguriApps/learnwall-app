package com.aranguriapps.learnwall.data.remote

import com.aranguriapps.learnwall.BuildKonfig
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.functions.Functions
import io.github.jan.supabase.logging.LogLevel
import io.github.jan.supabase.postgrest.Postgrest

/**
 * Creates the single Supabase client of the app. The URL and publishable key are public by design:
 * row level security protects the data. The session is persisted with multiplatform-settings on every target.
 */
fun createLearnWallSupabaseClient(): SupabaseClient =
    createSupabaseClient(
        supabaseUrl = BuildKonfig.SUPABASE_URL,
        supabaseKey = BuildKonfig.SUPABASE_PUBLISHABLE_KEY,
    ) {
        defaultLogLevel = LogLevel.ERROR
        install(Auth)
        install(Postgrest)
        install(Functions)
    }
