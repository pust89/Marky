package com.pustovit.marky.feature.pinlock

import kotlin.time.Clock
import kotlin.time.Instant

internal class ManualClock(var millis: Long) : Clock {
    override fun now(): Instant = Instant.fromEpochMilliseconds(millis)
}

internal class MemoryPinLockStore : PinLockStore {
    var blob = PinLockBlob(bytes = null, unreadable = false)
    var writeCount = 0
    var clearCount = 0

    override fun read(): PinLockBlob = blob

    override fun write(bytes: ByteArray) {
        writeCount += 1
        blob = PinLockBlob(bytes.copyOf(), unreadable = false)
    }

    override fun clear() {
        clearCount += 1
        blob = PinLockBlob(bytes = null, unreadable = false)
    }
}

internal fun memoryStoreWithPin(
    pin: String,
    failedAttempts: Int = 0,
    lockoutUntilMillis: Long? = null,
): MemoryPinLockStore {
    val secret = PinSecret.create(pin, ByteArray(PinSecret.SALT_SIZE) { 3 })
    val store = MemoryPinLockStore()
    store.write(
        PinLockRecord(secret.salt, secret.hash, failedAttempts, lockoutUntilMillis).encode(),
    )
    store.writeCount = 0
    return store
}

internal fun PinLock.enter(vararg digits: Int) {
    digits.forEach { digit(it) }
}
