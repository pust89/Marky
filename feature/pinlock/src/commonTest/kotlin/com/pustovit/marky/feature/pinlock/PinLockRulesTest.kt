package com.pustovit.marky.feature.pinlock

import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isNull
import assertk.assertions.isTrue
import kotlin.test.Test

class PinLockRulesTest {
    @Test
    fun `three digits do not check the pin`() {
        val (lock, store) = locked()

        lock.enter(1, 2, 3)

        assertThat(lock.filledCount).isEqualTo(3)
        assertThat(lock.failedAttempts).isEqualTo(0)
        assertThat(store.writeCount).isEqualTo(0)
    }

    @Test
    fun `delete on an empty field leaves it empty`() {
        val (lock, _) = locked()

        lock.delete()

        assertThat(lock.filledCount).isEqualTo(0)
    }

    @Test
    fun `delete removes only the last digit`() {
        val (lock, _) = locked(pin = "1294")
        lock.enter(1, 2)
        lock.delete()

        lock.enter(2, 9, 4)

        assertThat(lock.access).isEqualTo(PinAccess.Open)
    }

    @Test
    fun `a digit outside 0 to 9 is ignored`() {
        val (lock, _) = locked()

        lock.digit(-1)
        lock.digit(10)
        lock.digit(Int.MAX_VALUE)

        assertThat(lock.filledCount).isEqualTo(0)
    }

    @Test
    fun `a correct pin stores zero attempts and clears the mark`() {
        val clock = ManualClock(1_000)
        val (lock, store) = locked(attempts = 2, until = 500, clock = clock)

        lock.enter(1, 2, 3, 4)

        assertThat(lock.access).isEqualTo(PinAccess.Open)
        assertThat(lock.failedAttempts).isEqualTo(0)
        assertThat(lock.lockoutUntilMillis).isNull()
        val record = PinLockRecord.decode(store.read().bytes!!)!!
        assertThat(record.failedAttempts).isEqualTo(0)
        assertThat(record.lockoutUntilMillis).isNull()
    }

    @Test
    fun `one failure after a correct pin does not start the lockout`() {
        val store = memoryStoreWithPin("1234", failedAttempts = 2)
        val first = PinLock(store, ManualClock(1_000))
        first.coldStart()
        first.enter(1, 2, 3, 4)
        val next = PinLock(store, ManualClock(1_000))
        next.coldStart()

        next.enter(0, 0, 0, 0)

        assertThat(next.failedAttempts).isEqualTo(1)
        assertThat(next.inputBlocked).isFalse()
        assertThat(next.lockoutUntilMillis).isNull()
    }

    @Test
    fun `a wrong pin increments the counter and clears the field`() {
        val (lock, _) = locked()

        lock.enter(0, 0, 0, 0)

        assertThat(lock.failedAttempts).isEqualTo(1)
        assertThat(lock.filledCount).isEqualTo(0)
        assertThat(lock.access).isEqualTo(PinAccess.Locked)
        assertThat(lock.inputBlocked).isFalse()
    }

    @Test
    fun `the third wrong pin stores a mark 30 seconds ahead`() {
        val clock = ManualClock(5_000)
        val (lock, store) = locked(attempts = 2, clock = clock)

        lock.enter(0, 0, 0, 0)

        assertThat(lock.lockoutUntilMillis).isEqualTo(35_000L)
        assertThat(lock.failedAttempts).isEqualTo(3)
        assertThat(lock.filledCount).isEqualTo(0)
        assertThat(lock.inputBlocked).isTrue()
        assertThat(PinLockRecord.decode(store.read().bytes!!)!!.lockoutUntilMillis).isEqualTo(35_000L)
    }

    @Test
    fun `reading the store again does not move the lockout mark`() {
        val clock = ManualClock(5_000)
        val store = memoryStoreWithPin("1234")
        val lock = PinLock(store, clock)
        lock.coldStart()
        repeat(3) { lock.enter(0, 0, 0, 0) }
        val mark = PinLockRecord.decode(store.read().bytes!!)!!.lockoutUntilMillis
        val writes = store.writeCount
        clock.millis = 10_000

        val again = PinLock(store, clock)
        again.coldStart()

        assertThat(PinLockRecord.decode(store.read().bytes!!)!!.lockoutUntilMillis).isEqualTo(mark)
        assertThat(again.lockoutUntilMillis).isEqualTo(mark)
        assertThat(store.writeCount).isEqualTo(writes)
    }

