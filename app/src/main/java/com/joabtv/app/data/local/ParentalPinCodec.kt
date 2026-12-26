// NARVISION: modificado/adicionado por Sector608 ao derivar do JOTV (base 33f46eb).
package com.joabtv.app.data.local

import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/** Derivação lenta; a prova persistida também depende de um segredo não exportável do Keystore. */
internal object ParentalPinCodec {
    private fun hex(bytes: ByteArray) = bytes.joinToString("") { "%02x".format(it) }
    private fun unhex(value: String) = value.chunked(2).map { it.toInt(16).toByte() }.toByteArray()
    private fun derive(pin: String, salt: ByteArray): ByteArray {
        val spec = PBEKeySpec(pin.toCharArray(), salt, 210_000, 256)
        return try { SecretKeyFactory.getInstance("PBKDF2WithHmacSHA1").generateSecret(spec).encoded }
        finally { spec.clearPassword() }
    }
    fun encode(pin: String, protect: (ByteArray) -> ByteArray): String {
        require(pin.matches(Regex("[0-9]{4}")))
        val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }
        return "v2:${hex(salt)}:${hex(protect(derive(pin, salt)))}"
    }
    fun verify(pin: String, record: String, protect: (ByteArray) -> ByteArray): Boolean = runCatching {
        if (!pin.matches(Regex("[0-9]{4}"))) return false
        val parts = record.split(':')
        if (parts.size != 3 || parts[0] != "v2" || parts[1].length != 32 || parts[2].length != 64) return false
        MessageDigest.isEqual(unhex(parts[2]), protect(derive(pin, unhex(parts[1]))))
    }.getOrDefault(false)
}
