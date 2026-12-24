import SwiftUI

private extension UIColor {
    convenience init(hex: Int) {
        self.init(red: CGFloat(hex >> 16) / 255, green: CGFloat((hex >> 8) & 255) / 255,
                  blue: CGFloat(hex & 255) / 255, alpha: 1)
    }
}

enum Palette {
    struct Pair {
        let fill: Color
        let ink: Color
    }

    private static func adaptive(_ light: Int, _ dark: Int) -> Color {
        Color(UIColor { UIColor(hex: $0.userInterfaceStyle == .dark ? dark : light) })
    }

    static let ink = Color(UIColor(hex: 0x192034))
    static let sunshine = Color(UIColor(hex: 0xFFD450))
    static let text = adaptive(0x192034, 0xF0F0FB)
    static let muted = adaptive(0x555C70, 0xBEC2D5)
    static let background = adaptive(0xF5F5FA, 0x11131D)
    static let card = adaptive(0xFFFFFF, 0x202433)
    static let primary = adaptive(0x5142B8, 0xC8BDFF)
    static let onPrimary = adaptive(0xFFFFFF, 0x192034)
    static let violet = Pair(fill: adaptive(0xE9E4FF, 0x41376B), ink: adaptive(0x4633A3, 0xE9E4FF))
    static let mint = Pair(fill: adaptive(0xC7F3E7, 0x174B45), ink: adaptive(0x005A4D, 0xAEF7E6))
    static let peach = Pair(fill: adaptive(0xFFE4C4, 0x633A28), ink: adaptive(0x813C12, 0xFFDFC5))

    static func artwork(_ id: String) -> Pair {
        switch (Int(id) ?? 0) % 3 {
        case 1: return mint
        case 2: return peach
        default: return violet
        }
    }
}

struct IllustratedLayout<Illustration: View, Content: View>: View {
    @ViewBuilder let illustration: () -> Illustration
    @ViewBuilder let content: () -> Content

    var body: some View {
        GeometryReader { proxy in
            let wide = proxy.size.width >= 600
            RefreshScroll {
                Group {
                    if wide {
                        HStack(spacing: 24) {
                            illustration()
                                .frame(width: min(448, (proxy.size.width - 64) / 2, max(256, proxy.size.height - 40)))
                            content().frame(maxWidth: 448)
                        }
                    } else {
                        VStack(spacing: 24) {
                            illustration()
                            content()
                        }
                        .frame(maxWidth: 480)
                    }
                }
                .padding(20)
                .frame(maxWidth: .infinity, minHeight: proxy.size.height)
            }
        }
    }
}
