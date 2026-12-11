import ComposeApp
import Foundation
import Security

final class KeychainPinLockStore: PinLockStore {
    private let service = "com.pustovit.marky.pinlock"
    private let account = "record"

    func read() -> PinLockBlob {
        var query = baseQuery()
        query[kSecReturnData as String] = true
        query[kSecMatchLimit as String] = kSecMatchLimitOne
        var item: CFTypeRef?
        let status = SecItemCopyMatching(query as CFDictionary, &item)
        switch status {
        case errSecSuccess:
            guard let data = item as? Data else {
                return PinLockBlob(bytes: nil, unreadable: true)
            }
            return PinLockBlob(bytes: kotlinBytes(from: data), unreadable: false)
        case errSecItemNotFound:
            return PinLockBlob(bytes: nil, unreadable: false)
        default:
            return PinLockBlob(bytes: nil, unreadable: true)
        }
    }

    func write(bytes: KotlinByteArray) {
        let data = foundationData(from: bytes)
        let query = baseQuery()
        let update: [String: Any] = [
            kSecValueData as String: data,
            kSecAttrAccessible as String: kSecAttrAccessibleAfterFirstUnlock,
        ]
        let status = SecItemUpdate(query as CFDictionary, update as CFDictionary)
        if status == errSecItemNotFound {
            var add = query
            add[kSecValueData as String] = data
            add[kSecAttrAccessible as String] = kSecAttrAccessibleAfterFirstUnlock
            SecItemAdd(add as CFDictionary, nil)
        }
    }

    func clear() {
        SecItemDelete(baseQuery() as CFDictionary)
    }

    private func baseQuery() -> [String: Any] {
        [
            kSecClass as String: kSecClassGenericPassword,
            kSecAttrService as String: service,
            kSecAttrAccount as String: account,
            kSecAttrSynchronizable as String: kCFBooleanFalse as Any,
        ]
    }
}

private func kotlinBytes(from data: Data) -> KotlinByteArray {
    let array = KotlinByteArray(size: Int32(data.count))
    data.withUnsafeBytes { raw in
        let bytes = raw.bindMemory(to: Int8.self)
        for index in 0..<data.count {
            array.set(index: Int32(index), value: bytes[index])
        }
    }
    return array
}

private func foundationData(from array: KotlinByteArray) -> Data {
    let count = Int(array.size)
    var data = Data(count: count)
    data.withUnsafeMutableBytes { raw in
        let dest = raw.bindMemory(to: Int8.self)
        for index in 0..<count {
            dest[index] = array.get(index: Int32(index))
        }
    }
    return data
}
