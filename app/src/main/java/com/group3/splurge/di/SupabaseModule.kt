package com.group3.splurge.di

import com.group3.splurge.BuildConfig
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.storage.Storage
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object SupabaseModule {

    @Provides
    @Singleton
    fun provideSupabaseClient(): SupabaseClient {
        val rawUrl = BuildConfig.SUPABASE_URL.trim()
        val anonKey = BuildConfig.SUPABASE_ANON_KEY.trim()
        require(rawUrl.isNotBlank()) {
            "SUPABASE_URL is missing in the installed build. Add it to local.properties, " +
                "then use Build → Rebuild Project (not only Run)."
        }
        require(anonKey.isNotBlank()) {
            "SUPABASE_ANON_KEY is missing in the installed build. Add it to local.properties, " +
                "then use Build → Rebuild Project (not only Run)."
        }

        val supabaseUrl = rawUrl
            .removeSuffix("/")
            .replace(Regex("/rest/v1/?$"), "")

        return createSupabaseClient(
            supabaseUrl = supabaseUrl,
            supabaseKey = anonKey
        ) {
            install(Auth) {
                // Offline cold start: auto-refresh can clear the session when there is no network.
                alwaysAutoRefresh = false
                autoLoadFromStorage = true
                autoSaveToStorage = true
            }
            install(Postgrest)
            install(Storage)
        }
    }
}
