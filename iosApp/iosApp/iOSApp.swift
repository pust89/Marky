import SwiftUI
import ComposeApp

@main
struct iOSApp: App {
    init() {
        InitKoinKt.doInitKoin(config: nil)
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