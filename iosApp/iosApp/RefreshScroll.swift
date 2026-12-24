import SwiftUI

struct RefreshScroll<Content: View>: View {
    @Environment(\.refresh) private var refresh
    @ViewBuilder let content: () -> Content

    var body: some View {
        if #available(iOS 16.0, *) {
            ScrollView(showsIndicators: false, content: content)
        } else if refresh != nil {
            // On iOS 15 only List supplies a native pull-to-refresh control.
            List {
                content().listRowInsets(EdgeInsets()).listRowSeparator(.hidden)
                    .listRowBackground(Palette.background)
            }
            .listStyle(.plain)
        } else {
            ScrollView(showsIndicators: false, content: content)
        }
    }
}
