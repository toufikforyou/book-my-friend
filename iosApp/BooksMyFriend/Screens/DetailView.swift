import Shared
import SwiftUI

struct DetailView: View {
    @Environment(AppModel.self) private var model
    @Environment(\.openReader) private var openReader
    @Environment(\.dismiss) private var dismiss

    let book: Book

    var body: some View {
        let strings = model.strings
        let progress = model.read { $0.progress(bookId: book.id) }

        ScrollView {
            VStack(spacing: 0) {
                header(strings)
                VStack(alignment: .leading, spacing: 14) {
                    PillButton(
                        title: book.actionTitle(progress: progress, strings: strings),
                        trailing: book.isUnderway(progress: progress) ? strings.percent(progress: progress) : nil,
                        background: book.palette.baseColor,
                        foreground: .white
                    ) {
                        openReader(book)
                    }
                    .accessibilityIdentifier("read")
                    facts(strings)
                        .font(.label(16))
                        .foregroundStyle(Palette.mutedText)
                    Text(strings.aboutBook)
                        .font(.heading(24, relativeTo: .title2))
                        .accessibilityAddTraits(.isHeader)
                        .padding(.top, 6)
                    Text(book.summary)
                        .typeset(.label, 18, line: 26)
                }
                .foregroundStyle(Palette.text)
                .padding(Layout.margin)
                .frame(maxWidth: Layout.contentWidth, alignment: .leading)
            }
        }
        .ignoresSafeArea(edges: .top)
        .background(Palette.background)
        .toolbarVisibility(.hidden, for: .navigationBar, .tabBar)
    }

    private func facts(_ strings: Strings) -> some View {
        let category = strings.category(category: book.category)
        let length = [strings.sampleNote, strings.minutes(count: book.readingMinutes)].joined(separator: "  /  ")

        return ViewThatFits(in: .horizontal) {
            Text([category, length].joined(separator: "  /  "))
                .lineLimit(1)
            VStack(alignment: .leading, spacing: 0) {
                Text(category)
                Text(length)
            }
            .accessibilityElement(children: .combine)
        }
    }

    private func header(_ strings: Strings) -> some View {
        let isSaved = model.read { $0.isSaved(bookId: book.id) }
        let titleSize: CGFloat = book.title.count > 22 ? 40 : 54

        return VStack(alignment: .leading, spacing: 0) {
            HStack {
                IconButton(symbol: "chevron.left", label: strings.back) { dismiss() }
                    .accessibilityIdentifier("detail-back")
                Spacer()
                IconButton(
                    symbol: isSaved ? "bookmark.fill" : "bookmark",
                    label: isSaved ? strings.removeBook : strings.saveBook
                ) {
                    model.store.toggleSaved(bookId: book.id)
                }
                .sensoryFeedback(.selection, trigger: isSaved)
                .accessibilityIdentifier("save")
            }
            .padding(.horizontal, 12)
            .padding(.top, 60)
            VStack(alignment: .leading, spacing: 8) {
                Text(book.title)
                    .typeset(.heading, titleSize, line: titleSize, relativeTo: .largeTitle)
                    .fixedSize(horizontal: false, vertical: true)
                    .accessibilityAddTraits(.isHeader)
                Text(book.author).font(.label(18))
            }
            .padding(.horizontal, Layout.margin)
            ArtworkView(artwork: BookArt.shared.hero(book: book))
        }
        .frame(maxWidth: Layout.contentWidth)
        .frame(maxWidth: .infinity)
        .foregroundStyle(.white)
        .background(book.palette.baseColor)
        .clipShape(.rect(bottomLeadingRadius: 34, bottomTrailingRadius: 34))
    }
}
