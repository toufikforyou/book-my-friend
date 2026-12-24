import Shared
import SwiftUI

struct ExploreView: View {
    @Environment(AppModel.self) private var model
    @State private var query = ""
    @State private var category: Shared.Category?

    var body: some View {
        let strings = model.strings
        let results = Catalog.shared.search(query: query, category: category)

        ScrollView {
            VStack(alignment: .leading, spacing: 14) {
                Text(strings.navExplore)
                    .font(.heading(40, relativeTo: .largeTitle))
                    .foregroundStyle(Palette.text)
                    .accessibilityAddTraits(.isHeader)
                    .padding(.horizontal, Layout.margin)
                searchField(strings)
                    .padding(.horizontal, Layout.margin)
                categories(strings)
                if results.isEmpty {
                    VStack(alignment: .leading, spacing: 6) {
                        Text(strings.noResultsTitle)
                            .font(.heading(24, relativeTo: .title2))
                            .foregroundStyle(Palette.text)
                        Text(strings.noResultsBody)
                            .typeset(.label, 18, line: 26)
                            .foregroundStyle(Palette.mutedText)
                    }
                    .padding(.horizontal, Layout.margin)
                    .padding(.vertical, 32)
                }
                LazyVGrid(columns: [GridItem(.adaptive(minimum: 150), spacing: 14)], spacing: 14) {
                    ForEach(results) { book in
                        NavigationLink(value: book.id) {
                            BookCover(book: book)
                        }
                        .buttonStyle(.plain)
                        .accessibilityLabel(strings.coverLabel(title: book.title, author: book.author))
                    }
                }
                .padding(.horizontal, Layout.margin)
                .animation(.default, value: results.map(\.id))
            }
            .padding(.vertical, 18)
        }
        .scrollDismissesKeyboard(.immediately)
        .background(Palette.background)
    }

    private func searchField(_ strings: Strings) -> some View {
        HStack(spacing: 10) {
            Image(systemName: "magnifyingglass").foregroundStyle(Palette.mutedText)
            TextField("", text: $query, prompt: Text(strings.searchHint).foregroundStyle(Palette.mutedText))
                .accessibilityLabel(strings.searchHint)
                .font(.label(18))
                .submitLabel(.search)
                .autocorrectionDisabled()
                .accessibilityIdentifier("search")
            if !query.isEmpty {
                IconButton(symbol: "xmark", label: strings.clearSearch) { query = "" }
                    .padding(.trailing, -12)
            }
        }
        .foregroundStyle(Palette.text)
        .padding(.horizontal, 18)
        .frame(minHeight: 54)
        .background(Palette.surface, in: .capsule)
    }

    private func categories(_ strings: Strings) -> some View {
        ScrollView(.horizontal) {
            HStack(spacing: 8) {
                chip(strings.allCategories, value: nil)
                ForEach(Shared.Category.entries, id: \.self) { entry in
                    chip(strings.category(category: entry), value: entry)
                }
            }
            .padding(.horizontal, Layout.margin)
        }
        .scrollIndicators(.hidden)
    }

    private func chip(_ title: String, value: Shared.Category?) -> some View {
        let isSelected = category == value
        return Button { category = value } label: {
            Text(title)
                .font(.label(16))
                .foregroundStyle(isSelected ? Palette.onPrimary : Palette.text)
                .padding(.horizontal, 16)
                .frame(minHeight: 44)
                .background(isSelected ? Palette.primary : Palette.surface, in: .capsule)
        }
        .buttonStyle(.plain)
        .accessibilityAddTraits(isSelected ? .isSelected : [])
    }
}
