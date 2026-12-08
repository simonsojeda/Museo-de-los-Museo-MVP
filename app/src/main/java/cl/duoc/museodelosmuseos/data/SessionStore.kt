package cl.duoc.museodelosmuseos.data

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import java.security.KeyStore
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey

interface Session {
    val token: String?
    fun update(value: String?)
}

/** Android Keystore conserva la clave. Preferencias conserva únicamente el token cifrado. */
class SessionStore(context: Context) : Session {
    private val preferences = context.getSharedPreferences("museo_gateway_session", Context.MODE_PRIVATE)
    private val alias = "museo.gateway.session"

    @Volatile
    override var token: String? = read()
        private set

    override fun update(value: String?) {
        if (value == null) {
            token = null
            preferences.edit().clear().apply()
            return
        }
        val encrypted = SessionCipher.encrypt(key(), value)
        preferences.edit()
            .putString("iv", encrypted.iv)
            .putString("token", encrypted.token)
            .apply()
        token = value
    }

    private fun read(): String? {
        val encrypted = preferences.getString("token", null) ?: return null
        val iv = preferences.getString("iv", null) ?: return null
        return try {
            SessionCipher.decrypt(key(), EncryptedSession(encrypted, iv))
        } catch (_: java.security.GeneralSecurityException) {
            preferences.edit().clear().apply()
            null
        } catch (_: IllegalArgumentException) {
            preferences.edit().clear().apply()
            null
        }
    }

    private fun key(): SecretKey {
        val store = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        (store.getKey(alias, null) as? SecretKey)?.let { return it }
        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
        val options = KeyGenParameterSpec.Builder(alias, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .build()
        generator.init(options)
        return generator.generateKey()
    }
}
