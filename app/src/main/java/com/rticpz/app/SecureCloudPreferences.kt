package com.rticpz.app

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

/**
 * Encrypted at-rest storage for the owner cloud session and project client configuration.
 * The Supabase publishable/anon key is not a server secret, but refresh/access tokens are sensitive.
 */
internal object SecureCloudPreferences {
    private const val FILE_NAME = "rticpz_cloud_secure"
    private const val LEGACY_FILE_NAME = "rticpz_cloud_test"

    fun open(context: Context) = EncryptedSharedPreferences.create(
        context,
        FILE_NAME,
        MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build(),
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    ).also { encrypted ->
        migrateLegacy(context, encrypted)
    }

    private fun migrateLegacy(context: Context, encrypted: android.content.SharedPreferences) {
        val legacy = context.getSharedPreferences(LEGACY_FILE_NAME, Context.MODE_PRIVATE)
        if (legacy.all.isEmpty()) return
        synchronized(this) {
            if (legacy.all.isEmpty()) return
            val editor = encrypted.edit()
            legacy.all.forEach { (key, value) ->
                when (value) {
                    is String -> if (!encrypted.contains(key)) editor.putString(key, value)
                    is Boolean -> if (!encrypted.contains(key)) editor.putBoolean(key, value)
                    is Int -> if (!encrypted.contains(key)) editor.putInt(key, value)
                    is Long -> if (!encrypted.contains(key)) editor.putLong(key, value)
                    is Float -> if (!encrypted.contains(key)) editor.putFloat(key, value)
                }
            }
            check(editor.commit()) { "Could not migrate encrypted cloud preferences." }
            check(legacy.edit().clear().commit()) { "Could not clear legacy cloud preferences." }
        }
    }
}
