package cl.duoc.museodelosmuseos.data

import java.security.GeneralSecurityException
import javax.crypto.KeyGenerator
import org.junit.Assert.*
import org.junit.Test

class SessionCipherTest {
    @Test fun roundTripConNonceDistintoYRechazaOtraClave() {
        val generator = KeyGenerator.getInstance("AES").apply { init(128) }
        val key = generator.generateKey()
        val first = SessionCipher.encrypt(key, "token-ficticio-ñ")
        val second = SessionCipher.encrypt(key, "token-ficticio-ñ")
        assertEquals("token-ficticio-ñ", SessionCipher.decrypt(key, first))
        assertNotEquals(first.iv, second.iv)
        assertNotEquals(first.token, second.token)
        assertThrows(GeneralSecurityException::class.java) { SessionCipher.decrypt(generator.generateKey(), first) }
    }
}
