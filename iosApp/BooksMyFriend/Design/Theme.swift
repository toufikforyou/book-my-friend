import Shared
import SwiftUI
import UIKit

extension Color {
    init(rgb: Int64) {
        self.init(uiColor: UIColor(rgb: rgb))
    }

    init(light: Int64, dark: Int64) {
        self.init(uiColor: UIColor { traits in
            UIColor(rgb: traits.userInterfaceStyle == .dark ? dark : light)
        })
    }
}

extension UIColor {
    convenience init(rgb: Int64) {
        self.init(
            red: CGFloat((rgb >> 16) & 0xFF) / 255,
            green: CGFloat((rgb >> 8) & 0xFF) / 255,
            blue: CGFloat(rgb & 0xFF) / 255,
            alpha: 1
        )
    }
}

enum Palette {
    static let primary = Color(light: 0x1F6F8F, dark: 0x8CCBE4)
    static let onPrimary = Color(light: 0xFFFFFF, dark: 0x0B2F3E)
    static let background = Color(light: 0xF3F5F7, dark: 0x0D1419)
    static let surface = Color(light: 0xFFFFFF, dark: 0x17212A)
    static let raised = Color(light: 0xE6EBEE, dark: 0x2B3843)
    static let text = Color(light: 0x15202B, dark: 0xE8EEF2)
    static let mutedText = Color(light: 0x55636F, dark: 0xA3B0BA)
}

extension BookPalette {
    var baseColor: Color { Color(rgb: base) }
    var accentColor: Color { Color(rgb: accent) }
    var deepColor: Color { Color(rgb: deep) }
    var highlightColor: Color { Color(light: base, dark: accent) }
}

extension Font {
    static func heading(_ size: CGFloat, relativeTo style: Font.TextStyle = .title) -> Font {
        .custom("AnekBangla-ExtraBold", size: size, relativeTo: style)
    }

    static func label(_ size: CGFloat, relativeTo style: Font.TextStyle = .body) -> Font {
        .custom("AnekBangla-Medium", size: size, relativeTo: style)
    }

    static func reading(_ size: CGFloat, book: Book) -> Font {
        .custom(book.readingFontName, size: size, relativeTo: .body)
    }
}

extension Book {
    var readingFontName: String {
        isBangla ? "NotoSerifBengali-Regular" : "Literata-Regular"
    }
}

enum Layout {
    static let margin: CGFloat = 24
    static let contentWidth: CGFloat = 600
}
