package com.pustovit.marky.feature.settings

import assertk.assertThat
import assertk.assertions.doesNotContain
import assertk.assertions.isEqualTo
import kotlin.test.Test

class SettingsViewModelTest {
    @Test
    fun `the screen starts with the lock off and no entry`() {
        assertThat(SettingsViewModel().state.value).isEqualTo(SettingsState())
    }

    @Test
    fun `digits before the switch is on do nothing`() {
        val viewModel = SettingsViewModel()

        viewModel.enter(1, 2, 3, 4)

        assertThat(viewModel.state.value).isEqualTo(SettingsState())
    }

    @Test
    fun `turning the switch on opens a new pin`() {
        val viewModel = SettingsViewModel()

        viewModel.onAction(SettingsAction.LockChecked(true))

        assertThat(viewModel.state.value).isEqualTo(
            SettingsState(step = SettingsPinStep.NewPin),
        )
    }

    @Test
    fun `a digit outside 0 to 9 is ignored`() {
        val viewModel = SettingsViewModel()
        viewModel.onAction(SettingsAction.LockChecked(true))

        viewModel.onAction(SettingsAction.Digit(-1))
        viewModel.onAction(SettingsAction.Digit(10))

        assertThat(viewModel.state.value.filledCount).isEqualTo(0)
    }

    @Test
    fun `three digits stay on the new pin`() {
        val viewModel = SettingsViewModel()
        viewModel.onAction(SettingsAction.LockChecked(true))

        viewModel.enter(1, 2, 3)

        assertThat(viewModel.state.value).isEqualTo(
            SettingsState(step = SettingsPinStep.NewPin, filledCount = 3),
        )
    }

    @Test
    fun `entered digits stay off the screen state`() {
        val viewModel = SettingsViewModel()
        viewModel.onAction(SettingsAction.LockChecked(true))

        viewModel.enter(2, 5, 8)

        assertThat(viewModel.state.value.filledCount).isEqualTo(3)
        assertThat(viewModel.state.value.toString()).doesNotContain("258")
    }

    @Test
    fun `the fourth new digit opens repeat with an empty field`() {
        val viewModel = SettingsViewModel()
        viewModel.onAction(SettingsAction.LockChecked(true))

        viewModel.enter(1, 2, 3, 4)

        assertThat(viewModel.state.value).isEqualTo(
            SettingsState(step = SettingsPinStep.Repeat),
        )
    }

    @Test
    fun `repeat is checked only on the fourth digit`() {
        val viewModel = SettingsViewModel()
        viewModel.onAction(SettingsAction.LockChecked(true))
        viewModel.enter(1, 2, 3, 4)

        viewModel.enter(1, 2, 3)

        assertThat(viewModel.state.value).isEqualTo(
            SettingsState(step = SettingsPinStep.Repeat, filledCount = 3),
        )
    }

    @Test
    fun `delete on an empty field leaves it empty`() {
        val viewModel = SettingsViewModel()
        viewModel.onAction(SettingsAction.LockChecked(true))

        viewModel.onAction(SettingsAction.Delete)

        assertThat(viewModel.state.value).isEqualTo(
            SettingsState(step = SettingsPinStep.NewPin),
        )
    }

    @Test
    fun `delete removes only the last new digit and the rest still confirm`() {
        val viewModel = SettingsViewModel()
        viewModel.onAction(SettingsAction.LockChecked(true))
        viewModel.enter(1, 2, 3)
        viewModel.onAction(SettingsAction.Delete)

        viewModel.enter(9, 4)
        viewModel.enter(1, 2, 9, 4)

        assertThat(viewModel.state.value).isEqualTo(SettingsState(lockOn = true))
    }

    @Test
    fun `delete during repeat removes only the last repeated digit`() {
        val viewModel = SettingsViewModel()
        viewModel.onAction(SettingsAction.LockChecked(true))
        viewModel.enter(1, 2, 3, 4)
        viewModel.enter(1, 2)
        viewModel.onAction(SettingsAction.Delete)

        viewModel.enter(2, 3, 4)

        assertThat(viewModel.state.value).isEqualTo(SettingsState(lockOn = true))
    }

    @Test
    fun `matching pins turns the lock on and hides the pad`() {
        val viewModel = SettingsViewModel()
        viewModel.onAction(SettingsAction.LockChecked(true))
        viewModel.enter(1, 2, 3, 4)

        viewModel.enter(1, 2, 3, 4)

        assertThat(viewModel.state.value).isEqualTo(SettingsState(lockOn = true))
    }

    @Test
    fun `pin of zeros can be confirmed`() {
        val viewModel = SettingsViewModel()
        viewModel.onAction(SettingsAction.LockChecked(true))
        viewModel.enter(0, 0, 0, 0)

        viewModel.enter(0, 0, 0, 0)

        assertThat(viewModel.state.value).isEqualTo(SettingsState(lockOn = true))
    }

    @Test
    fun `a mismatch shows the message, clears both fields, and turns the switch off`() {
        val viewModel = SettingsViewModel()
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
        val viewModel = SettingsViewModel()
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
        val viewModel = SettingsViewModel()
        viewModel.onAction(SettingsAction.LockChecked(true))
        viewModel.enter(1, 1, 1, 1)
        viewModel.enter(2, 2, 2, 2)

        viewModel.enter(3, 3, 3, 3)
        viewModel.enter(3, 3, 3, 3)

        assertThat(viewModel.state.value).isEqualTo(SettingsState(lockOn = true))
    }

    @Test
    fun `turning the switch on again does not clear digits already entered`() {
        val viewModel = SettingsViewModel()
        viewModel.onAction(SettingsAction.LockChecked(true))
        viewModel.enter(1, 2)

        viewModel.onAction(SettingsAction.LockChecked(true))
        viewModel.enter(3, 4)
        viewModel.enter(1, 2, 3, 4)

        assertThat(viewModel.state.value).isEqualTo(SettingsState(lockOn = true))
    }

    @Test
    fun `turning the switch off during entry drops the draft`() {
        val viewModel = SettingsViewModel()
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
        val viewModel = SettingsViewModel()
        viewModel.onAction(SettingsAction.LockChecked(true))
        viewModel.enter(4, 5, 6, 7)
        viewModel.enter(4, 5, 6, 7)

        viewModel.onAction(SettingsAction.LockChecked(false))

        assertThat(viewModel.state.value).isEqualTo(SettingsState())
    }
}

private fun SettingsViewModel.enter(vararg digits: Int) {
    digits.forEach { onAction(SettingsAction.Digit(it)) }
}
