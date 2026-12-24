import SwiftUI
import shared

struct ContentView: View {
    @StateObject private var model: AppModel
    let phase: ScenePhase
    let save: (String) -> Void

    init(savedState: String?, phase: ScenePhase, save: @escaping (String) -> Void) {
        _model = StateObject(wrappedValue: AppModel(savedState: savedState))
        self.phase = phase
        self.save = save
    }

    var body: some View {
        ZStack {
            Palette.background.ignoresSafeArea()
            if let screen = model.screen, let client = screen.client {
                browser(screen, client: client)
                    .transition(.move(edge: .trailing))
            } else {
                MenuView(open: model.open)
            }
        }
        .tint(Palette.primary)
        .animation(.easeInOut(duration: 0.22), value: model.screen?.client != nil)
        .onAppear { model.changePhase(phase, save: save) }
        .onChange(of: phase) { model.changePhase($0, save: save) }
    }

    private func browser(_ screen: IosScreen, client: LoadingType) -> some View {
        VStack(spacing: 0) {
            HStack(spacing: 10) {
                Button(action: model.back) { Image(systemName: "arrow.left").frame(width: 44, height: 44) }
                    .accessibilityLabel("Back")
                Text(screen.showingDetails ? "Pokémon details" : "Pokédex")
                    .font(.title3.bold()).lineLimit(1).minimumScaleFactor(0.72)
                    .accessibilityAddTraits(.isHeader)
                Spacer(minLength: 0)
                Text(client == .ktor ? "Ktor" : "Ktorfit")
                    .font(.subheadline.weight(.semibold))
                    .padding(.horizontal, 12).padding(.vertical, 6)
                    .foregroundColor(client == .ktor ? Palette.violet.ink : Palette.mint.ink)
                    .background(client == .ktor ? Palette.violet.fill : Palette.mint.fill, in: Capsule())
                Button(action: model.refresh) { Image(systemName: "arrow.clockwise").frame(width: 44, height: 44) }
                    .accessibilityLabel("Refresh")
                    .disabled(screen.loading || screen.refreshing)
            }
            .padding(.horizontal, 6).padding(.vertical, 8)
            .tint(Palette.text)

            if let error = screen.refreshError {
                HStack {
                    Text(error).font(.subheadline)
                    Spacer()
                    Button("Try again", action: model.refresh).font(.subheadline.bold()).tint(.white)
                }
                .foregroundColor(.white)
                .padding().background(Palette.ink, in: RoundedRectangle(cornerRadius: 12))
                .padding(.horizontal, 16)
            }

            ZStack(alignment: .top) {
                // Keep the grid mounted so returning from a card preserves scroll position.
                CatalogView(items: screen.items, select: model.select)
                    .opacity(screen.showingDetails ? 0 : 1)
                    .accessibilityHidden(screen.showingDetails)
                    .allowsHitTesting(!screen.showingDetails)
                if screen.showingDetails, let pokemon = screen.pokemon {
                    DetailsView(pokemon: pokemon)
                        .transition(.move(edge: .trailing))
                }
                if screen.loading {
                    ProgressView("Loading Pokémon…").frame(maxWidth: .infinity, maxHeight: .infinity)
                } else if let message = screen.error {
                    status("Couldn’t load Pokémon", message: message)
                } else if !screen.showingDetails && screen.items.isEmpty {
                    status("No Pokémon found")
                } else if screen.refreshing {
                    ProgressView().padding(10).background(Palette.card, in: Circle())
                }
            }
            .frame(maxWidth: .infinity, maxHeight: .infinity)
            .animation(.easeInOut(duration: 0.2), value: screen.showingDetails)
            .refreshable { await model.pullToRefresh() }
        }
        .foregroundColor(Palette.text)
        .background(Palette.background)
        .accessibilityAction(.escape, model.back)
        .simultaneousGesture(DragGesture(minimumDistance: 24).onEnded { gesture in
            let delta = gesture.translation
            if gesture.startLocation.x < 28 && delta.width > 75 && delta.width > abs(delta.height) * 2 {
                model.back()
            }
        })
    }

    private func status(_ title: String, message: String? = nil) -> some View {
        VStack(spacing: 16) {
            Text(title).font(.title2.bold())
            if let message { Text(message).foregroundColor(Palette.muted) }
            Button("Try again", action: model.refresh)
                .foregroundColor(Palette.onPrimary)
                .controlSize(.large)
                .buttonStyle(.borderedProminent).buttonBorderShape(.capsule)
        }
        .multilineTextAlignment(.center).padding()
        .frame(maxWidth: .infinity, maxHeight: .infinity)
    }
}
