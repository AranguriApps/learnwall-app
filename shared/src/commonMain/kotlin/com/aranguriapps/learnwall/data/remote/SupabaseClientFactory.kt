package com.aranguriapps.learnwall.data.remote

import com.aranguriapps.learnwall.BuildKonfig
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.annotations.SupabaseInternal
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.functions.Functions
import io.github.jan.supabase.logging.LogLevel
import io.github.jan.supabase.postgrest.Postgrest
import io.ktor.client.plugins.HttpTimeout
import kotlin.time.Duration.Companion.seconds

private val REQUEST_TIMEOUT = 60.seconds

/**
 * Creates the single Supabase client of the app. The URL and publishable key are public by design:
 * row level security protects the data. The session is persisted with multiplatform-settings on every target.
 */
@OptIn(SupabaseInternal::class)
fun createLearnWallSupabaseClient(): SupabaseClient =
    createSupabaseClient(
        supabaseUrl = BuildKonfig.SUPABASE_URL,
        supabaseKey = BuildKonfig.SUPABASE_PUBLISHABLE_KEY,
    ) {
        defaultLogLevel = LogLevel.ERROR
        // Generating a study guide with AI can take 20-30 seconds; the default is 10.
        requestTimeout = REQUEST_TIMEOUT
        // The engines have their own read timeouts (10 seconds on OkHttp), so the socket timeout is raised too.
        httpConfig {
            install(HttpTimeout) {
                requestTimeoutMillis = REQUEST_TIMEOUT.inWholeMilliseconds
                socketTimeoutMillis = REQUEST_TIMEOUT.inWholeMilliseconds
            }
        }
        install(Auth)
        install(Postgrest)
        install(Functions)
    }
