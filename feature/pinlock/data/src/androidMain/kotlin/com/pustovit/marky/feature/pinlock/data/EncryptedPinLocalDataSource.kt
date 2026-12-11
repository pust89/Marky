package com.pustovit.marky.feature.pinlock.data

import android.content.Context
import android.content.SharedPreferences
import android.util.Base64
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

internal class EncryptedPinLocalDataSource(
    context: Context,
) : PinLocalDataSource {
    private val appContext = context.applicationContext
    private var preferences: SharedPreferences? = null

    override fun read(): PinStoredBytes {
        return try {
            val encoded = open().getString(RECORD_KEY, null)
            if (encoded == null) {
                PinStoredBytes(bytes = null, unreadable = false)
            } else {
                PinStoredBytes(
                    bytes = Base64.decode(encoded, Base64.NO_WRAP),
                    unreadable = false,
                )
            }
        } catch (_: Exception) {
            PinStoredBytes(bytes = null, unreadable = true)
        }
    }

    override fun write(bytes: ByteArray) {
        val encoded = Base64.encodeToString(bytes, Base64.NO_WRAP)
        val written = open().edit().putString(RECORD_KEY, encoded).commit()
        check(written) { "Pin lock record was not written" }
    }

    override fun clear() {
        val cleared = open().edit().remove(RECORD_KEY).commit()
        check(cleared) { "Pin lock record was not cleared" }
    }

    private fun open(): SharedPreferences {
        preferences?.let { return it }
        val created = createEncryptedPreferences(appContext)
        preferences = created
        return created
    }

    private companion object {
        const val FILE_NAME = "pin_lock"
        const val RECORD_KEY = "record"

        @Suppress("DEPRECATION")
        fun createEncryptedPreferences(context: Context): SharedPreferences {
            val masterKey = MasterKey.Builder(context)
                .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                .build()
            return EncryptedSharedPreferences.create(
                context,
                FILE_NAME,
                masterKey,
                EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM,
            )
        }
    }
}
