package com.pustovit.marky.core.files

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext
import com.pustovit.marky.core.domain.Result
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
actual fun rememberFilePicker(
    type: FileType,
    onResult: (Result<PickedFile, FilePickError>) -> Unit,
): FilePickerLauncher {
    val resolver = LocalContext.current.applicationContext.contentResolver
    val onResultState = rememberUpdatedState(onResult)
    val typeState = rememberUpdatedState(type)
    val pending = remember { PendingPick() }
    val scope = remember { CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (!pending.active) return@rememberLauncherForActivityResult
        if (uri == null) {
            pending.finish()
            return@rememberLauncherForActivityResult
        }
        scope.launch {
            val result = try {
                withContext(fileIoDispatcher) {
                    pickedFileResult(resolver, uri)
                }
            } catch (cancelled: CancellationException) {
                pending.finish()
                throw cancelled
            }
            pending.finish()
            onResultState.value(result)
        }
    }
    return remember(launcher) {
        FilePickerLauncher {
            if (!pending.start()) return@FilePickerLauncher
            try {
                launcher.launch(typeState.value.mimeTypes())
            } catch (cancelled: CancellationException) {
                pending.finish()
                throw cancelled
            } catch (_: Exception) {
                pending.finish()
                onResultState.value(Result.Error(FilePickError.Unavailable))
            }
        }
    }
}

private class PendingPick {
    var active: Boolean = false
        private set

    fun start(): Boolean {
        if (active) return false
        active = true
        return true
    }

    fun finish() {
        active = false
    }
}

private fun FileType.mimeTypes(): Array<String> {
    return when (this) {
        FileType.Markdown -> arrayOf(
            "text/markdown",
            "text/x-markdown",
            "text/plain",
        )
    }
}
