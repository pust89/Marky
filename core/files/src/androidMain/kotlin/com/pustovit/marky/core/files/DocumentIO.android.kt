package com.pustovit.marky.core.files

import android.content.ContentResolver
import android.net.Uri
import android.provider.OpenableColumns
import com.pustovit.marky.core.domain.Result
import kotlinx.coroutines.CancellationException

internal fun ContentResolver.writeDocument(uri: Uri, bytes: ByteArray): Boolean {
    return try {
        openOutputStream(uri)?.use { stream ->
            stream.write(bytes)
            true
        } ?: false
    } catch (cancelled: CancellationException) {
        throw cancelled
    } catch (_: Exception) {
        false
    }
}

internal fun ContentResolver.readDocument(uri: Uri): ByteArray? {
    return try {
        openInputStream(uri)?.use { stream -> stream.readBytes() }
    } catch (cancelled: CancellationException) {
        throw cancelled
    } catch (_: Exception) {
        null
    }
}

internal fun ContentResolver.displayName(uri: Uri): String? {
    return try {
        query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
            if (!cursor.moveToFirst()) return@use null
            val index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (index < 0) null else cursor.getString(index)?.takeIf { it.isNotBlank() }
        }
    } catch (cancelled: CancellationException) {
        throw cancelled
    } catch (_: Exception) {
        null
    }
}

internal fun savedFileResult(
    resolver: ContentResolver,
    uri: Uri,
    suggestedName: String,
    bytes: ByteArray,
): Result<SavedFile, FileSaveError> {
    if (!resolver.writeDocument(uri, bytes)) return Result.Error(FileSaveError.WriteFailed)
    return Result.Success(SavedFile(name = resolver.displayName(uri) ?: suggestedName))
}

internal fun pickedFileResult(
    resolver: ContentResolver,
    uri: Uri,
): Result<PickedFile, FilePickError> {
    val bytes = resolver.readDocument(uri) ?: return Result.Error(FilePickError.ReadFailed)
    val name = resolver.displayName(uri)
        ?: uri.lastPathSegment?.substringAfterLast('/')?.takeIf { it.isNotBlank() }
        ?: FALLBACK_PICKED_NAME
    return Result.Success(PickedFile(name = name, bytes = bytes))
}

private const val FALLBACK_PICKED_NAME = "note.md"
