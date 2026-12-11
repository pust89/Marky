package com.pustovit.marky.core.designsystem.component

import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.pustovit.marky.core.designsystem.theme.FieldPreview
import com.pustovit.marky.core.designsystem.theme.LocalFieldColors

@Composable
fun FieldSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val colors = LocalFieldColors.current
    Switch(
        checked = checked,
        onCheckedChange = onCheckedChange,
        modifier = modifier,
        enabled = enabled,
        colors = SwitchDefaults.colors(
            checkedThumbColor = colors.onSage,
            checkedTrackColor = colors.sage,
            checkedBorderColor = colors.sage,
            uncheckedThumbColor = colors.surface,
            uncheckedTrackColor = colors.sunken,
            uncheckedBorderColor = colors.line,
            disabledCheckedThumbColor = colors.disabledFg,
            disabledCheckedTrackColor = colors.disabledBg,
            disabledCheckedBorderColor = colors.disabledBg,
            disabledUncheckedThumbColor = colors.disabledFg,
            disabledUncheckedTrackColor = colors.disabledBg,
            disabledUncheckedBorderColor = colors.line,
        ),
    )
}

@Preview(name = "Off")
@Composable
private fun FieldSwitchOffPreview() {
    FieldPreview { FieldSwitch(checked = false, onCheckedChange = {}) }
}

@Preview(name = "Off, dark")
@Composable
private fun FieldSwitchOffDarkPreview() {
    FieldPreview(darkTheme = true) { FieldSwitch(checked = false, onCheckedChange = {}) }
}

@Preview(name = "On")
@Composable
private fun FieldSwitchOnPreview() {
    FieldPreview { FieldSwitch(checked = true, onCheckedChange = {}) }
}

@Preview(name = "On, dark")
@Composable
private fun FieldSwitchOnDarkPreview() {
    FieldPreview(darkTheme = true) { FieldSwitch(checked = true, onCheckedChange = {}) }
}

@Preview(name = "Disabled")
@Composable
private fun FieldSwitchDisabledPreview() {
    FieldPreview { FieldSwitch(checked = false, onCheckedChange = {}, enabled = false) }
}

@Preview(name = "Disabled, dark")
@Composable
private fun FieldSwitchDisabledDarkPreview() {
    FieldPreview(darkTheme = true) {
        FieldSwitch(checked = false, onCheckedChange = {}, enabled = false)
    }
}
