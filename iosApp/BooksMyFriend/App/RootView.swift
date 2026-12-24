import Shared
import SwiftUI

enum AppTab: Hashable {
    case home, explore, library, you
}

struct RootView: View {
    @Environment(AppModel.self) private var model
    @State private var tab = AppTab.home
    @State private var readingBook: Book?

    var body: some View {
        Group {
            if model.state.onboarded {
                tabs
            } else {
                WelcomeView()
            }
        }
        .preferredColorScheme(model.state.settings.themeMode.colorScheme)
        .animation(.default, value: model.state.onboarded)
    }

    private var tabs: some View {
        let strings = model.strings
        return TabView(selection: $tab) {
            Tab(strings.navHome, systemImage: "house.fill", value: AppTab.home) {
                stack { HomeView() }
            }
            Tab(strings.navExplore, systemImage: "magnifyingglass", value: AppTab.explore) {
                stack { ExploreView() }
            }
            Tab(strings.navLibrary, systemImage: "books.vertical.fill", value: AppTab.library) {
                stack { LibraryView { tab = .explore } }
            }
            Tab(strings.navYou, systemImage: "person.fill", value: AppTab.you) {
                stack { YouView() }
            }
        }
        .tint(Palette.primary)
        .environment(\.openReader, OpenReaderAction { readingBook = $0 })
        .fullScreenCover(item: $readingBook) { book in
            ReaderView(book: book)
        }
    }

    private func stack<Content: View>(@ViewBuilder content: () -> Content) -> some View {
        NavigationStack {
            content()
                .legibleTabBar()
                .toolbarVisibility(.hidden, for: .navigationBar)
                .navigationDestination(for: String.self) { id in
                    if let book = Catalog.shared.find(id: id) {
                        DetailView(book: book)
                    }
                }
        }
    }
}

struct OpenReaderAction {
    let open: (Book) -> Void

    func callAsFunction(_ book: Book) {
        open(book)
    }
}

extension EnvironmentValues {
    @Entry var openReader = OpenReaderAction { _ in }
}

private extension View {
    @ViewBuilder
    func legibleTabBar() -> some View {
        if #available(iOS 26, *) {
            scrollEdgeEffectStyle(.hard, for: .bottom)
        } else {
            self
        }
    }
}

private extension ThemeMode {
    var colorScheme: ColorScheme? {
        switch self {
        case .light: .light
        case .dark: .dark
        default: nil
        }
    }
}
