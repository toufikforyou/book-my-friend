import Shared
import SwiftUI

struct ReaderView: View {
    @Environment(AppModel.self) private var model
    @Environment(\.dismiss) private var dismiss
    @Environment(\.scenePhase) private var scenePhase
    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    @Environment(\.dynamicTypeSize) private var dynamicTypeSize

    let book: Book

    @State private var pages: [NSRange] = []
    @State private var currentPage: Int?
    @State private var offset = 0
    @State private var pageSize = CGSize.zero
    @State private var startedAt: Date?
    @State private var showsSettings = false
    @State private var tappedHighlight: Highlight?

    private var content: BookText { BookTextLoader.shared.load(book: book) }
    private var settings: Shared.Settings { model.state.settings }
    private var style: ReaderStyle { ReaderStyle(book: book, settings: settings) }
    private var background: Color { Color(rgb: settings.readerTheme.background) }

    private var progress: Double {
        guard let currentPage, !pages.isEmpty else { return model.store.progress(bookId: book.id) }
        return Double(currentPage) / Double(pages.count)
    }

    var body: some View {
        VStack(spacing: 0) {
            header
            GeometryReader { proxy in
                pager(width: proxy.size.width)
                    .onAppear { layout(in: proxy.size) }
                    .onChange(of: proxy.size) { _, size in layout(in: size) }
            }
            controls
        }
        .background(background.ignoresSafeArea())
        .statusBarHidden()
        .onAppear(perform: open)
        .onDisappear(perform: recordSession)
        .onChange(of: scenePhase) { _, phase in
            if phase == .active { startedAt = .now } else { recordSession() }
        }
        .onChange(of: style) { paginate() }
        .onChange(of: dynamicTypeSize) { paginate() }
        .onChange(of: currentPage) { _, page in savePlace(page) }
        .sheet(isPresented: $showsSettings) {
            ReaderSettingsSheet()
        }
        .confirmationDialog(
            model.strings.highlight,
            isPresented: Binding { tappedHighlight != nil } set: { if !$0 { tappedHighlight = nil } },
            presenting: tappedHighlight
        ) { highlight in
            Button(model.strings.remove, role: .destructive) {
                model.store.removeHighlight(id: highlight.id)
            }
        }
    }

    private var header: some View {
        let strings = model.strings
        let isSaved = model.read { $0.isSaved(bookId: book.id) }

        return VStack(alignment: .leading, spacing: 4) {
            HStack {
                IconButton(symbol: "chevron.left", label: strings.back) { dismiss() }
                    .accessibilityIdentifier("reader-back")
                Spacer()
                IconButton(
                    symbol: isSaved ? "bookmark.fill" : "bookmark",
                    label: isSaved ? strings.removeBook : strings.saveBook
                ) {
                    model.store.toggleSaved(bookId: book.id)
                }
            }
            .padding(.horizontal, 14)
            Text(content.chapterTitle)
                .typeset(.heading, 28, line: 31, relativeTo: .title)
                .lineLimit(3)
                .accessibilityAddTraits(.isHeader)
                .padding(.horizontal, 28)
                .padding(.bottom, 20)
        }
        .frame(maxWidth: .infinity, alignment: .leading)
        .foregroundStyle(.white)
        .background {
            UnevenRoundedRectangle(bottomLeadingRadius: 28, bottomTrailingRadius: 28)
                .fill(book.palette.baseColor)
                .ignoresSafeArea(edges: .top)
        }
    }

    private func pager(width: CGFloat) -> some View {
        ScrollView(.horizontal) {
            LazyHStack(spacing: 0) {
                ForEach(0..<max(pages.count, 1), id: \.self) { index in
                    page(index)
                        .frame(width: width)
                        .id(index)
                }
                if !pages.isEmpty {
                    endPage
                        .frame(width: width)
                        .id(pages.count)
                }
            }
            .scrollTargetLayout()
        }
        .scrollTargetBehavior(.paging)
        .scrollPosition(id: $currentPage)
        .scrollIndicators(.hidden)
        .accessibilityIdentifier("reader")
    }

