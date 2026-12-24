import CoreText
import Foundation

enum Paginator {
    static func paginate(_ text: NSAttributedString, size: CGSize) -> [NSRange] {
        guard text.length > 0, size.width > 1, size.height > 1 else { return [] }

        let framesetter = CTFramesetterCreateWithAttributedString(text)
        let path = CGPath(rect: CGRect(origin: .zero, size: size), transform: nil)
        var ranges: [NSRange] = []
        var location = 0

        while location < text.length {
            let frame = CTFramesetterCreateFrame(framesetter, CFRange(location: location, length: 0), path, nil)
            let visible = CTFrameGetVisibleStringRange(frame)
            guard visible.length > 0 else { break }
            ranges.append(NSRange(location: location, length: visible.length))
            location += visible.length
        }

        if location < text.length {
            ranges.append(NSRange(location: location, length: text.length - location))
        }
        return ranges
    }

    static func page(containing offset: Int, in ranges: [NSRange]) -> Int {
        ranges.lastIndex { $0.location <= offset } ?? 0
    }
}
