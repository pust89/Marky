package com.pustovit.marky.feature.settings

import assertk.assertThat
import assertk.assertions.doesNotContain
import assertk.assertions.isEqualTo
import assertk.assertions.isNull
import assertk.assertions.isTrue
import com.pustovit.marky.feature.pinlock.PinLockBlob
import com.pustovit.marky.feature.pinlock.PinLockRecord
import com.pustovit.marky.feature.pinlock.PinLockStore
import com.pustovit.marky.feature.pinlock.PinSecret
import kotlin.test.Test

class SettingsViewModelTest {
    @Test
    fun `the screen starts with the lock off and no entry`() {
        assertThat(settingsViewModel().state.value).isEqualTo(SettingsState())
    }

    @Test
    fun `digits before the switch is on do nothing`() {
        val viewModel = settingsViewModel()

        viewModel.enter(1, 2, 3, 4)

        assertThat(viewModel.state.value).isEqualTo(SettingsState())
    }

    @Test
    fun `turning the switch on opens a new pin`() {
        val viewModel = settingsViewModel()

        viewModel.onAction(SettingsAction.LockChecked(true))

        assertThat(viewModel.state.value).isEqualTo(
            SettingsState(step = SettingsPinStep.NewPin),
        )
    }

    @Test
    fun `a digit outside 0 to 9 is ignored`() {
        val viewModel = settingsViewModel()
        viewModel.onAction(SettingsAction.LockChecked(true))

        viewModel.onAction(SettingsAction.Digit(-1))
        viewModel.onAction(SettingsAction.Digit(10))

        assertThat(viewModel.state.value.filledCount).isEqualTo(0)
    }

    @Test
    fun `three digits stay on the new pin`() {
        val viewModel = settingsViewModel()
        viewModel.onAction(SettingsAction.LockChecked(true))

        viewModel.enter(1, 2, 3)

        assertThat(viewModel.state.value).isEqualTo(
            SettingsState(step = SettingsPinStep.NewPin, filledCount = 3),
        )
    }

    @Test
    fun `entered digits stay off the screen state`() {
        val viewModel = settingsViewModel()
        viewModel.onAction(SettingsAction.LockChecked(true))

        viewModel.enter(2, 5, 8)

        assertThat(viewModel.state.value.filledCount).isEqualTo(3)
        assertThat(viewModel.state.value.toString()).doesNotContain("258")
    }

    @Test
    fun `the fourth new digit opens repeat with an empty field`() {
        val viewModel = settingsViewModel()
        viewModel.onAction(SettingsAction.LockChecked(true))

        viewModel.enter(1, 2, 3, 4)

        assertThat(viewModel.state.value).isEqualTo(
            SettingsState(step = SettingsPinStep.Repeat),
        )
    }

    @Test
    fun `repeat is checked only on the fourth digit`() {
        val viewModel = settingsViewModel()
        viewModel.onAction(SettingsAction.LockChecked(true))
        viewModel.enter(1, 2, 3, 4)

        viewModel.enter(1, 2, 3)

        assertThat(viewModel.state.value).isEqualTo(
            SettingsState(step = SettingsPinStep.Repeat, filledCount = 3),
        )
    }

    @Test
    fun `delete on an empty field leaves it empty`() {
        val viewModel = settingsViewModel()
        viewModel.onAction(SettingsAction.LockChecked(true))

        viewModel.onAction(SettingsAction.Delete)

        assertThat(viewModel.state.value).isEqualTo(
            SettingsState(step = SettingsPinStep.NewPin),
        )
    }

    @Test
    fun `delete removes only the last new digit and the rest still confirm`() {
        val viewModel = settingsViewModel()
        viewModel.onAction(SettingsAction.LockChecked(true))
        viewModel.enter(1, 2, 3)
        viewModel.onAction(SettingsAction.Delete)

        viewModel.enter(9, 4)
        viewModel.enter(1, 2, 9, 4)

        assertThat(viewModel.state.value).isEqualTo(SettingsState(lockOn = true))
    }

    @Test
    fun `delete during repeat removes only the last repeated digit`() {
        val viewModel = settingsViewModel()
        viewModel.onAction(SettingsAction.LockChecked(true))
        viewModel.enter(1, 2, 3, 4)
        viewModel.enter(1, 2)
        viewModel.onAction(SettingsAction.Delete)

        viewModel.enter(2, 3, 4)

        assertThat(viewModel.state.value).isEqualTo(SettingsState(lockOn = true))
    }

