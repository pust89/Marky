package com.pustovit.marky.core.files

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import com.pustovit.marky.core.domain.Result
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import platform.UIKit.UIDocumentPickerViewController
import platform.UIKit.UIViewController

@Composable
actual fun rememberFileSaver(
    onResult: (Result<SavedFile, FileSaveError>) -> Unit,
): FileSaverLauncher {
    val onResultState = rememberUpdatedState(onResult)
    val pending = remember { PendingSave() }
    val delegate = remember { DocumentPickerDelegate() }
    val scope = remember { CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate) }
    return remember(delegate) {
        FileSaverLauncher { fileName, _, bytes ->
            val safeName = sanitizeFileName(fileName)
            if (!pending.start()) return@FileSaverLauncher
            val snapshot = bytes.copyOf()
            scope.launch {
                val temp = try {
                    withContext(fileIoDispatcher) {
                        writeTemporaryFile(safeName, snapshot)
                    }
                } catch (cancelled: CancellationException) {
                    pending.finish()
                    throw cancelled
                }
                if (temp == null) {
                    pending.finish()
                    onResultState.value(Result.Error(FileSaveError.WriteFailed))
                    return@launch
                }
                val presenter = topViewController()
                if (presenter == null) {
                    deleteItem(temp.directory)
                    pending.finish()
                    onResultState.value(Result.Error(FileSaveError.Unavailable))
                    return@launch
                }
                delegate.onPick = pick@{ urls ->
                    if (!pending.active) return@pick
                    val savedName = urls.firstOrNull()?.singleSegmentName() ?: safeName
                    deleteItem(temp.directory)
                    pending.finish()
                    onResultState.value(Result.Success(SavedFile(name = savedName)))
                }
                delegate.onCancel = cancel@{
                    if (!pending.active) return@cancel
                    deleteItem(temp.directory)
                    pending.finish()
                }
                presentExport(
                    presenter = presenter,
                    delegate = delegate,
                    temp = temp,
                    onFailed = {
                        deleteItem(temp.directory)
                        pending.finish()
                        onResultState.value(Result.Error(FileSaveError.Unavailable))
                    },
                )
            }
        }
    }
}

private fun presentExport(
    presenter: UIViewController,
    delegate: DocumentPickerDelegate,
    temp: TemporaryFile,
    onFailed: () -> Unit,
) {
    try {
        val picker = UIDocumentPickerViewController(
            forExportingURLs = listOf(temp.file),
            asCopy = true,
        )
        picker.allowsMultipleSelection = false
        picker.delegate = delegate
        presenter.presentViewController(picker, animated = true, completion = null)
    } catch (cancelled: CancellationException) {
        throw cancelled
    } catch (_: Exception) {
        onFailed()
    }
}

private class PendingSave {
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
