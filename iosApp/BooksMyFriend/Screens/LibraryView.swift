import Shared
import SwiftUI

private enum Shelf: CaseIterable {
    case reading, saved, finished, highlights

    func title(_ strings: Strings) -> String {
        switch self {
        case .reading: strings.reading
        case .saved: strings.saved
        case .finished: strings.finished
        case .highlights: strings.highlights
        }
    }
}

struct LibraryView: View {
    @Environment(AppModel.self) private var model
    @Environment(\.openReader) private var openReader
    @State private var shelf = Shelf.reading
    @State private var path: Book?

    let onBrowse: () -> Void

    var body: some View {
        let strings = model.strings

        ScrollView {
            VStack(alignment: .leading, spacing: 16) {
                Text(strings.navLibrary)
                    .font(.heading(40, relativeTo: .largeTitle))
                    .foregroundStyle(Palette.text)
                    .accessibilityAddTraits(.isHeader)
                    .padding(.horizontal, Layout.margin)
                shelfTabs(strings)
                content(strings)
                    .padding(.horizontal, Layout.margin)
            }
            .padding(.vertical, 18)
            .frame(maxWidth: Layout.contentWidth, alignment: .leading)
            .frame(maxWidth: .infinity)
        }
        .background(Palette.background)
        .navigationDestination(item: $path) { DetailView(book: $0) }
    }

    private func shelfTabs(_ strings: Strings) -> some View {
        ScrollView(.horizontal) {
            HStack(spacing: 4) {
                ForEach(Shelf.allCases, id: \.self) { entry in
                    let isSelected = entry == shelf
                    Button { shelf = entry } label: {
                        Text(entry.title(strings))
                            .font(.heading(17, relativeTo: .headline))
                            .foregroundStyle(isSelected ? Palette.text : Palette.mutedText)
                            .padding(.vertical, 10)
                            .overlay(alignment: .bottom) {
                                Capsule().fill(isSelected ? Palette.primary : .clear).frame(height: 4)
                            }
                            .padding(.horizontal, 8)
                            .frame(minHeight: 48)
                            .contentShape(.rect)
                    }
                    .buttonStyle(.plain)
                    .accessibilityAddTraits(isSelected ? .isSelected : [])
                }
            }
            .padding(.horizontal, 16)
        }
        .scrollIndicators(.hidden)
    }

    @ViewBuilder
    private func content(_ strings: Strings) -> some View {
        switch shelf {
        case .reading:
            books(model.read { $0.readingBooks() }, empty: strings.emptyReading, strings: strings, trailing: { book in
                strings.percent(progress: model.store.progress(bookId: book.id))
            }, onOpen: { openReader($0) })
        case .saved:
            books(model.read { $0.savedBooks() }, empty: strings.emptySaved, strings: strings) { path = $0 }
        case .finished:
            books(model.read { $0.finishedBooks() }, empty: strings.emptyFinished, strings: strings) { path = $0 }
        case .highlights:
            highlights(strings)
        }
    }

    @ViewBuilder
    private func books(
        _ books: [Book],
        empty: String,
        strings: Strings,
        trailing: @escaping (Book) -> String? = { _ in nil },
        onOpen: @escaping (Book) -> Void
    ) -> some View {
        if books.isEmpty {
            EmptyMessage(text: empty, actionTitle: strings.browseBooks, action: onBrowse)
        } else {
            SpineStack(books: books, strings: strings, trailing: trailing, onOpen: onOpen)
        }
    }

    @ViewBuilder
    private func highlights(_ strings: Strings) -> some View {
        if model.state.highlights.isEmpty {
            EmptyMessage(text: strings.emptyHighlights, actionTitle: strings.browseBooks, action: onBrowse)
        } else {
            VStack(spacing: 12) {
                ForEach(model.state.highlights) { highlight in
                    if let book = Catalog.shared.find(id: highlight.bookId) {
                        HighlightRow(highlight: highlight, book: book, removeLabel: strings.remove) {
                            openReader(book)
                        } onRemove: {
                            model.store.removeHighlight(id: highlight.id)
                        }
                    }
                }
            }
        }
    }
}

private struct HighlightRow: View {
    let highlight: Highlight
    let book: Book
    let removeLabel: String
    let onOpen: () -> Void
    let onRemove: () -> Void

    var body: some View {
        HStack(alignment: .top, spacing: 0) {
            Button(action: onOpen) {
                VStack(alignment: .leading, spacing: 8) {
                    Text(highlight.quote)
                        .font(.reading(18, book: book))
                        .foregroundStyle(Palette.text)
                        .lineLimit(5)
                        .multilineTextAlignment(.leading)
                    Text(book.spineTitle)
                        .font(.label(14, relativeTo: .footnote))
                        .foregroundStyle(Palette.mutedText)
                }
                .padding(16)
                .padding(.leading, 8)
                .frame(maxWidth: .infinity, alignment: .leading)
                .contentShape(.rect)
            }
            .buttonStyle(.plain)
            IconButton(symbol: "xmark", label: removeLabel, action: onRemove)
                .foregroundStyle(Palette.mutedText)
        }
        .background(alignment: .leading) { book.palette.baseColor.frame(width: 8) }
        .background(Palette.surface)
        .clipShape(.rect(cornerRadius: 12))
    }
}
