package org.mobile.resort.core.session

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.security.GeneralSecurityException
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import kotlinx.serialization.json.Json
import org.mobile.resort.core.model.Role

interface SecureSessionStore {
    fun load(): Session?

    fun save(session: Session?)
}

class AndroidSecureSessionStore(context: Context) : SecureSessionStore {
    private val preferences = context.getSharedPreferences("authenticated_session", Context.MODE_PRIVATE)

    override fun load(): Session? {
        val encrypted = preferences.getString("session", null) ?: return null
        return try {
            val bytes = Base64.decode(encrypted, Base64.NO_WRAP)
            if (bytes.size <= IV_SIZE) return null
            val key = keyStore().getKey(KEY_ALIAS, null) as? SecretKey ?: return null
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(128, bytes.copyOfRange(0, IV_SIZE)))
            val data =
                Json.decodeFromString<List<String>>(
                    cipher.doFinal(bytes, IV_SIZE, bytes.size - IV_SIZE).decodeToString()
                )
            require(data.size == 4)
            Session(data[0], data[1], Role.valueOf(data[2]), data[3])
        } catch (_: GeneralSecurityException) {
            save(null)
            null
        } catch (_: IllegalArgumentException) {
            save(null)
            null
        }
    }

    override fun save(session: Session?) {
        val token = session?.accessToken
        if (session == null || token == null) {
            preferences.edit().remove("session").apply()
            return
        }
        try {
            val key =
                keyStore().getKey(KEY_ALIAS, null) as? SecretKey
                    ?: KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
                        .apply {
                            init(
                                KeyGenParameterSpec.Builder(
                                        KEY_ALIAS,
                                        KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT,
                                    )
                                    .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                                    .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                                    .build()
                            )
                        }
                        .generateKey()
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.ENCRYPT_MODE, key)
            check(cipher.iv.size == IV_SIZE)
            val data = Json.encodeToString(listOf(session.userId, session.fullName, session.role.name, token))
            val packed = cipher.iv + cipher.doFinal(data.encodeToByteArray())
            preferences.edit().putString("session", Base64.encodeToString(packed, Base64.NO_WRAP)).apply()
        } catch (_: GeneralSecurityException) {
            preferences.edit().remove("session").apply()
        }
    }

    private fun keyStore() = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }

    private companion object {
        const val KEY_ALIAS = "resort-authenticated-session"
        const val TRANSFORMATION = "AES/GCM/NoPadding"
        const val IV_SIZE = 12
    }
}
