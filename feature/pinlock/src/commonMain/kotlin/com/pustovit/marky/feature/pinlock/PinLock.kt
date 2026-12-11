package com.pustovit.marky.feature.pinlock

import kotlin.time.Clock

enum class PinAccess {
    Open,
    Locked,
}

class PinLock internal constructor(
    private val store: PinLockStore,
    private val clock: Clock,
) {
    constructor(store: PinLockStore) : this(store, Clock.System)

    private var record: PinLockRecord? = null
    private var entry = ""
    private var backgroundAt: Long? = null
    private val onChange = mutableListOf<() -> Unit>()
    var access: PinAccess = PinAccess.Open
        private set

    val filledCount: Int
        get() = entry.length

    val failedAttempts: Int
        get() {
            val saved = record ?: return 0
            return effectiveAttempts(saved, now())
        }

    val lockoutUntilMillis: Long?
        get() {
            val until = record?.lockoutUntilMillis ?: return null
            return if (now() >= until) null else until
        }

    val inputBlocked: Boolean
        get() = lockoutUntilMillis != null

    fun waitSeconds(): Int {
        val until = lockoutUntilMillis ?: return 0
        return pinWaitSeconds(until, now())
    }

    fun addOnChange(listener: () -> Unit): () -> Unit {
        onChange += listener
        return { onChange -= listener }
    }

    fun coldStart(): PinAccess {
        backgroundAt = null
        entry = ""
        record = readRecord()
        access = if (record == null) PinAccess.Open else PinAccess.Locked
        return access
    }

    fun onBackground() {
        backgroundAt = now()
    }

    fun onForeground(): PinAccess {
        val started = backgroundAt
        backgroundAt = null
        record = readRecord()
        if (record == null) {
            entry = ""
            access = PinAccess.Open
            changed()
            return access
        }
        if (started != null && access == PinAccess.Open) {
            val elapsed = now() - started
            if (elapsed > BACKGROUND_OPEN_MILLIS) {
                access = PinAccess.Locked
                entry = ""
            }
        }
        changed()
        return access
    }

    fun disable() {
        store.clear()
        record = null
        entry = ""
        backgroundAt = null
        access = PinAccess.Open
    }

    fun digit(value: Int) {
        if (value !in 0..9) return
        if (record == null || access != PinAccess.Locked || inputBlocked) return
        if (entry.length >= PIN_LENGTH) return
        entry += value.toString()
        if (entry.length == PIN_LENGTH) {
            checkPin()
        }
    }

    fun delete() {
        if (record == null || access != PinAccess.Locked || inputBlocked) return
        if (entry.isEmpty()) return
        entry = entry.dropLast(1)
    }

    private fun checkPin() {
        val current = record ?: return
        val secret = PinSecret(current.salt, current.hash)
        val moment = now()
        if (secret.matches(entry)) {
            record = current.withAttempts(0, null)
            store.write(record!!.encode())
            entry = ""
            access = PinAccess.Open
            return
        }
        val attemptsNow = effectiveAttempts(current, moment)
        val next = attemptsNow + 1
        val lock = next >= LOCK_AFTER_FAILURES || next < attemptsNow
        val storedAttempts = if (lock) LOCK_AFTER_FAILURES else next
        val until = if (lock) lockoutMark(moment) else null
        record = current.withAttempts(storedAttempts, until)
        store.write(record!!.encode())
        entry = ""
    }

    private fun readRecord(): PinLockRecord? {
        val blob = store.read()
        if (blob.unreadable) return null
        val bytes = blob.bytes ?: return null
        return PinLockRecord.decode(bytes)
    }

    private fun now(): Long = clock.now().toEpochMilliseconds()

    private fun changed() {
        onChange.toList().forEach { it() }
    }

    private companion object {
        const val PIN_LENGTH = 4
        const val LOCK_AFTER_FAILURES = 3
        const val LOCKOUT_MILLIS = 30_000L
        const val BACKGROUND_OPEN_MILLIS = 60_000L

        fun effectiveAttempts(record: PinLockRecord, now: Long): Int {
            val until = record.lockoutUntilMillis
            if (until != null && now >= until) return 0
            return record.failedAttempts
        }

        fun lockoutMark(now: Long): Long {
            if (now > Long.MAX_VALUE - LOCKOUT_MILLIS) return Long.MAX_VALUE
            return now + LOCKOUT_MILLIS
        }
    }
}

internal fun pinWaitSeconds(untilMillis: Long, nowMillis: Long): Int {
    val remaining = millisUntil(untilMillis, nowMillis)
    if (remaining <= 0L) return 0
    val seconds = if (remaining > Long.MAX_VALUE - 999L) {
        Long.MAX_VALUE / 1000L
    } else {
        (remaining + 999L) / 1000L
    }
    return if (seconds > Int.MAX_VALUE) Int.MAX_VALUE else seconds.toInt()
}

private fun millisUntil(untilMillis: Long, nowMillis: Long): Long {
    if (untilMillis <= nowMillis) return 0L
    if (nowMillis == Long.MIN_VALUE && untilMillis >= 0L) return Long.MAX_VALUE
    if (nowMillis < 0L && untilMillis >= 0L && untilMillis > Long.MAX_VALUE + nowMillis) {
        return Long.MAX_VALUE
    }
    return untilMillis - nowMillis
}