    @Test
    fun `matching pins turns the lock on and hides the pad`() {
        val viewModel = settingsViewModel()
        viewModel.onAction(SettingsAction.LockChecked(true))
        viewModel.enter(1, 2, 3, 4)

        viewModel.enter(1, 2, 3, 4)

        assertThat(viewModel.state.value).isEqualTo(SettingsState(lockOn = true))
    }

    @Test
    fun `pin of zeros can be confirmed`() {
        val viewModel = settingsViewModel()
        viewModel.onAction(SettingsAction.LockChecked(true))
        viewModel.enter(0, 0, 0, 0)

        viewModel.enter(0, 0, 0, 0)

        assertThat(viewModel.state.value).isEqualTo(SettingsState(lockOn = true))
    }

    @Test
    fun `a mismatch shows the message and turns the switch off`() {
        val viewModel = settingsViewModel()
        viewModel.onAction(SettingsAction.LockChecked(true))
        viewModel.enter(1, 1, 1, 1)

        viewModel.enter(2, 2, 2, 2)

        assertThat(viewModel.state.value).isEqualTo(
            SettingsState(step = SettingsPinStep.NewPin, showMismatch = true),
        )
        assertThat(viewModel.state.value.switchOn).isEqualTo(false)
    }

    @Test
    fun `the first digit after a mismatch hides the message`() {
        val viewModel = settingsViewModel()
        viewModel.onAction(SettingsAction.LockChecked(true))
        viewModel.enter(1, 1, 1, 1)
        viewModel.enter(2, 2, 2, 2)

        viewModel.enter(3)

        assertThat(viewModel.state.value).isEqualTo(
            SettingsState(step = SettingsPinStep.NewPin, filledCount = 1),
        )
    }

    @Test
    fun `a later match after a mismatch turns the lock on`() {
        val viewModel = settingsViewModel()
        viewModel.onAction(SettingsAction.LockChecked(true))
        viewModel.enter(1, 1, 1, 1)
        viewModel.enter(2, 2, 2, 2)

        viewModel.enter(3, 3, 3, 3)
        viewModel.enter(3, 3, 3, 3)

        assertThat(viewModel.state.value).isEqualTo(SettingsState(lockOn = true))
    }

    @Test
    fun `turning the switch on again does not clear digits already entered`() {
        val viewModel = settingsViewModel()
        viewModel.onAction(SettingsAction.LockChecked(true))
        viewModel.enter(1, 2)

        viewModel.onAction(SettingsAction.LockChecked(true))
        viewModel.enter(3, 4)
        viewModel.enter(1, 2, 3, 4)

        assertThat(viewModel.state.value).isEqualTo(SettingsState(lockOn = true))
    }

    @Test
    fun `turning the switch off during entry drops the draft`() {
        val viewModel = settingsViewModel()
        viewModel.onAction(SettingsAction.LockChecked(true))
        viewModel.enter(1, 2, 3)

        viewModel.onAction(SettingsAction.LockChecked(false))

        assertThat(viewModel.state.value).isEqualTo(SettingsState())
        viewModel.onAction(SettingsAction.LockChecked(true))
        viewModel.enter(9, 9, 9, 9)
        viewModel.enter(9, 9, 9, 9)
        assertThat(viewModel.state.value).isEqualTo(SettingsState(lockOn = true))
    }

    @Test
    fun `turning an enabled lock off clears it without another step`() {
        val viewModel = settingsViewModel()
        viewModel.onAction(SettingsAction.LockChecked(true))
        viewModel.enter(4, 5, 6, 7)
        viewModel.enter(4, 5, 6, 7)

        viewModel.onAction(SettingsAction.LockChecked(false))

        assertThat(viewModel.state.value).isEqualTo(SettingsState())
    }

    @Test
    fun `a saved pin opens settings with the switch on`() {
        val store = storeWithPin("1234")

        assertThat(SettingsViewModel(store).state.value).isEqualTo(SettingsState(lockOn = true))
    }

    @Test
    fun `an unreadable store starts with the lock off`() {
        val store = MemoryPinLockStore()
        store.blob = PinLockBlob(bytes = null, unreadable = true)

        assertThat(SettingsViewModel(store).state.value).isEqualTo(SettingsState())
    }

