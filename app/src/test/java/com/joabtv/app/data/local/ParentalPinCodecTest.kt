// NARVISION: modificado/adicionado por Sector608 ao derivar do JOTV (base 33f46eb).
package com.joabtv.app.data.local

import org.junit.Assert.*
import org.junit.Test
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

class ParentalPinCodecTest {
    private fun protector(value: ByteArray) = Mac.getInstance("HmacSHA256").run {
        init(SecretKeySpec(ByteArray(32) { 7 }, "HmacSHA256")); doFinal(value)
    }
    @Test fun saltedRecordsAndVerification() {
        val first = ParentalPinCodec.encode("1234", ::protector)
        val second = ParentalPinCodec.encode("1234", ::protector)
        assertNotEquals(first, second)
        assertTrue(ParentalPinCodec.verify("1234", first, ::protector))
        assertFalse(ParentalPinCodec.verify("4321", first, ::protector))
        assertTrue(first.startsWith("v2:"))
    }
    @Test fun malformedRecordAndInvalidPinFailClosed() {
        for (record in listOf("", "v2:x:y", "v2:" + "g".repeat(32) + ":" + "0".repeat(64)))
            assertFalse(ParentalPinCodec.verify("1234", record, ::protector))
        assertFalse(ParentalPinCodec.verify("", "v2:x:y", ::protector))
    }
}
