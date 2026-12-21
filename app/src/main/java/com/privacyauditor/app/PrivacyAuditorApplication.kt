package com.privacyauditor.app

import android.app.Application
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.gotrue.Auth
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.storage.Storage
import io.github.jan.supabase.realtime.Realtime
import io.github.jan.supabase.functions.Functions

class PrivacyAuditorApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        try {
            createSupabaseClient(
                supabaseUrl = "https://placeholder.supabase.co",
                supabaseKey = "placeholder-key"
            ) {
                install(Auth)
                install(Postgrest)
                install(Storage)
                install(Realtime)
                install(Functions)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
