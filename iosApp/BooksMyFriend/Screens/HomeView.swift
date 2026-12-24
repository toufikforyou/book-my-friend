import Shared
import SwiftUI

struct HomeView: View {
    @Environment(AppModel.self) private var model
    @State private var path: Book?

    var body: some View {
        let strings = model.strings
        let hero = model.read { $0.heroBook() }

        ScrollView {
            VStack(spacing: 0) {
                HeroView(book: hero) { path = hero }
                VStack(alignment: .leading, spacing: 12) {
                    Text(strings.yourShelf)
                        .font(.heading(24, relativeTo: .title2))
                        .foregroundStyle(Palette.text)
                        .accessibilityAddTraits(.isHeader)
                    SpineStack(books: model.read { $0.shelfBooks() }, strings: strings) { path = $0 }
                }
                .padding(.horizontal, Layout.margin)
                .padding(.vertical, 22)
                .frame(maxWidth: Layout.contentWidth)
            }
        }
        .ignoresSafeArea(edges: .top)
        .background(Palette.background)
        .navigationDestination(item: $path) { DetailView(book: $0) }
        .accessibilityIdentifier("home")
    }
}

private struct HeroView: View {
    @Environment(AppModel.self) private var model
    @Environment(\.openReader) private var openReader

    let book: Book
    let onOpen: () -> Void

    var body: some View {
        let strings = model.strings
        let progress = model.read { $0.progress(bookId: book.id) }

        VStack(spacing: 0) {
            Button(action: onOpen) {
                VStack(alignment: .leading, spacing: 8) {
                    Text(strings.greeting(part: model.store.dayPart(), name: model.state.readerName))
                        .font(.label(16))
                    Text(book.spineTitle)
                        .font(.heading(54, relativeTo: .largeTitle))
                        .lineSpacing(-8)
                        .multilineTextAlignment(.leading)
                        .fixedSize(horizontal: false, vertical: true)
                    Text(book.author)
                        .font(.label(18))
                }
                .frame(maxWidth: .infinity, alignment: .leading)
                .padding(.horizontal, Layout.margin)
                .padding(.top, 72)
                .contentShape(.rect)
            }
            .buttonStyle(.plain)
            .accessibilityHint(strings.aboutBook)

            ArtworkView(artwork: BookArt.shared.hero(book: book))
                .overlay(alignment: .bottom) {
                    PillButton(
                        title: book.actionTitle(progress: progress, strings: strings),
                        trailing: book.isUnderway(progress: progress)
                            ? strings.percent(progress: progress)
                            : strings.minutes(count: book.readingMinutes),
                        background: .white,
                        foreground: book.palette.deepColor
                    ) {
                        openReader(book)
                    }
                    .padding(.horizontal, Layout.margin)
                    .padding(.bottom, 22)
                    .accessibilityIdentifier("hero-read")
                }
        }
        .frame(maxWidth: Layout.contentWidth)
        .frame(maxWidth: .infinity)
        .foregroundStyle(.white)
        .background(book.palette.baseColor)
        .clipShape(.rect(bottomLeadingRadius: 34, bottomTrailingRadius: 34))
    }
}

extension Book {
    func isUnderway(progress: Double) -> Bool {
        progress > 0 && progress < AppStore.companion.FINISHED
    }

    func actionTitle(progress: Double, strings: Strings) -> String {
        if progress >= AppStore.companion.FINISHED { return strings.readAgain }
        return progress > 0 ? strings.keepReading : strings.startReading
    }
}
