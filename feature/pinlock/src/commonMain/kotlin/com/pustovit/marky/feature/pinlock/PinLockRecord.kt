package com.pustovit.marky.feature.pinlock

class PinLockRecord(
    salt: ByteArray,
    hash: ByteArray,
    val failedAttempts: Int,
    val lockoutUntilMillis: Long?,
) {
    val salt: ByteArray = salt.copyOf()
    val hash: ByteArray = hash.copyOf()

    fun withAttempts(failedAttempts: Int, lockoutUntilMillis: Long?): PinLockRecord {
        return PinLockRecord(salt, hash, failedAttempts, lockoutUntilMillis)
    }

    fun encode(): ByteArray {
        val size = if (lockoutUntilMillis == null) STORED_SIZE else STORED_SIZE + LONG_SIZE
        val bytes = ByteArray(size)
        bytes[0] = VERSION
        salt.copyInto(bytes, destinationOffset = 1)
        hash.copyInto(bytes, destinationOffset = 1 + PinSecret.SALT_SIZE)
        val attemptsAt = 1 + PinSecret.SALT_SIZE + PinSecret.HASH_SIZE
        writeInt(bytes, attemptsAt, failedAttempts)
        if (lockoutUntilMillis == null) {
            bytes[attemptsAt + INT_SIZE] = 0
        } else {
            bytes[attemptsAt + INT_SIZE] = 1
            writeLong(bytes, attemptsAt + INT_SIZE + 1, lockoutUntilMillis)
        }
        return bytes
    }

    companion object {
        private const val VERSION: Byte = 1
        private const val INT_SIZE = 4
        private const val LONG_SIZE = 8
        const val STORED_SIZE = 1 + PinSecret.SALT_SIZE + PinSecret.HASH_SIZE + INT_SIZE + 1

        fun decode(bytes: ByteArray): PinLockRecord? {
            if (bytes.isEmpty() || bytes[0] != VERSION) return null
            val attemptsAt = 1 + PinSecret.SALT_SIZE + PinSecret.HASH_SIZE
            val flagAt = attemptsAt + INT_SIZE
            if (bytes.size < flagAt + 1) return null
            val withMark = when (bytes[flagAt]) {
                0.toByte() -> false
                1.toByte() -> true
                else -> return null
            }
            val expected = if (withMark) STORED_SIZE + LONG_SIZE else STORED_SIZE
            if (bytes.size != expected) return null
            val salt = bytes.copyOfRange(1, 1 + PinSecret.SALT_SIZE)
            val hash = bytes.copyOfRange(
                1 + PinSecret.SALT_SIZE,
                1 + PinSecret.SALT_SIZE + PinSecret.HASH_SIZE,
            )
            val attempts = readInt(bytes, attemptsAt)
            val mark = if (withMark) readLong(bytes, flagAt + 1) else null
            return PinLockRecord(salt, hash, attempts, mark)
        }
    }
}

private fun writeInt(target: ByteArray, at: Int, value: Int) {
    target[at] = (value ushr 24).toByte()
    target[at + 1] = (value ushr 16).toByte()
    target[at + 2] = (value ushr 8).toByte()
    target[at + 3] = value.toByte()
}

private fun writeLong(target: ByteArray, at: Int, value: Long) {
    for (shift in 7 downTo 0) {
        target[at + (7 - shift)] = (value ushr (shift * 8)).toByte()
    }
}

private fun readInt(bytes: ByteArray, at: Int): Int {
    return (bytes[at].toInt() and 0xFF shl 24) or
        (bytes[at + 1].toInt() and 0xFF shl 16) or
        (bytes[at + 2].toInt() and 0xFF shl 8) or
        (bytes[at + 3].toInt() and 0xFF)
}

private fun readLong(bytes: ByteArray, at: Int): Long {
    var value = 0L
    for (index in 0 until 8) {
        value = (value shl 8) or (bytes[at + index].toLong() and 0xFF)
    }
    return value
}
