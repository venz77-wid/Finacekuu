package com.example.financeku.Supabase

import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.storage.Storage
import io.github.jan.supabase.realtime.Realtime

val supabase = createSupabaseClient(
    supabaseUrl = "https://guovylfzvfbrugqkbtwh.supabase.co",
    supabaseKey = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6Imd1b3Z5bGZ6dmZicnVncWtidHdoIiwicm9sZSI6ImFub24iLCJpYXQiOjE3NzgzNzcwNzksImV4cCI6MjA5Mzk1MzA3OX0.YrL96EEnB6TMqKMH5x9f4UZEfBxi9v2O-9UdsvS3lWM"
) {
    install(Auth)
    install(Postgrest)
    install(Storage)
    install(Realtime) // hapus jika tidak dipakai
}