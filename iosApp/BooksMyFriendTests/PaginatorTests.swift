import Shared
import Testing
import UIKit
@testable import BooksMyFriend

@MainActor
struct PaginatorTests {
    private let size = CGSize(width: 320, height: 480)

    @Test(arguments: Catalog.shared.books.map(\.id))
    func pagesCoverTheWholeText(id: String) throws {
        let book = try #require(Catalog.shared.find(id: id))
        let body = BookTextLoader.shared.load(book: book).body
        let settings = AppModel(defaults: try #require(UserDefaults(suiteName: "tests"))).state.settings
        let pages = Paginator.paginate(ReaderStyle(book: book, settings: settings).attributed(body), size: size)

        #expect(pages.first?.location == 0)
        #expect(pages.map(\.length).reduce(0, +) == body.utf16.count)
        for (current, next) in zip(pages, pages.dropFirst()) {
            #expect(current.location + current.length == next.location)
        }
    }

    @Test
    func findsPageForOffset() {
        let pages = [NSRange(location: 0, length: 10), NSRange(location: 10, length: 10)]
        #expect(Paginator.page(containing: 0, in: pages) == 0)
        #expect(Paginator.page(containing: 9, in: pages) == 0)
        #expect(Paginator.page(containing: 10, in: pages) == 1)
        #expect(Paginator.page(containing: 99, in: pages) == 1)
    }

    @Test(arguments: ["AnekBangla-ExtraBold", "AnekBangla-Medium", "Literata-Regular", "NotoSerifBengali-Regular"])
    func bundlesFont(name: String) {
        #expect(UIFont(name: name, size: 12) != nil)
    }
}
