package com.rticpz.app

/**
 * Public client configuration for the RTICPZ Supabase project.
 *
 * The project URL is not a secret. Keep the publishable/anon key configurable
 * through the private cloud screen until the correct project key is supplied.
 * Never place a service_role key or database password in the Android app.
 */
internal object SupabaseConfig {
    const val SUPABASE_URL = "https://yoetvqnwgyzrbmhrsuen.supabase.co"
    const val SUPABASE_PUBLISHABLE_KEY = ""
}
