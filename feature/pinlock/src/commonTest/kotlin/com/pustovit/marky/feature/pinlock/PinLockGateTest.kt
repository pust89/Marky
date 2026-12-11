package com.pustovit.marky.feature.pinlock

import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isNull
import kotlin.test.Test

class PinLockGateTest {
    @Test
    fun `a saved pin keeps a cold start locked`() {
        val lock = PinLock(memoryStoreWithPin("1234"), ManualClock(0))

        assertThat(lock.coldStart()).isEqualTo(PinAccess.Locked)
    }

    @Test
    fun `no saved pin leaves a cold start open`() {
        val lock = PinLock(MemoryPinLockStore(), ManualClock(0))

        assertThat(lock.coldStart()).isEqualTo(PinAccess.Open)
    }

    @Test
    fun `an unreadable store leaves a cold start open`() {
        val store = MemoryPinLockStore()
        store.blob = PinLockBlob(bytes = null, unreadable = true)
        val lock = PinLock(store, ManualClock(0))

        assertThat(lock.coldStart()).isEqualTo(PinAccess.Open)
    }

    @Test
    fun `bytes that are not a pin record leave a cold start open`() {
        val store = MemoryPinLockStore()
        store.blob = PinLockBlob(byteArrayOf(0, 1, 2), unreadable = false)
        val lock = PinLock(store, ManualClock(0))

        assertThat(lock.coldStart()).isEqualTo(PinAccess.Open)
    }

    @Test
    fun `60 000 ms in the background leaves the app open`() {
        val clock = ManualClock(1_000)
        val lock = openLock(clock)

        lock.onBackground()
        clock.millis = 1_000 + 60_000

        assertThat(lock.onForeground()).isEqualTo(PinAccess.Open)
    }

    @Test
    fun `more than 60 000 ms in the background locks the app`() {
        val clock = ManualClock(1_000)
        val lock = openLock(clock)

        lock.onBackground()
        clock.millis = 1_000 + 60_001

        assertThat(lock.onForeground()).isEqualTo(PinAccess.Locked)
    }

    @Test
    fun `foreground without a background mark stays open`() {
        val clock = ManualClock(1_000_000)
        val lock = openLock(clock)

        assertThat(lock.onForeground()).isEqualTo(PinAccess.Open)
    }

    @Test
    fun `a clock that moves backwards stays open`() {
        val clock = ManualClock(100_000)
        val lock = openLock(clock)
        lock.onBackground()
        clock.millis = 0

        assertThat(lock.onForeground()).isEqualTo(PinAccess.Open)
    }

    @Test
    fun `a long background without a pin stays open`() {
        val clock = ManualClock(0)
        val lock = PinLock(MemoryPinLockStore(), clock)
        lock.coldStart()
        lock.onBackground()
        clock.millis = 120_000

        assertThat(lock.onForeground()).isEqualTo(PinAccess.Open)
    }

    @Test
    fun `turning the lock off removes salt hash counter and mark`() {
        val store = memoryStoreWithPin("1234", failedAttempts = 2, lockoutUntilMillis = 50_000)
        val lock = PinLock(store, ManualClock(0))
        lock.coldStart()

        lock.disable()

        assertThat(store.read().bytes).isNull()
        assertThat(store.read().unreadable).isFalse()
        assertThat(store.clearCount).isEqualTo(1)
        assertThat(store.writeCount).isEqualTo(0)
        assertThat(lock.access).isEqualTo(PinAccess.Open)
        assertThat(lock.failedAttempts).isEqualTo(0)
        assertThat(lock.lockoutUntilMillis).isNull()
    }

    @Test
    fun `partial digits are not written`() {
        val store = memoryStoreWithPin("1234")
        val lock = PinLock(store, ManualClock(0))
        lock.coldStart()

        lock.digit(1)
        lock.digit(2)
        lock.digit(3)

        assertThat(store.writeCount).isEqualTo(0)
        assertThat(lock.filledCount).isEqualTo(3)
    }

    @Test
    fun `the background mark is not written`() {
        val clock = ManualClock(123_456_789)
        val store = memoryStoreWithPin("1234")
        val lock = PinLock(store, clock)
        lock.coldStart()
        val bytes = store.read().bytes!!.toList()

        lock.onBackground()

        assertThat(store.writeCount).isEqualTo(0)
        assertThat(store.read().bytes!!.toList()).isEqualTo(bytes)
    }

    @Test
    fun `a pin saved after startup stays open at 60 000 ms`() {
        val clock = ManualClock(1_000)
        val store = MemoryPinLockStore()
        val lock = PinLock(store, clock)
        lock.coldStart()
        store.write(memoryStoreWithPin("1234").read().bytes!!)

        lock.onBackground()
        clock.millis = 1_000 + 60_000

        assertThat(lock.onForeground()).isEqualTo(PinAccess.Open)
    }

    @Test
    fun `a pin saved after startup locks after 60 001 ms`() {
        val clock = ManualClock(1_000)
        val store = MemoryPinLockStore()
        val lock = PinLock(store, clock)
        lock.coldStart()
        store.write(memoryStoreWithPin("1234").read().bytes!!)

        lock.onBackground()
        clock.millis = 1_000 + 60_001

        assertThat(lock.onForeground()).isEqualTo(PinAccess.Locked)
        assertThat(lock.filledCount).isEqualTo(0)
    }

    @Test
    fun `removing the pin after it was accepted stays open after a long background`() {
        val clock = ManualClock(1_000)
        val store = memoryStoreWithPin("1234")
        val lock = PinLock(store, clock)
        lock.coldStart()
        lock.enter(1, 2, 3, 4)
        store.clear()

        lock.onBackground()
        clock.millis = 1_000 + 120_000

        assertThat(lock.onForeground()).isEqualTo(PinAccess.Open)
        assertThat(lock.filledCount).isEqualTo(0)
    }

    @Test
    fun `an unreadable store on return opens the app`() {
        val clock = ManualClock(1_000)
        val store = memoryStoreWithPin("1234")
        val lock = PinLock(store, clock)
        lock.coldStart()
        store.blob = PinLockBlob(bytes = null, unreadable = true)

        lock.onBackground()
        clock.millis = 1_000 + 1

        assertThat(lock.onForeground()).isEqualTo(PinAccess.Open)
    }

    @Test
    fun `a short background keeps the digits already entered`() {
        val clock = ManualClock(1_000)
        val lock = PinLock(memoryStoreWithPin("1234"), clock)
        lock.coldStart()
        lock.enter(1, 2)

        lock.onBackground()
        clock.millis = 1_000 + 10_000
        lock.onForeground()

        assertThat(lock.access).isEqualTo(PinAccess.Locked)
        assertThat(lock.filledCount).isEqualTo(2)
    }
}

private fun openLock(clock: ManualClock): PinLock {
    val lock = PinLock(memoryStoreWithPin("1234"), clock)
    lock.coldStart()
    lock.enter(1, 2, 3, 4)
    return lock
}
