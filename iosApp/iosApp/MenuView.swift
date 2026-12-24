import SwiftUI
import shared

struct MenuView: View {
    let open: (LoadingType) -> Void

    var body: some View {
        IllustratedLayout {
            Hero()
        } content: {
            VStack(alignment: .leading, spacing: 12) {
                Text("Choose a client").font(.title2.bold()).padding(.bottom, 4)
                    .accessibilityAddTraits(.isHeader)
                clientCard("Ktor", subtitle: "Direct HTTP requests", icon: "chevron.left.forwardslash.chevron.right",
                           colors: Palette.violet, client: .ktor)
                clientCard("Ktorfit", subtitle: "Generated API client", icon: "square.3.layers.3d",
                           colors: Palette.mint, client: .ktorfit)
            }
            .foregroundColor(Palette.text)
        }
    }

    private func clientCard(_ name: String, subtitle: String, icon: String,
                            colors: Palette.Pair, client: LoadingType) -> some View {
        Button { open(client) } label: {
            HStack(spacing: 14) {
                Image(systemName: icon).font(.system(size: 20, weight: .semibold))
                    .foregroundColor(colors.ink)
                    .frame(width: 52, height: 52)
                    .background(colors.fill, in: RoundedRectangle(cornerRadius: 16))
                VStack(alignment: .leading, spacing: 3) {
                    Text(name).font(.title3.bold())
                    Text(subtitle).font(.subheadline).foregroundColor(Palette.muted)
                }
                Spacer(minLength: 0)
                Image(systemName: "arrow.right").font(.title3.weight(.medium))
            }
            .padding(18).background(Palette.card, in: RoundedRectangle(cornerRadius: 28))
        }
        .buttonStyle(.plain)
        .accessibilityIdentifier("client." + name)
    }
}

private struct Hero: View {
    @Environment(\.dynamicTypeSize) private var typeSize

    var body: some View {
        VStack(alignment: .leading, spacing: 10) {
            Text("PokéAPI").font(.subheadline.bold())
                .padding(.horizontal, 12).padding(.vertical, 6)
                .foregroundColor(.white).background(Palette.ink, in: Capsule())
            Text("Pokédex").font(.system(size: 46, weight: .black)).tracking(-2)
                .accessibilityAddTraits(.isHeader)
            Text("Explore the first\n100 Pokémon").font(.body.weight(.medium))
                .padding(.bottom, typeSize > .large ? 190 : 0)
        }
        .padding(24)
        .foregroundColor(Palette.ink)
        .frame(maxWidth: .infinity, minHeight: 286, alignment: .topLeading)
        .background {
            GeometryReader { proxy in
                let size = min(proxy.size.width * 0.57, 214)
                Canvas { context, bounds in
                    let center = CGPoint(x: bounds.width * 0.8, y: bounds.height * 0.78)
                    for ratio in [0.36, 0.46, 0.56] {
                        let radius = bounds.width * ratio
                        let circle = CGRect(x: center.x - radius, y: center.y - radius,
                                            width: radius * 2, height: radius * 2)
                        context.stroke(Path(ellipseIn: circle), with: .color(.white.opacity(0.43)), lineWidth: 2)
                    }
                    for x in 0..<5 {
                        for y in 0..<3 {
                            let dot = CGRect(x: CGFloat(24 + x * 10), y: bounds.height - CGFloat(28 + y * 10),
                                             width: 3.2, height: 3.2)
                            context.fill(Path(ellipseIn: dot), with: .color(Palette.ink.opacity(0.4)))
                        }
                    }
                }
                Image("Pokeball").resizable().frame(width: size, height: size)
                    .position(x: proxy.size.width - size / 2 + 18, y: proxy.size.height - size / 2 + 22)
                    .accessibilityHidden(true)
            }
            .background(Palette.sunshine)
        }
        .clipShape(RoundedRectangle(cornerRadius: 32))
    }
}
