package com.pustovit.marky.feature.pinlock.presentation

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Column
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.backhandler.BackHandler
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigationevent.compose.LocalNavigationEventDispatcherOwner
import com.pustovit.marky.core.designsystem.component.PinEntry
import com.pustovit.marky.core.designsystem.theme.FieldTheme
import com.pustovit.marky.core.designsystem.theme.FieldTypography
import com.pustovit.marky.core.designsystem.theme.LocalFieldColors
import com.pustovit.marky.core.presentation.ui.UiText
import marky.feature.pinlock.presentation.generated.resources.Res
import marky.feature.pinlock.presentation.generated.resources.pin_wait
import marky.feature.pinlock.presentation.generated.resources.pin_wrong
import org.koin.compose.viewmodel.koinViewModel

private const val PinEnterMillis = 250

@Composable
fun PinEntryRoot(
    viewModel: PinEntryViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    PinEntryBack(enabled = state.visible)
    if (state.visible) {
        PinEntryScreen(
            state = state,
            onAction = viewModel::onAction,
            modifier = Modifier.fillMaxSize(),
        )
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Suppress("DEPRECATION")
@Composable
private fun PinEntryBack(enabled: Boolean) {
    if (LocalNavigationEventDispatcherOwner.current == null) return
    BackHandler(enabled = enabled) {}
}

@Composable
fun PinEntryScreen(
    state: PinEntryState,
    onAction: (PinEntryAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalFieldColors.current
    val inspection = LocalInspectionMode.current
    val progress = remember { Animatable(if (inspection) 1f else 0f) }
    LaunchedEffect(Unit) {
        if (!inspection) {
            progress.animateTo(1f, tween(PinEnterMillis))
        }
    }
    val interaction = remember { MutableInteractionSource() }
    Column(
        modifier = modifier
            .fillMaxSize()
            .graphicsLayer {
                val amount = progress.value
                alpha = amount
                translationY = (1f - amount) * 16.dp.toPx()
            }
            .background(colors.bg)
            .clickable(
                interactionSource = interaction,
                indication = null,
                onClick = {},
            )
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars),
    ) {
        when (val message = state.message) {
            PinEntryMessage.None -> Unit
            is PinEntryMessage.Wrong -> PinEntryMessageText(
                text = message.text.asString(),
                color = colors.danger,
            )
            is PinEntryMessage.Wait -> PinEntryMessageText(
                text = message.text.asString(),
                color = colors.ink2,
            )
        }
        Spacer(modifier = Modifier.weight(1f))
        PinEntry(
            filledCount = state.filledCount,
            onDigit = { onAction(PinEntryAction.Digit(it)) },
            onDelete = { onAction(PinEntryAction.Delete) },
            enabled = state.inputEnabled,
            animateEntrance = false,
        )
    }
}

@Composable
private fun PinEntryMessageText(
    text: String,
    color: Color,
) {
    Text(
        text = text,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        style = FieldTypography.body,
        color = color,
        textAlign = TextAlign.Center,
    )
}

@Preview(name = "Empty", widthDp = 390, heightDp = 844)
@Composable
private fun PinEntryEmptyPreview() {
    PinEntryPreview(PinEntryState(visible = true))
}

@Preview(name = "Empty, dark", widthDp = 390, heightDp = 844)
@Composable
private fun PinEntryEmptyDarkPreview() {
    PinEntryPreview(PinEntryState(visible = true), darkTheme = true)
}

@Preview(name = "Partial", widthDp = 390, heightDp = 844)
@Composable
private fun PinEntryPartialPreview() {
    PinEntryPreview(PinEntryState(visible = true, filledCount = 2))
}

@Preview(name = "Partial, dark", widthDp = 390, heightDp = 844)
@Composable
private fun PinEntryPartialDarkPreview() {
    PinEntryPreview(PinEntryState(visible = true, filledCount = 2), darkTheme = true)
}

@Preview(name = "Wrong", widthDp = 390, heightDp = 844)
@Composable
private fun PinEntryWrongPreview() {
    PinEntryPreview(
        PinEntryState(
            visible = true,
            message = PinEntryMessage.Wrong(UiText.Resource(Res.string.pin_wrong)),
        ),
    )
}

@Preview(name = "Wrong, dark", widthDp = 390, heightDp = 844)
@Composable
private fun PinEntryWrongDarkPreview() {
    PinEntryPreview(
        PinEntryState(
            visible = true,
            message = PinEntryMessage.Wrong(UiText.Resource(Res.string.pin_wrong)),
        ),
        darkTheme = true,
    )
}

@Preview(name = "Wait", widthDp = 390, heightDp = 844)
@Composable
private fun PinEntryWaitPreview() {
    PinEntryPreview(
        PinEntryState(
            visible = true,
            message = PinEntryMessage.Wait(UiText.Resource(Res.string.pin_wait, arrayOf(12))),
        ),
    )
}

@Preview(name = "Wait, dark", widthDp = 390, heightDp = 844)
@Composable
private fun PinEntryWaitDarkPreview() {
    PinEntryPreview(
        PinEntryState(
            visible = true,
            message = PinEntryMessage.Wait(UiText.Resource(Res.string.pin_wait, arrayOf(12))),
        ),
        darkTheme = true,
    )
}

@Composable
private fun PinEntryPreview(state: PinEntryState, darkTheme: Boolean = false) {
    FieldTheme(darkTheme = darkTheme) {
        PinEntryScreen(state = state, onAction = {})
    }
}
