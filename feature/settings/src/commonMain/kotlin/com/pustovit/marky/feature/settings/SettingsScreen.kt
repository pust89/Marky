package com.pustovit.marky.feature.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pustovit.marky.core.designsystem.component.FieldIcons
import com.pustovit.marky.core.designsystem.component.FieldSwitch
import com.pustovit.marky.core.designsystem.component.IconButton
import com.pustovit.marky.core.designsystem.component.PinEntry
import com.pustovit.marky.core.designsystem.theme.FieldTheme
import com.pustovit.marky.core.designsystem.theme.FieldTypography
import com.pustovit.marky.core.designsystem.theme.LocalFieldColors
import marky.feature.settings.generated.resources.Res
import marky.feature.settings.generated.resources.cd_back
import marky.feature.settings.generated.resources.pin_lock
import marky.feature.settings.generated.resources.pin_mismatch
import marky.feature.settings.generated.resources.pin_repeat
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun SettingsRoot(
    onBack: () -> Unit,
    viewModel: SettingsViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    SettingsScreen(
        state = state,
        onAction = viewModel::onAction,
        onBack = {
            viewModel.onAction(SettingsAction.Leave)
            onBack()
        },
    )
}

@Composable
fun SettingsScreen(
    state: SettingsState,
    onAction: (SettingsAction) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalFieldColors.current
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.bg)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars),
    ) {
        IconButton(
            icon = FieldIcons.Back,
            contentDescription = stringResource(Res.string.cd_back),
            onClick = onBack,
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, top = 8.dp, end = 20.dp)
                .semantics(mergeDescendants = true) {},
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(Res.string.pin_lock),
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 12.dp),
                style = FieldTypography.body,
                color = colors.ink,
            )
            FieldSwitch(
                checked = state.switchOn,
                onCheckedChange = { onAction(SettingsAction.LockChecked(it)) },
            )
        }
        if (state.showMismatch || state.step == SettingsPinStep.Repeat) {
            Text(
                text = stringResource(
                    if (state.showMismatch) Res.string.pin_mismatch else Res.string.pin_repeat,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                style = FieldTypography.body,
                color = if (state.showMismatch) colors.danger else colors.ink2,
                textAlign = TextAlign.Center,
            )
        }
        Spacer(modifier = Modifier.weight(1f))
        if (state.step != SettingsPinStep.Hidden) {
            PinEntry(
                filledCount = state.filledCount,
                onDigit = { onAction(SettingsAction.Digit(it)) },
                onDelete = { onAction(SettingsAction.Delete) },
            )
        }
    }
}

@Preview(name = "Off", widthDp = 390, heightDp = 844)
@Composable
private fun SettingsOffPreview() {
    SettingsPreview(SettingsState())
}

@Preview(name = "Off, dark", widthDp = 390, heightDp = 844)
@Composable
private fun SettingsOffDarkPreview() {
    SettingsPreview(SettingsState(), darkTheme = true)
}

@Preview(name = "Entering", widthDp = 390, heightDp = 844)
@Composable
private fun SettingsEnteringPreview() {
    SettingsPreview(SettingsState(step = SettingsPinStep.NewPin, filledCount = 2))
}

@Preview(name = "Entering, dark", widthDp = 390, heightDp = 844)
@Composable
private fun SettingsEnteringDarkPreview() {
    SettingsPreview(
        SettingsState(step = SettingsPinStep.NewPin, filledCount = 2),
        darkTheme = true,
    )
}

@Preview(name = "Repeat", widthDp = 390, heightDp = 844)
@Composable
private fun SettingsRepeatPreview() {
    SettingsPreview(SettingsState(step = SettingsPinStep.Repeat, filledCount = 1))
}

@Preview(name = "Repeat, dark", widthDp = 390, heightDp = 844)
@Composable
private fun SettingsRepeatDarkPreview() {
    SettingsPreview(
        SettingsState(step = SettingsPinStep.Repeat, filledCount = 1),
        darkTheme = true,
    )
}

@Preview(name = "Mismatch", widthDp = 390, heightDp = 844)
@Composable
private fun SettingsMismatchPreview() {
    SettingsPreview(SettingsState(step = SettingsPinStep.NewPin, showMismatch = true))
}

@Preview(name = "Mismatch, dark", widthDp = 390, heightDp = 844)
@Composable
private fun SettingsMismatchDarkPreview() {
    SettingsPreview(
        SettingsState(step = SettingsPinStep.NewPin, showMismatch = true),
        darkTheme = true,
    )
}

@Composable
private fun SettingsPreview(state: SettingsState, darkTheme: Boolean = false) {
    FieldTheme(darkTheme = darkTheme) {
        SettingsScreen(state = state, onAction = {}, onBack = {})
    }
}
