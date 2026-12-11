package com.pustovit.marky.feature.pinlock

import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isTrue
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class PinEntryViewModelTest {
    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `a saved pin shows an empty screen`() {
        val viewModel = viewModel(memoryStoreWithPin("1234"))

        assertThat(viewModel.state.value).isEqualTo(PinEntryState(visible = true))
        assertThat(viewModel.state.value.inputEnabled).isTrue()
    }

    @Test
    fun `no saved pin hides the screen`() {
        assertThat(viewModel(MemoryPinLockStore()).state.value.visible).isFalse()
    }

    @Test
    fun `an unreadable store hides the screen`() {
        val store = MemoryPinLockStore()
        store.blob = PinLockBlob(bytes = null, unreadable = true)

        assertThat(viewModel(store).state.value.visible).isFalse()
    }

    @Test
    fun `one digit fills one dot and does not reveal the digit`() {
        val viewModel = viewModel(memoryStoreWithPin("1234"))

        viewModel.onAction(PinEntryAction.Digit(7))

        assertThat(viewModel.state.value).isEqualTo(PinEntryState(visible = true, filledCount = 1))
    }

    @Test
    fun `delete removes only the last dot and does nothing when empty`() {
        val viewModel = viewModel(memoryStoreWithPin("1234"))
        viewModel.onAction(PinEntryAction.Digit(1))
        viewModel.onAction(PinEntryAction.Digit(2))

        viewModel.onAction(PinEntryAction.Delete)

        assertThat(viewModel.state.value.filledCount).isEqualTo(1)
        viewModel.onAction(PinEntryAction.Delete)
        viewModel.onAction(PinEntryAction.Delete)
        assertThat(viewModel.state.value.filledCount).isEqualTo(0)
    }

    @Test
    fun `a digit outside 0 to 9 is ignored`() {
        val viewModel = viewModel(memoryStoreWithPin("1234"))

        viewModel.onAction(PinEntryAction.Digit(10))
        viewModel.onAction(PinEntryAction.Digit(-1))

        assertThat(viewModel.state.value.filledCount).isEqualTo(0)
    }

    @Test
    fun `the correct pin hides the screen and clears the failure count`() {
        val store = memoryStoreWithPin("1234")
        val viewModel = viewModel(store)
        viewModel.enter(9, 9, 9, 9)
        viewModel.enter(1, 2, 3, 4)

        assertThat(viewModel.state.value.visible).isFalse()
        assertThat(PinLockRecord.decode(store.read().bytes!!)!!.failedAttempts).isEqualTo(0)
    }

    @Test
    fun `the first wrong pin shows the error and clears the dots`() {
        val store = memoryStoreWithPin("1234")
        val viewModel = viewModel(store)

        viewModel.enter(0, 0, 0, 0)

        assertThat(viewModel.state.value).isEqualTo(
            PinEntryState(visible = true, message = PinEntryMessage.Wrong),
        )
        assertThat(PinLockRecord.decode(store.read().bytes!!)!!.failedAttempts).isEqualTo(1)
    }

    @Test
    fun `the third wrong pin shows the wait instead of the error`() {
        val viewModel = viewModel(memoryStoreWithPin("1234"), ManualClock(1_000))

        viewModel.enter(0, 0, 0, 0)
        viewModel.enter(0, 0, 0, 0)
        viewModel.enter(0, 0, 0, 0)

        assertThat(viewModel.state.value).isEqualTo(
            PinEntryState(visible = true, message = PinEntryMessage.Wait(30)),
        )
    }

    @Test
    fun `the next digit clears the wrong-pin message`() {
        val viewModel = viewModel(memoryStoreWithPin("1234"))
        viewModel.enter(0, 0, 0, 0)

        viewModel.onAction(PinEntryAction.Digit(1))

        assertThat(viewModel.state.value).isEqualTo(PinEntryState(visible = true, filledCount = 1))
    }

    @Test
    fun `twelve thousand and one milliseconds of lockout show 13 seconds and ignore keys`() {
        val clock = ManualClock(0)
        val viewModel = viewModel(
            memoryStoreWithPin("1234", lockoutUntilMillis = 12_001),
            clock,
        )

        assertThat(viewModel.state.value).isEqualTo(
            PinEntryState(visible = true, message = PinEntryMessage.Wait(13)),
        )
        assertThat(viewModel.state.value.inputEnabled).isFalse()
        viewModel.onAction(PinEntryAction.Digit(1))
        viewModel.onAction(PinEntryAction.Delete)
        assertThat(viewModel.state.value.filledCount).isEqualTo(0)
        assertThat(viewModel.state.value.message).isEqualTo(PinEntryMessage.Wait(13))
    }

    @Test
    fun `when the lockout mark is reached the next digit is accepted`() {
        val clock = ManualClock(0)
        val store = memoryStoreWithPin("1234", failedAttempts = 3, lockoutUntilMillis = 12_000)
        val viewModel = viewModel(store, clock)

        clock.millis = 12_000
        viewModel.onTimeChanged()

        assertThat(viewModel.state.value.message).isEqualTo(PinEntryMessage.None)
        assertThat(viewModel.state.value.inputEnabled).isTrue()
        viewModel.onAction(PinEntryAction.Digit(1))
        assertThat(viewModel.state.value.filledCount).isEqualTo(1)
        assertThat(viewModel.state.value.message).isEqualTo(PinEntryMessage.None)
    }

    @Test
    fun `returning within 60 000 ms keeps the screen hidden`() {
        val clock = ManualClock(1_000)
        val lock = PinLock(memoryStoreWithPin("1234"), clock)
        val viewModel = PinEntryViewModel(lock)
        viewModel.enter(1, 2, 3, 4)

        lock.onBackground()
        clock.millis = 1_000 + 60_000
        lock.onForeground()

        assertThat(viewModel.state.value.visible).isFalse()
    }

    @Test
    fun `returning after more than 60 000 ms shows the screen again`() {
        val clock = ManualClock(1_000)
        val lock = PinLock(memoryStoreWithPin("1234"), clock)
        val viewModel = PinEntryViewModel(lock)
        viewModel.enter(1, 2, 3, 4)

        lock.onBackground()
        clock.millis = 1_000 + 60_001
        lock.onForeground()

        assertThat(viewModel.state.value).isEqualTo(PinEntryState(visible = true))
    }

    @Test
    fun `a pin saved after startup shows the screen after a long background`() {
        val clock = ManualClock(1_000)
        val store = MemoryPinLockStore()
        val lock = PinLock(store, clock)
        val viewModel = PinEntryViewModel(lock)
        store.write(memoryStoreWithPin("2580").read().bytes!!)

        lock.onBackground()
        clock.millis = 1_000 + 60_001
        lock.onForeground()

        assertThat(viewModel.state.value.visible).isTrue()
    }

    @Test
    fun `a cold start during lockout shows the stored remainder`() {
        val viewModel = viewModel(
            memoryStoreWithPin("1234", failedAttempts = 3, lockoutUntilMillis = 12_000),
            ManualClock(0),
        )

        assertThat(viewModel.state.value.message).isEqualTo(PinEntryMessage.Wait(12))
    }
}

private fun viewModel(
    store: PinLockStore,
    clock: ManualClock = ManualClock(0),
) = PinEntryViewModel(PinLock(store, clock))

private fun PinEntryViewModel.enter(vararg digits: Int) {
    digits.forEach { onAction(PinEntryAction.Digit(it)) }
}
