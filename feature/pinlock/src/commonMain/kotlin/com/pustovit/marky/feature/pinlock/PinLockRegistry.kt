package com.pustovit.marky.feature.pinlock

object PinLockRegistry {
    var store: PinLockStore? = null
}

fun bindPinLockStore(store: PinLockStore) {
    PinLockRegistry.store = store
}

fun boundPinLockStore(): PinLockStore {
    return PinLockRegistry.store ?: error("PinLockStore is not registered")
}