    @Test
    fun `a payload that is not a pin record starts with the lock off`() {
        val store = MemoryPinLockStore()
        store.blob = PinLockBlob(byteArrayOf(9), unreadable = false)

        assertThat(SettingsViewModel(store).state.value).isEqualTo(SettingsState())
    }

    @Test
    fun `a matching repeat stores the salt and hash and leaves the switch on`() {
        val store = MemoryPinLockStore()
        val viewModel = SettingsViewModel(store)
        viewModel.onAction(SettingsAction.LockChecked(true))
        viewModel.enter(1, 2, 3, 4)

        viewModel.enter(1, 2, 3, 4)

        assertThat(viewModel.state.value).isEqualTo(SettingsState(lockOn = true))
        val bytes = store.read().bytes
        assertThat(bytes!!.size).isEqualTo(54)
        val record = PinLockRecord.decode(bytes)!!
        assertThat(record.salt.size).isEqualTo(16)
        assertThat(record.failedAttempts).isEqualTo(0)
        assertThat(record.lockoutUntilMillis).isNull()
        assertThat(PinSecret(record.salt, record.hash).matches("1234")).isTrue()
        assertThat(PinSecret(record.salt, record.hash).matches("1235")).isEqualTo(false)
    }

    @Test
    fun `a mismatch does not write a secret`() {
        val store = MemoryPinLockStore()
        val viewModel = SettingsViewModel(store)
        viewModel.onAction(SettingsAction.LockChecked(true))
        viewModel.enter(1, 1, 1, 1)

        viewModel.enter(2, 2, 2, 2)

        assertThat(store.writeCount).isEqualTo(0)
        assertThat(store.read().bytes).isNull()
        assertThat(viewModel.state.value.showMismatch).isTrue()
    }

    @Test
    fun `leaving before the repeat is confirmed does not save the pin`() {
        val store = MemoryPinLockStore()
        val viewModel = SettingsViewModel(store)
        viewModel.onAction(SettingsAction.LockChecked(true))
        viewModel.enter(1, 2, 3, 4)
        viewModel.enter(1, 2)

        viewModel.onAction(SettingsAction.Leave)

        assertThat(store.writeCount).isEqualTo(0)
        assertThat(SettingsViewModel(store).state.value).isEqualTo(SettingsState())
    }

    @Test
    fun `background keeps the unfinished repeat and does not save it`() {
        val store = MemoryPinLockStore()
        val viewModel = SettingsViewModel(store)
        viewModel.onAction(SettingsAction.LockChecked(true))
        viewModel.enter(4, 5, 6, 7)
        viewModel.enter(4, 5)

        viewModel.onAction(SettingsAction.Background)

        assertThat(viewModel.state.value).isEqualTo(
            SettingsState(step = SettingsPinStep.Repeat, filledCount = 2),
        )
        assertThat(store.writeCount).isEqualTo(0)
        viewModel.enter(6, 7)
        assertThat(viewModel.state.value).isEqualTo(SettingsState(lockOn = true))
    }

    @Test
    fun `turning an enabled lock off deletes the secret without asking for the pin`() {
        val store = MemoryPinLockStore()
        val viewModel = SettingsViewModel(store)
        viewModel.onAction(SettingsAction.LockChecked(true))
        viewModel.enter(4, 5, 6, 7)
        viewModel.enter(4, 5, 6, 7)

        viewModel.onAction(SettingsAction.LockChecked(false))

        assertThat(viewModel.state.value).isEqualTo(SettingsState())
        assertThat(store.read().bytes).isNull()
        assertThat(store.clearCount).isEqualTo(1)
    }
}

private fun settingsViewModel(store: PinLockStore = MemoryPinLockStore()) = SettingsViewModel(store)

private fun storeWithPin(pin: String): MemoryPinLockStore {
    val secret = PinSecret.create(pin, ByteArray(16) { 4 })
    val store = MemoryPinLockStore()
    store.write(PinLockRecord(secret.salt, secret.hash, 0, null).encode())
    return store
}

private class MemoryPinLockStore : PinLockStore {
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

private fun SettingsViewModel.enter(vararg digits: Int) {
    digits.forEach { onAction(SettingsAction.Digit(it)) }
}
