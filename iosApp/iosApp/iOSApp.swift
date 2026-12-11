import SwiftUI
import ComposeApp

@main
struct iOSApp: App {
    @Environment(\.scenePhase) private var scenePhase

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
                .onChange(of: scenePhase) { _, phase in
                    if phase == .background {
                        PinLockSignalsKt.notifyPinBackground()
                    } else {
                        PinLockSignalsKt.notifyPinForeground()
                    }
                }
        }
    }
}