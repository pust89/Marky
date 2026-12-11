package com.pustovit.marky.feature.pinlock.data

import kotlin.random.Random

internal class PinSecret(
    salt: ByteArray,
    hash: ByteArray,
) {
    val salt: ByteArray = salt.copyOf()
    val hash: ByteArray = hash.copyOf()

    init {
        require(this.salt.size == SALT_SIZE)
        require(this.hash.size == HASH_SIZE)
    }

    fun matches(pin: String): Boolean {
        val digest = Sha256.digest(this.salt + pin.encodeToByteArray())
        return constantTimeEquals(hash, digest)
    }

    companion object {
        const val SALT_SIZE = 16
        const val HASH_SIZE = 32

        fun create(pin: String, salt: ByteArray): PinSecret {
            val digest = Sha256.digest(salt + pin.encodeToByteArray())
            return PinSecret(salt, digest)
        }
    }
}

internal fun randomPinSalt(): ByteArray = Random.Default.nextBytes(PinSecret.SALT_SIZE)

internal fun constantTimeEquals(left: ByteArray, right: ByteArray): Boolean {
    if (left.size != right.size) return false
    var diff = 0
    for (index in left.indices) {
        diff = diff or (left[index].toInt() xor right[index].toInt())
    }
    return diff == 0
}
