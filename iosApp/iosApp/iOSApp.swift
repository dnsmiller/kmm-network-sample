import SwiftUI
import shared

@main
struct iOSApp: App {
    var body: some Scene {
        WindowGroup { SceneRoot() }
    }
}

private struct SceneRoot: View {
    @Environment(\.scenePhase) private var phase
    @SceneStorage("decompose.navigation.v1") private var savedState: String?

    var body: some View {
        ContentView(savedState: savedState, phase: phase) { savedState = $0 }
    }
}

@MainActor
final class AppModel: ObservableObject {
    @Published private(set) var screen: IosScreen?
    private let root: IosRoot

    init(savedState: String?) {
        root = IosRootKt.doInitIOSShared(savedState: savedState)
        root.observe { [weak self] screen in
            self?.screen = screen
        }
    }

    deinit { root.close() }

    func changePhase(_ phase: ScenePhase, save: (String) -> Void) {
        switch phase {
        case .active: root.resume()
        case .inactive: root.pause()
        case .background:
            save(root.saveState())
            root.stop()
        @unknown default: root.pause()
        }
    }

    func open(_ client: LoadingType) { root.open(client: client) }
    func select(_ pokemon: Pokemon) { root.select(pokemon: pokemon) }
    func back() { root.back() }
    func refresh() { root.refresh() }

    func pullToRefresh() async {
        refresh()
        // Keep the native spinner visible until the shared request finishes.
        for await value in $screen.values {
            if value?.refreshing != true { return }
        }
    }
}
