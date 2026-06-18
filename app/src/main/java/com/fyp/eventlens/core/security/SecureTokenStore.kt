package com.fyp.eventlens.core.security

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Stores OAuth tokens and other secrets in an AES-256 encrypted SharedPreferences
 * backed by a key in the Android Keystore. This satisfies the "encrypted local
 * storage" and "secure token handling" requirements — tokens never touch plain
 * SharedPreferences or the Room database.
 */
@Singleton
class SecureTokenStore @Inject constructor(
    @ApplicationContext context: Context,
) {
    private val prefs by lazy {
        val masterKey = MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()
        EncryptedSharedPreferences.create(
            context,
            FILE_NAME,
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM,
        )
    }

    fun saveAccessToken(account: String, token: String) =
        prefs.edit().putString(keyAccess(account), token).apply()

    fun getAccessToken(account: String): String? = prefs.getString(keyAccess(account), null)

    fun saveRefreshToken(account: String, token: String) =
        prefs.edit().putString(keyRefresh(account), token).apply()

    fun getRefreshToken(account: String): String? = prefs.getString(keyRefresh(account), null)

    fun clear(account: String) = prefs.edit()
        .remove(keyAccess(account))
        .remove(keyRefresh(account))
        .apply()

    fun clearAll() = prefs.edit().clear().apply()

    private fun keyAccess(account: String) = "access_$account"
    private fun keyRefresh(account: String) = "refresh_$account"

    private companion object {
        const val FILE_NAME = "secure_token_store"
    }
}
