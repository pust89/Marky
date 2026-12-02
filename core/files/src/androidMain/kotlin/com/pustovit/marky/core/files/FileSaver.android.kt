package com.pustovit.marky.core.files

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContract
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
actual fun rememberFileSaver(
    onResult: (Result<SavedFile, FileSaveError>) -> Unit,
): FileSaverLauncher {
    val resolver = LocalContext.current.applicationContext.contentResolver
    val onResultState = rememberUpdatedState(onResult)
    val pending = remember { PendingSave() }
    val scope = remember { CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate) }
    val launcher = rememberLauncherForActivityResult(CreateDocumentContract()) { uri ->
        if (!pending.active) return@rememberLauncherForActivityResult
        if (uri == null) {
            pending.finish()
            return@rememberLauncherForActivityResult
        }
        val fileName = pending.fileName
        val bytes = pending.bytes
        scope.launch {
            val result = try {
                withContext(fileIoDispatcher) {
                    savedFileResult(resolver, uri, fileName, bytes)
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
        FileSaverLauncher { fileName, mimeType, bytes ->
            val safeName = sanitizeFileName(fileName)
            if (!pending.start(safeName, bytes.copyOf())) return@FileSaverLauncher
            try {
                launcher.launch(CreateDocumentRequest(fileName = safeName, mimeType = mimeType))
            } catch (cancelled: CancellationException) {
                pending.finish()
                throw cancelled
            } catch (_: Exception) {
                pending.finish()
                onResultState.value(Result.Error(FileSaveError.Unavailable))
            }
        }
    }
}

private class PendingSave {
    var active: Boolean = false
        private set
    var fileName: String = ""
        private set
    var bytes: ByteArray = ByteArray(0)
        private set

    fun start(fileName: String, bytes: ByteArray): Boolean {
        if (active) return false
        active = true
        this.fileName = fileName
        this.bytes = bytes
        return true
    }

    fun finish() {
        active = false
        bytes = ByteArray(0)
    }
}

private data class CreateDocumentRequest(
    val fileName: String,
    val mimeType: String,
)

private class CreateDocumentContract : ActivityResultContract<CreateDocumentRequest, Uri?>() {
    override fun createIntent(context: Context, input: CreateDocumentRequest): Intent {
        val mimeType = input.mimeType.ifBlank { DEFAULT_MIME_TYPE }
        return Intent(Intent.ACTION_CREATE_DOCUMENT)
            .addCategory(Intent.CATEGORY_OPENABLE)
            .setType(mimeType)
            .putExtra(Intent.EXTRA_TITLE, input.fileName)
    }

    override fun parseResult(resultCode: Int, intent: Intent?): Uri? {
        if (resultCode != Activity.RESULT_OK) return null
        return intent?.data
    }

    private companion object {
        const val DEFAULT_MIME_TYPE = "application/octet-stream"
    }
}
