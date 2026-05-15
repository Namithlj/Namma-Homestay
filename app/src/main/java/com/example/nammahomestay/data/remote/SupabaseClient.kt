package com.example.nammahomestay.data.remote

import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.storage.Storage
import io.github.jan.supabase.postgrest.Postgrest

object SupabaseClient {
    val client = createSupabaseClient(
        supabaseUrl = "https://nbjchwilsxrkqeixjzmo.supabase.co",
        supabaseKey = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6Im5iamNod2lsc3hya3FlaXhqem1vIiwicm9sZSI6ImFub24iLCJpYXQiOjE3Nzg4NDgxODUsImV4cCI6MjA5NDQyNDE4NX0.7Hj14cp8LM5bI5wUrejednNgrG3a1zwY_onKR3SwV54"
    ) {
        install(Storage)
        install(Auth)
        install(Postgrest)
    }
}