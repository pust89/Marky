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
import platform.Foundation.NSURL
import platform.UIKit.UIDocumentPickerViewController
import platform.UIKit.UIViewController
import platform.UniformTypeIdentifiers.UTType
import platform.UniformTypeIdentifiers.UTTypePlainText

private const val FALLBACK_PICKED_NAME = "note.md"

@Composable
actual fun rememberFilePicker(
    type: FileType,
    onResult: (Result<PickedFile, FilePickError>) -> Unit,
): FilePickerLauncher {
    val onResultState = rememberUpdatedState(onResult)
    val typeState = rememberUpdatedState(type)
    val pending = remember { PendingPick() }
    val delegate = remember { DocumentPickerDelegate() }
    val scope = remember { CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate) }
    return remember(delegate) {
        FilePickerLauncher {
            if (!pending.start()) return@FilePickerLauncher
            val presenter = topViewController()
            if (presenter == null) {
                pending.finish()
                onResultState.value(Result.Error(FilePickError.Unavailable))
                return@FilePickerLauncher
            }
            delegate.onPick = pick@{ urls ->
                if (!pending.active) return@pick
                val url = urls.firstOrNull()
                if (url == null) {
                    pending.finish()
                    return@pick
                }
                scope.launch {
                    val result = try {
                        withContext(fileIoDispatcher) {
                            readPickedFile(url)
                        }
                    } catch (cancelled: CancellationException) {
                        pending.finish()
                        throw cancelled
                    }
                    pending.finish()
                    onResultState.value(result)
                }
            }
            delegate.onCancel = cancel@{
                if (!pending.active) return@cancel
                pending.finish()
            }
            presentPicker(
                presenter = presenter,
                delegate = delegate,
                type = typeState.value,
                onFailed = {
                    pending.finish()
                    onResultState.value(Result.Error(FilePickError.Unavailable))
                },
            )
        }
    }
}

private fun presentPicker(
    presenter: UIViewController,
    delegate: DocumentPickerDelegate,
    type: FileType,
    onFailed: () -> Unit,
) {
    try {
        val picker = UIDocumentPickerViewController(
            forOpeningContentTypes = type.contentTypes(),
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

private fun readPickedFile(url: NSURL): Result<PickedFile, FilePickError> {
    val bytes = readFileBytes(url) ?: return Result.Error(FilePickError.ReadFailed)
    val name = url.singleSegmentName() ?: FALLBACK_PICKED_NAME
    return Result.Success(PickedFile(name = name, bytes = bytes))
}

private fun FileType.contentTypes(): List<UTType> {
    val types = when (this) {
        FileType.Markdown -> listOfNotNull(
            UTType.typeWithFilenameExtension("md"),
            UTType.typeWithFilenameExtension("markdown"),
            UTType.typeWithMIMEType("text/markdown"),
            UTType.typeWithMIMEType("text/x-markdown"),
        )
    }
    if (types.isNotEmpty()) return types
    return listOf(UTTypePlainText)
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
