package com.pustovit.marky.core.files

import kotlinx.cinterop.BetaInteropApi
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.readBytes
import kotlinx.cinterop.usePinned
import kotlinx.coroutines.CancellationException
import platform.Foundation.NSData
import platform.Foundation.NSFileManager
import platform.Foundation.NSTemporaryDirectory
import platform.Foundation.NSURL
import platform.Foundation.NSUUID
import platform.Foundation.create

@OptIn(ExperimentalForeignApi::class, BetaInteropApi::class)
internal fun ByteArray.toNSData(): NSData {
    if (isEmpty()) return NSData()
    return usePinned { pinned ->
        NSData.create(bytes = pinned.addressOf(0), length = size.toULong())
    }
}

@OptIn(ExperimentalForeignApi::class)
internal fun NSData.toByteArray(): ByteArray? {
    val size = length.toLong()
    if (size == 0L) return ByteArray(0)
    if (size > Int.MAX_VALUE) return null
    val pointer = bytes ?: return null
    return pointer.readBytes(size.toInt())
}

internal class TemporaryFile(
    val directory: NSURL,
    val file: NSURL,
)

@OptIn(ExperimentalForeignApi::class, BetaInteropApi::class)
internal fun writeTemporaryFile(fileName: String, bytes: ByteArray): TemporaryFile? {
    val manager = NSFileManager.defaultManager
    val root = NSTemporaryDirectory().trimEnd('/')
    val directoryPath = "$root/marky-${NSUUID().UUIDString}"
    val created = manager.createDirectoryAtPath(
        path = directoryPath,
        withIntermediateDirectories = true,
        attributes = null,
        error = null,
    )
    if (!created) return null
    val directory = NSURL.fileURLWithPath(directoryPath, isDirectory = true)
    val filePath = "$directoryPath/$fileName"
    val wrote = manager.createFileAtPath(
        path = filePath,
        contents = bytes.toNSData(),
        attributes = null,
    )
    if (!wrote) {
        deleteItem(directory)
        return null
    }
    val file = NSURL.fileURLWithPath(filePath, isDirectory = false)
    return TemporaryFile(directory = directory, file = file)
}

@OptIn(ExperimentalForeignApi::class)
internal fun deleteItem(url: NSURL) {
    NSFileManager.defaultManager.removeItemAtURL(url, error = null)
}

@OptIn(ExperimentalForeignApi::class, BetaInteropApi::class)
internal fun readFileBytes(url: NSURL): ByteArray? {
    val scoped = url.startAccessingSecurityScopedResource()
    try {
        val data = NSData.create(contentsOfURL = url) ?: return null
        return data.toByteArray()
    } catch (cancelled: CancellationException) {
        throw cancelled
    } catch (_: Exception) {
        return null
    } finally {
        if (scoped) url.stopAccessingSecurityScopedResource()
    }
}

internal fun NSURL.singleSegmentName(): String? {
    return lastPathComponent?.takeIf { it.isNotBlank() }
}
