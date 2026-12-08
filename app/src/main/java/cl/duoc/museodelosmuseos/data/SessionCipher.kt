package cl.duoc.museodelosmuseos.data

import java.util.Base64
import javax.crypto.Cipher
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

internal data class EncryptedSession(val token: String, val iv: String)

internal object SessionCipher {
    private const val transformation = "AES/GCM/NoPadding"

    fun encrypt(key: SecretKey, token: String): EncryptedSession {
        val cipher = Cipher.getInstance(transformation)
        cipher.init(Cipher.ENCRYPT_MODE, key)
        val encoder = Base64.getEncoder()
        return EncryptedSession(encoder.encodeToString(cipher.doFinal(token.toByteArray(Charsets.UTF_8))),
            encoder.encodeToString(cipher.iv))
    }

    fun decrypt(key: SecretKey, session: EncryptedSession): String {
        val decoder = Base64.getDecoder()
        val cipher = Cipher.getInstance(transformation)
        cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(128, decoder.decode(session.iv)))
        return cipher.doFinal(decoder.decode(session.token)).toString(Charsets.UTF_8)
    }
}
