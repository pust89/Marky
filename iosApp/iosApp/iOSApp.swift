import SwiftUI
import ComposeApp

@main
struct iOSApp: App {
    init() {
        InitKoinKt.doInitKoin { _ in
            PinLockRegistryKt.bindPinLockStore(store: KeychainPinLockStore())
        }
    }

    var body: some Scene {
        WindowGroup {
            ContentView()
                .onOpenURL { url in
                    MarkyDeeplinkRelayKt.submitMarkyDeeplink(raw: url.absoluteString)
                }
        }
    }
}