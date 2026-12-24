import SwiftUI
import shared

private func number(_ id: String) -> String {
    "#" + String(repeating: "0", count: max(0, 3 - id.count)) + id
}

struct CatalogView: View {
    let items: [Pokemon]
    let select: (Pokemon) -> Void

    var body: some View {
        RefreshScroll {
            LazyVGrid(columns: [GridItem(.adaptive(minimum: 144), spacing: 12)], spacing: 12) {
                ForEach(items, id: \.id) { pokemon in
                    let colors = Palette.artwork(pokemon.id)
                    Button { select(pokemon) } label: {
                        VStack(spacing: 4) {
                            Text(number(pokemon.id)).font(.caption.weight(.semibold))
                                .frame(maxWidth: .infinity, alignment: .leading)
                            Artwork(url: MappingKt.getImageUrl(id: pokemon.id))
                                .frame(height: 108)
                            Text(pokemon.name.capitalized)
                                .font(.headline).lineLimit(1).minimumScaleFactor(0.72)
                        }
                        .foregroundColor(colors.ink)
                        .padding(14)
                        .background(colors.fill, in: RoundedRectangle(cornerRadius: 28))
                    }
                    .buttonStyle(.plain)
                    .accessibilityIdentifier("pokemon." + pokemon.id)
                }
            }
            .padding(16)
        }
    }
}

struct DetailsView: View {
    let pokemon: DetailedPokemon

    var body: some View {
        IllustratedLayout {
            Color.clear.aspectRatio(1.12, contentMode: .fit)
                .overlay { Artwork(url: pokemon.imageUrl, detailed: true).padding(24) }
                .background(Palette.artwork(pokemon.id).fill, in: RoundedRectangle(cornerRadius: 28))
        } content: {
            VStack(alignment: .leading, spacing: 6) {
                Text(number(pokemon.id)).font(.headline).foregroundColor(Palette.primary)
                Text(pokemon.name.capitalized).font(.largeTitle.bold())
                    .accessibilityAddTraits(.isHeader)
                HStack(spacing: 12) {
                    metric("Height", icon: "arrow.up.and.down", value: pokemon.heightMeters, unit: "m")
                    metric("Weight", icon: "scalemass", value: pokemon.weightKilograms, unit: "kg")
                }
                .padding(.top, 14)
            }
        }
    }

    private func metric(_ title: String, icon: String, value: Double, unit: String) -> some View {
        VStack(alignment: .leading, spacing: 8) {
            HStack(spacing: 6) {
                Image(systemName: icon).foregroundColor(Palette.primary)
                Text(title)
            }
            .font(.subheadline.weight(.medium))
            Text(value.formatted(.number.precision(.fractionLength(1))) + " " + unit)
                .font(.title2.bold()).minimumScaleFactor(0.7).lineLimit(1)
        }
        .frame(maxWidth: .infinity, alignment: .leading)
        .padding(16)
        .background(Palette.card, in: RoundedRectangle(cornerRadius: 16))
        .accessibilityElement(children: .combine)
    }
}

private struct Artwork: View {
    let url: String
    var detailed = false
    @State private var attempt = 0

    var body: some View {
        AsyncImage(url: URL(string: url)) { phase in
            switch phase {
            case .success(let image):
                image.resizable().scaledToFit().accessibilityHidden(true)
            case .failure:
                VStack {
                    Image(systemName: "photo").accessibilityLabel("Image unavailable")
                    if detailed {
                        Button("Retry image") { attempt += 1 }.buttonStyle(.bordered)
                    }
                }
            default:
                Image("Pokeball").resizable().scaledToFit().padding(16).opacity(0.24)
                    .accessibilityHidden(true)
            }
        }
        .id(attempt)
        .frame(maxWidth: .infinity, maxHeight: .infinity)
    }
}