    @ViewBuilder
    private func page(_ index: Int) -> some View {
        if pages.indices.contains(index) {
            let range = pages[index]
            PageTextView(
                text: style.attributed((content.body as NSString).substring(with: range)),
                pageOffset: range.location,
                highlights: model.read { $0.highlights(bookId: book.id) },
                isNight: settings.readerTheme == .night,
                size: pageSize,
                strings: model.strings,
                onTurn: turn,
                onHighlight: { range, quote, color in
                    model.store.addHighlight(
                        bookId: book.id,
                        start: Int32(range.location),
                        end: Int32(range.location + range.length),
                        quote: quote,
                        color: color
                    )
                },
                onTapHighlight: { tappedHighlight = $0 }
            )
            .frame(width: pageSize.width, height: pageSize.height, alignment: .topLeading)
            .frame(maxHeight: .infinity, alignment: .top)
            .padding(.top, 20)
        } else {
            Color.clear
        }
    }

    private var endPage: some View {
        VStack(alignment: .leading, spacing: 20) {
            Text(model.strings.endOfSample)
                .typeset(.heading, 28, line: 32, relativeTo: .title)
                .foregroundStyle(Color(rgb: settings.readerTheme.text))
            PillButton(
                title: model.strings.finishBook,
                background: book.palette.baseColor,
                foreground: .white
            ) {
                dismiss()
            }
            .accessibilityIdentifier("finish")
        }
        .padding(.horizontal, 28)
        .frame(maxWidth: Layout.contentWidth, maxHeight: .infinity)
    }

    private var controls: some View {
        HStack(spacing: 12) {
            IconButton(symbol: "textformat.size", label: model.strings.readingSettings) { showsSettings = true }
                .accessibilityIdentifier("reader-settings")
            ProgressLine(progress: progress, track: .white.opacity(0.25), fill: book.palette.accentColor)
            Text(model.strings.percent(progress: progress))
                .font(.heading(18, relativeTo: .headline))
                .monospacedDigit()
        }
        .foregroundStyle(.white)
        .padding(.leading, 10)
        .padding(.trailing, 24)
        .frame(maxWidth: Layout.contentWidth, minHeight: 58)
        .background(book.palette.deepColor, in: .capsule)
        .padding(.horizontal, 20)
        .padding(.vertical, 12)
    }

    private func open() {
        startedAt = .now
        let isFinished = model.store.progress(bookId: book.id) >= AppStore.companion.FINISHED
        offset = isFinished ? 0 : Int(model.store.offset(bookId: book.id))
    }

    private func layout(in size: CGSize) {
        let width = min(size.width - 56, 640)
        pageSize = CGSize(width: max(width, 0), height: max(size.height - 28, 0))
        paginate()
    }

    private func paginate() {
        guard pageSize.width > 1, pageSize.height > 1 else { return }
        let ranges = Paginator.paginate(style.attributed(content.body), size: pageSize)
        pages = ranges
        currentPage = Paginator.page(containing: offset, in: ranges)
    }

    private func savePlace(_ page: Int?) {
        guard let page, !pages.isEmpty else { return }
        offset = pages.indices.contains(page) ? pages[page].location : Int(content.body.utf16.count)
        model.store.savePosition(bookId: book.id, offset: Int32(offset), progress: progress)
    }

    private func turn(_ step: Int) {
        let target = min(max((currentPage ?? 0) + step, 0), pages.count)
        withAnimation(reduceMotion ? nil : .easeOut(duration: 0.25)) { currentPage = target }
    }

    private func recordSession() {
        guard let startedAt else { return }
        model.store.recordReading(seconds: Int32(Date.now.timeIntervalSince(startedAt)))
        self.startedAt = nil
    }
}
