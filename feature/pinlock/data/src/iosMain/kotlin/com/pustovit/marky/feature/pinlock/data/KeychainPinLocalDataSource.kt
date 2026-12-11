package com.pustovit.marky.feature.pinlock.data

import kotlinx.cinterop.BetaInteropApi
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.alloc
import kotlinx.cinterop.convert
import kotlinx.cinterop.memScoped
import kotlinx.cinterop.ptr
import kotlinx.cinterop.readBytes
import kotlinx.cinterop.reinterpret
import kotlinx.cinterop.usePinned
import kotlinx.cinterop.value
import platform.CoreFoundation.CFAutorelease
import platform.CoreFoundation.CFDictionaryAddValue
import platform.CoreFoundation.CFDictionaryCreateMutable
import platform.CoreFoundation.CFDictionaryRef
import platform.CoreFoundation.CFStringRef
import platform.CoreFoundation.CFTypeRef
import platform.CoreFoundation.CFTypeRefVar
import kotlinx.cinterop.COpaquePointerVar
import platform.CoreFoundation.kCFBooleanFalse
import platform.CoreFoundation.kCFBooleanTrue
import platform.Foundation.CFBridgingRelease
import platform.Foundation.CFBridgingRetain
import platform.Foundation.NSData
import platform.Foundation.NSString
import platform.Foundation.create
import platform.Security.SecItemAdd
import platform.Security.SecItemCopyMatching
import platform.Security.SecItemDelete
import platform.Security.SecItemUpdate
import platform.Security.errSecItemNotFound
import platform.Security.errSecSuccess
import platform.Security.kSecAttrAccessible
import platform.Security.kSecAttrAccessibleAfterFirstUnlock
import platform.Security.kSecAttrAccount
import platform.Security.kSecAttrService
import platform.Security.kSecAttrSynchronizable
import platform.Security.kSecClass
import platform.Security.kSecClassGenericPassword
import platform.Security.kSecMatchLimit
import platform.Security.kSecMatchLimitOne
import platform.Security.kSecReturnData
import platform.Security.kSecValueData

@OptIn(ExperimentalForeignApi::class, BetaInteropApi::class)
internal class KeychainPinLocalDataSource : PinLocalDataSource {
    override fun read(): PinStoredBytes {
        val service = bridge(SERVICE)
        val account = bridge(ACCOUNT)
        val query = dictionary(
            kSecClass to kSecClassGenericPassword,
            kSecAttrService to service,
            kSecAttrAccount to account,
            kSecAttrSynchronizable to kCFBooleanFalse,
            kSecReturnData to kCFBooleanTrue,
            kSecMatchLimit to kSecMatchLimitOne,
        )
        return try {
            memScoped {
                val result = alloc<CFTypeRefVar>()
                when (SecItemCopyMatching(query, result.ptr)) {
                    errSecSuccess -> {
                        val item = result.reinterpret<COpaquePointerVar>().value
                        val bytes = (CFBridgingRelease(item) as? NSData)?.toByteArray()
                        if (bytes == null) {
                            PinStoredBytes(bytes = null, unreadable = true)
                        } else {
                            PinStoredBytes(bytes = bytes, unreadable = false)
                        }
                    }
                    errSecItemNotFound -> PinStoredBytes(bytes = null, unreadable = false)
                    else -> PinStoredBytes(bytes = null, unreadable = true)
                }
            }
        } finally {
            CFBridgingRelease(service)
            CFBridgingRelease(account)
        }
    }

    override fun write(bytes: ByteArray) {
        val service = bridge(SERVICE)
        val account = bridge(ACCOUNT)
        val data = CFBridgingRetain(bytes.toNSData())
        val query = dictionary(
            kSecClass to kSecClassGenericPassword,
            kSecAttrService to service,
            kSecAttrAccount to account,
            kSecAttrSynchronizable to kCFBooleanFalse,
        )
        val update = dictionary(
            kSecValueData to data,
            kSecAttrAccessible to kSecAttrAccessibleAfterFirstUnlock,
        )
        try {
            if (SecItemUpdate(query, update) == errSecItemNotFound) {
                val add = dictionary(
                    kSecClass to kSecClassGenericPassword,
                    kSecAttrService to service,
                    kSecAttrAccount to account,
                    kSecAttrSynchronizable to kCFBooleanFalse,
                    kSecValueData to data,
                    kSecAttrAccessible to kSecAttrAccessibleAfterFirstUnlock,
                )
                SecItemAdd(add, null)
            }
        } finally {
            CFBridgingRelease(service)
            CFBridgingRelease(account)
            CFBridgingRelease(data)
        }
    }

    override fun clear() {
        val service = bridge(SERVICE)
        val account = bridge(ACCOUNT)
        val query = dictionary(
            kSecClass to kSecClassGenericPassword,
            kSecAttrService to service,
            kSecAttrAccount to account,
            kSecAttrSynchronizable to kCFBooleanFalse,
        )
        try {
            SecItemDelete(query)
        } finally {
            CFBridgingRelease(service)
            CFBridgingRelease(account)
        }
    }

    private companion object {
        const val SERVICE = "com.pustovit.marky.pinlock"
        const val ACCOUNT = "record"

        fun bridge(value: String): CFTypeRef? = CFBridgingRetain(NSString.create(string = value))

        fun dictionary(vararg pairs: Pair<CFStringRef?, CFTypeRef?>): CFDictionaryRef? {
            val dict = CFDictionaryCreateMutable(null, pairs.size.convert(), null, null)
            pairs.forEach { (key, value) ->
                CFDictionaryAddValue(dict, key, value)
            }
            CFAutorelease(dict)
            return dict
        }
    }
}

@OptIn(ExperimentalForeignApi::class, BetaInteropApi::class)
private fun ByteArray.toNSData(): NSData {
    if (isEmpty()) return NSData()
    return usePinned { pinned ->
        NSData.create(bytes = pinned.addressOf(0), length = size.toULong())
    }
}

@OptIn(ExperimentalForeignApi::class)
private fun NSData.toByteArray(): ByteArray? {
    val size = length.toLong()
    if (size == 0L) return ByteArray(0)
    if (size > Int.MAX_VALUE) return null
    val pointer = bytes ?: return null
    return pointer.readBytes(size.toInt())
}
