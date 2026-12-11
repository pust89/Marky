package com.pustovit.marky.feature.pinlock.data

import com.pustovit.marky.core.domain.pinlock.PinGate
import com.pustovit.marky.core.domain.pinlock.PinRepository
import kotlin.random.Random
import kotlin.time.Clock
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class LocalPinRepository(
    private val source: PinLocalDataSource,
) : PinRepository {
    private val clock: Clock = Clock.System
    private var record: PinRecord? = null
    private var entry = ""
    private var backgroundAt: Long? = null
    private var locked = false
    private val _gate = MutableStateFlow(
        PinGate(locked = false, filledCount = 0, lockoutUntilMillis = null),
    )
    override val gate: StateFlow<PinGate> = _gate.asStateFlow()

    init {
        backgroundAt = null
        entry = ""
        record = readRecord()
        locked = record != null
        publish()
    }

    override fun onBackground() {
        backgroundAt = now()
    }

    override fun onForeground() {
        val started = backgroundAt
        backgroundAt = null
        record = readRecord()
        if (record == null) {
            entry = ""
            locked = false
            publish()
            return
        }
        if (started != null && !locked) {
            val elapsed = now() - started
            if (elapsed > BACKGROUND_OPEN_MILLIS) {
                locked = true
                entry = ""
            }
        }
        publish()
    }

    override fun digit(value: Int) {
        if (value !in 0..9) return
        if (record == null || !locked || inputBlocked()) return
        if (entry.length >= PIN_LENGTH) return
        entry += value.toString()
        if (entry.length == PIN_LENGTH) {
            checkPin()
        }
        publish()
    }

    override fun delete() {
        if (record == null || !locked || inputBlocked()) return
        if (entry.isEmpty()) return
        entry = entry.dropLast(1)
        publish()
    }

    override fun enabled(): Boolean = record != null

    override fun save(pin: String) {
        if (pin.length != PIN_LENGTH) return
        val secret = PinSecret.create(pin, randomPinSalt())
        val next = PinRecord(
            salt = secret.salt,
            hash = secret.hash,
            failedAttempts = 0,
            lockoutUntilMillis = null,
        )
        source.write(next.encode())
        record = next
        entry = ""
        locked = false
        publish()
    }

    override fun clear() {
        source.clear()
        record = null
        entry = ""
        backgroundAt = null
        locked = false
        publish()
    }

    override fun waitSeconds(): Int {
        val moment = now()
        val until = effectiveLockout(moment) ?: return 0
        return pinWaitSeconds(until, moment)
    }

    private fun checkPin() {
        val current = record ?: return
        val secret = PinSecret(current.salt, current.hash)
        val moment = now()
        if (secret.matches(entry)) {
            record = current.withAttempts(0, null)
            source.write(record!!.encode())
            entry = ""
            locked = false
            return
        }
        val attemptsNow = effectiveAttempts(current, moment)
        val next = attemptsNow + 1
        val lock = next >= LOCK_AFTER_FAILURES || next < attemptsNow
        val storedAttempts = if (lock) LOCK_AFTER_FAILURES else next
        val until = if (lock) lockoutMark(moment) else null
        record = current.withAttempts(storedAttempts, until)
        source.write(record!!.encode())
        entry = ""
    }

    private fun readRecord(): PinRecord? {
        val stored = source.read()
        if (stored.unreadable) return null
        val bytes = stored.bytes ?: return null
        return PinRecord.decode(bytes)
    }

    private fun inputBlocked(): Boolean = effectiveLockout(now()) != null

    private fun effectiveLockout(moment: Long): Long? {
        val until = record?.lockoutUntilMillis ?: return null
        return if (moment < until) until else null
    }

    private fun now(): Long = clock.now().toEpochMilliseconds()

    private fun publish() {
        val moment = now()
        _gate.value = PinGate(
            locked = locked,
            filledCount = entry.length,
            lockoutUntilMillis = effectiveLockout(moment),
        )
    }

    private companion object {
        const val PIN_LENGTH = 4
        const val LOCK_AFTER_FAILURES = 3
        const val LOCKOUT_MILLIS = 30_000L
        const val BACKGROUND_OPEN_MILLIS = 60_000L

        fun effectiveAttempts(record: PinRecord, now: Long): Int {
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

private fun pinWaitSeconds(untilMillis: Long, nowMillis: Long): Int {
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
