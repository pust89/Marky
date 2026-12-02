package com.pustovit.marky.core.files

import androidx.compose.runtime.Composable
import com.pustovit.marky.core.domain.Result

fun interface FilePickerLauncher {
    fun launch()
}

/**
 * Opens the system file picker for a single file of [type].
 *
 * [onResult] is called once the picked file is read. It isn't called if the user cancels.
 */
@Composable
expect fun rememberFilePicker(
    type: FileType,
    onResult: (Result<PickedFile, FilePickError>) -> Unit,
): FilePickerLauncher
