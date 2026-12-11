package com.pustovit.marky.feature.pinlock

import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isTrue
import kotlin.test.Test
import kotlin.test.assertFailsWith

class PinSecretTest {
    @Test
    fun `sha256 of one block matches the empty and abc vectors`() {
        assertThat(Sha256.digest(ByteArray(0)).toHex()).isEqualTo(
            "e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855",
        )
        assertThat(Sha256.digest("abc".encodeToByteArray()).toHex()).isEqualTo(
            "ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad",
        )
    }

    @Test
    fun `sha256 of a two block message matches the nist vector`() {
        val message = "abcdbcdecdefdefgefghfghighijhijkijkljklmklmnlmnomnopnopq"
        assertThat(Sha256.digest(message.encodeToByteArray()).toHex()).isEqualTo(
            "248d6a61d20638b8e5c026930c3e6039a33ce45964ff2167f6ecedd419db06c1",
        )
    }

    @Test
    fun `the same pin matches the hash of salt then utf8 pin`() {
        val pin = "1234"
        val salt = ByteArray(PinSecret.SALT_SIZE) { index -> (index + 1).toByte() }
        val secret = PinSecret.create(pin, salt)

        assertThat(secret.hash.toList()).isEqualTo(
            Sha256.digest(salt + pin.encodeToByteArray()).toList(),
        )
        assertThat(secret.matches(pin)).isTrue()
    }

    @Test
    fun `a different pin does not match`() {
        val secret = PinSecret.create("1234", ByteArray(PinSecret.SALT_SIZE) { 7 })

        assertThat(secret.matches("1235")).isFalse()
    }

    @Test
    fun `stored bytes are salt hash counter and mark`() {
        val pin = "1234"
        val salt = ByteArray(PinSecret.SALT_SIZE) { index -> (index + 1).toByte() }
        val secret = PinSecret.create(pin, salt)
        val record = PinLockRecord(secret.salt, secret.hash, failedAttempts = 2, lockoutUntilMillis = 30_000)
        val encoded = record.encode()

        assertThat(encoded.toList()).isEqualTo(storedBytes(salt, secret.hash, 2, 30_000).toList())
        val decoded = PinLockRecord.decode(encoded)!!
        assertThat(decoded.failedAttempts).isEqualTo(2)
        assertThat(decoded.lockoutUntilMillis).isEqualTo(30_000L)
        assertThat(PinSecret(decoded.salt, decoded.hash).matches(pin)).isTrue()
        assertThat(PinSecret(decoded.salt, decoded.hash).matches("9999")).isFalse()
    }

    @Test
    fun `a salt that is not 16 bytes is rejected`() {
        assertFailsWith<IllegalArgumentException> {
            PinSecret.create("1234", ByteArray(15))
        }
        assertFailsWith<IllegalArgumentException> {
            PinSecret.create("1234", ByteArray(17))
        }
    }

    @Test
    fun `changing the salt array after saving does not change the match`() {
        val salt = ByteArray(PinSecret.SALT_SIZE) { 1 }
        val secret = PinSecret.create("1234", salt)

        salt[0] = 9

        assertThat(secret.matches("1234")).isTrue()
    }
}

private fun storedBytes(
    salt: ByteArray,
    hash: ByteArray,
    attempts: Int,
    until: Long?,
): ByteArray {
    val size = if (until == null) 54 else 62
    val bytes = ByteArray(size)
    bytes[0] = 1
    salt.copyInto(bytes, destinationOffset = 1)
    hash.copyInto(bytes, destinationOffset = 17)
    bytes[49] = (attempts ushr 24).toByte()
    bytes[50] = (attempts ushr 16).toByte()
    bytes[51] = (attempts ushr 8).toByte()
    bytes[52] = attempts.toByte()
    if (until == null) {
        bytes[53] = 0
    } else {
        bytes[53] = 1
        for (shift in 7 downTo 0) {
            bytes[54 + (7 - shift)] = (until ushr (shift * 8)).toByte()
        }
    }
    return bytes
}

private fun ByteArray.toHex(): String = joinToString("") { byte ->
    (byte.toInt() and 0xFF).toString(16).padStart(2, '0')
}