    @Test
    fun `at the lockout mark the counter is zero and a digit is accepted`() {
        val clock = ManualClock(5_000)
        val (lock, _) = locked(clock = clock)
        repeat(3) { lock.enter(0, 0, 0, 0) }

        clock.millis = 35_000

        assertThat(lock.failedAttempts).isEqualTo(0)
        assertThat(lock.inputBlocked).isFalse()
        lock.digit(1)
        assertThat(lock.filledCount).isEqualTo(1)
    }

    @Test
    fun `one millisecond before the mark a digit is ignored`() {
        val clock = ManualClock(5_000)
        val (lock, store) = locked(clock = clock)
        repeat(3) { lock.enter(0, 0, 0, 0) }
        clock.millis = 34_999

        lock.digit(1)
        lock.delete()

        assertThat(lock.filledCount).isEqualTo(0)
        assertThat(lock.inputBlocked).isTrue()
        assertThat(PinLockRecord.decode(store.read().bytes!!)!!.lockoutUntilMillis).isEqualTo(35_000L)
    }

    @Test
    fun `two stored failures survive a new read and the next failure locks`() {
        val clock = ManualClock(8_000)
        val store = memoryStoreWithPin("1234", failedAttempts = 2)
        val lock = PinLock(store, clock)
        lock.coldStart()
        assertThat(lock.failedAttempts).isEqualTo(2)

        lock.enter(9, 9, 9, 9)

        assertThat(lock.failedAttempts).isEqualTo(3)
        assertThat(lock.lockoutUntilMillis).isEqualTo(38_000L)
    }

    @Test
    fun `digits during the pause do not move the mark or the counter`() {
        val clock = ManualClock(5_000)
        val store = memoryStoreWithPin("1234")
        val lock = PinLock(store, clock)
        lock.coldStart()
        repeat(3) { lock.enter(1, 1, 1, 1) }
        val writes = store.writeCount
        clock.millis = 6_000

        lock.digit(5)
        lock.delete()

        assertThat(lock.filledCount).isEqualTo(0)
        assertThat(lock.failedAttempts).isEqualTo(3)
        assertThat(PinLockRecord.decode(store.read().bytes!!)!!.lockoutUntilMillis).isEqualTo(35_000L)
        assertThat(store.writeCount).isEqualTo(writes)
    }

    @Test
    fun `a stored attempt count at Int MAX_VALUE locks instead of wrapping`() {
        val store = memoryStoreWithPin("1234", failedAttempts = Int.MAX_VALUE)
        val lock = PinLock(store, ManualClock(1_000))
        lock.coldStart()

        lock.enter(0, 0, 0, 0)

        val record = PinLockRecord.decode(store.read().bytes!!)!!
        assertThat(record.failedAttempts).isEqualTo(3)
        assertThat(record.lockoutUntilMillis).isEqualTo(31_000L)
        assertThat(lock.inputBlocked).isTrue()
    }

    @Test
    fun `a lockout mark near Long MAX_VALUE does not wrap below now`() {
        val clock = ManualClock(Long.MAX_VALUE - 10)
        val store = memoryStoreWithPin("1234", failedAttempts = 2)
        val lock = PinLock(store, clock)
        lock.coldStart()

        lock.enter(0, 0, 0, 0)

        assertThat(lock.lockoutUntilMillis).isEqualTo(Long.MAX_VALUE)
        assertThat(lock.inputBlocked).isTrue()
    }
}

private fun locked(
    pin: String = "1234",
    attempts: Int = 0,
    until: Long? = null,
    clock: ManualClock = ManualClock(1_000),
): Pair<PinLock, MemoryPinLockStore> {
    val store = memoryStoreWithPin(pin, attempts, until)
    val lock = PinLock(store, clock)
    lock.coldStart()
    return lock to store
}
