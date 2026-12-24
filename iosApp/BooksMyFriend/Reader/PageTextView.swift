import Shared
import SwiftUI
import UIKit

struct PageTextView: UIViewRepresentable {
    let text: NSAttributedString
    let pageOffset: Int
    let highlights: [Highlight]
    let isNight: Bool
    let size: CGSize
    let strings: Strings
    let onTurn: (Int) -> Void
    let onHighlight: (NSRange, String, HighlightColor) -> Void
    let onTapHighlight: (Highlight) -> Void

    func makeUIView(context: Context) -> UITextView {
        let view = UITextView(usingTextLayoutManager: false)
        view.isEditable = false
        view.isScrollEnabled = false
        view.backgroundColor = .clear
        view.textContainerInset = .zero
        view.textContainer.lineFragmentPadding = 0
        view.delegate = context.coordinator

        let tap = UITapGestureRecognizer(target: context.coordinator, action: #selector(Coordinator.handleTap(_:)))
        tap.cancelsTouchesInView = false
        tap.delegate = context.coordinator
        view.addGestureRecognizer(tap)
        return view
    }

    func updateUIView(_ view: UITextView, context: Context) {
        context.coordinator.parent = self
        view.frame.size = size
        view.textContainer.size = size
        let content = decoratedText
        if !view.attributedText.isEqual(to: content) {
            view.attributedText = content
        }
    }

    func sizeThatFits(_ proposal: ProposedViewSize, uiView: UITextView, context: Context) -> CGSize? {
        size
    }

    func makeCoordinator() -> Coordinator {
        Coordinator(parent: self)
    }

    private var decoratedText: NSAttributedString {
        let content = NSMutableAttributedString(attributedString: text)
        let page = NSRange(location: pageOffset, length: text.length)
        for highlight in highlights {
            let overlap = NSIntersectionRange(page, highlight.range)
            guard overlap.length > 0 else { continue }
            content.addAttribute(
                .backgroundColor,
                value: UIColor(rgb: isNight ? highlight.color.dark : highlight.color.light),
                range: NSRange(location: overlap.location - pageOffset, length: overlap.length)
            )
        }
        return content
    }

    final class Coordinator: NSObject, UITextViewDelegate, UIGestureRecognizerDelegate {
        var parent: PageTextView

        init(parent: PageTextView) {
            self.parent = parent
        }

        func gestureRecognizer(
            _ recognizer: UIGestureRecognizer,
            shouldRecognizeSimultaneouslyWith other: UIGestureRecognizer
        ) -> Bool {
            true
        }

        func gestureRecognizer(
            _ recognizer: UIGestureRecognizer,
            shouldRequireFailureOf other: UIGestureRecognizer
        ) -> Bool {
            other is UILongPressGestureRecognizer
        }

        @objc func handleTap(_ recognizer: UITapGestureRecognizer) {
            guard let view = recognizer.view as? UITextView else { return }
            if view.selectedRange.length > 0 {
                view.selectedTextRange = nil
                return
            }
            let point = recognizer.location(in: view)
            if let highlight = highlight(at: point, in: view) {
                parent.onTapHighlight(highlight)
            } else {
                parent.onTurn(point.x < view.bounds.width * 0.3 ? -1 : 1)
            }
        }

        private func highlight(at point: CGPoint, in view: UITextView) -> Highlight? {
            guard let position = view.closestPosition(to: point) else { return nil }
            let offset = view.offset(from: view.beginningOfDocument, to: position) + parent.pageOffset
            return parent.highlights.first { NSLocationInRange(offset, $0.range) }
        }

        func textView(
            _ textView: UITextView,
            editMenuForTextIn range: NSRange,
            suggestedActions: [UIMenuElement]
        ) -> UIMenu? {
            guard range.length > 0 else { return nil }
            let quote = (textView.text as NSString).substring(with: range)
            let bookRange = NSRange(location: range.location + parent.pageOffset, length: range.length)
            let colors = HighlightColor.entries.map { color in
                UIAction(
                    title: parent.strings.highlightColor(color: color),
                    image: UIImage(systemName: "circle.fill")?
                        .withTintColor(UIColor(rgb: color.light), renderingMode: .alwaysOriginal)
                ) { [weak self] _ in
                    self?.parent.onHighlight(bookRange, quote, color)
                    textView.selectedTextRange = nil
                }
            }
            let menu = UIMenu(
                title: parent.strings.highlight,
                image: UIImage(systemName: "highlighter"),
                children: colors
            )
            return UIMenu(children: [menu] + suggestedActions)
        }
    }
}

private extension Highlight {
    var range: NSRange {
        NSRange(location: Int(start), length: Int(end - start))
    }
}
