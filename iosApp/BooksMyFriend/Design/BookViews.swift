import Shared
import SwiftUI

struct BookCover: View {
    let book: Book

    var body: some View {
        Color.clear
            .aspectRatio(2.0 / 3.0, contentMode: .fit)
            .overlay {
                GeometryReader { proxy in
                    let width = proxy.size.width
                    let titleSize = width * (book.title.count > 22 ? 0.105 : 0.135)
                    ZStack(alignment: .topLeading) {
                        book.palette.baseColor
                        ArtworkView(artwork: BookArt.shared.cover(book: book))
                        Text(book.title)
                            .typeset(.heading, fixedSize: titleSize, line: titleSize * 1.1)
                            .foregroundStyle(.white)
                            .padding(.horizontal, width * 0.08)
                            .padding(.vertical, width * 0.09)
                    }
                }
            }
            .clipShape(.rect(cornerRadius: 10))
    }
}

struct SpineStack: View {
    let books: [Book]
    let strings: Strings
    var trailing: (Book) -> String? = { _ in nil }
    let onOpen: (Book) -> Void

    private static let insets: [(leading: CGFloat, trailing: CGFloat)] = [
        (14, 28), (0, 0), (10, 14), (22, 30), (4, 18), (16, 6), (8, 34),
    ]

    var body: some View {
        VStack(spacing: 3) {
            ForEach(Array(books.enumerated()), id: \.element.id) { index, book in
                let inset = Self.insets[index % Self.insets.count]
                Button { onOpen(book) } label: {
                    BookSpine(book: book, trailing: trailing(book))
                }
                .buttonStyle(.plain)
                .accessibilityLabel(strings.coverLabel(title: book.title, author: book.author))
                .accessibilityValue(trailing(book) ?? "")
                .padding(.leading, inset.leading)
                .padding(.trailing, inset.trailing)
            }
        }
    }
}

private struct BookSpine: View {
    let book: Book
    let trailing: String?

    var body: some View {
        HStack(spacing: 12) {
            Text(book.spineTitle)
                .font(.heading(20, relativeTo: .headline))
                .lineLimit(1)
                .padding(.vertical, 12)
                .padding(.leading, 19)
                .frame(maxWidth: .infinity, alignment: .leading)
            if let trailing {
                Text(trailing).font(.label(16))
            } else {
                Circle().fill(book.palette.accentColor).frame(width: 12, height: 12)
            }
        }
        .foregroundStyle(.white)
        .padding(.horizontal, 16)
        .frame(minHeight: 52)
        .background(alignment: .leading) {
            book.palette.accentColor.frame(width: 7).padding(.leading, 16)
        }
        .background(book.palette.baseColor)
        .clipShape(.rect(cornerRadius: 5))
        .contentShape(.rect)
    }
}
