import Shared
import SwiftUI
import UIKit

struct ReaderStyle: Equatable {
    let fontName: String
    let fontSize: CGFloat
    let isBangla: Bool
    let theme: ReaderTheme

    init(book: Book, settings: Shared.Settings) {
        fontName = book.readingFontName
        fontSize = UIFontMetrics(forTextStyle: .body).scaledValue(for: CGFloat(settings.textSize))
        isBangla = book.isBangla
        theme = settings.readerTheme
    }

    func attributed(_ text: String) -> NSAttributedString {
        let paragraph = NSMutableParagraphStyle()
        paragraph.lineSpacing = fontSize * (isBangla ? 0.4 : 0.28)
        paragraph.paragraphSpacing = fontSize * 0.75
        return NSAttributedString(string: text, attributes: [
            .font: UIFont(name: fontName, size: fontSize) ?? .systemFont(ofSize: fontSize),
            .foregroundColor: UIColor(rgb: theme.text),
            .paragraphStyle: paragraph,
        ])
    }
}
