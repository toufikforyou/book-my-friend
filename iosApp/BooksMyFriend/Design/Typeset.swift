import SwiftUI
import UIKit

enum Typeface: String {
    case heading = "AnekBangla-ExtraBold"
    case label = "AnekBangla-Medium"
}

extension View {
    func typeset(
        _ typeface: Typeface,
        _ size: CGFloat,
        line: CGFloat,
        relativeTo style: Font.TextStyle = .body
    ) -> some View {
        modifier(ScaledTypeset(typeface: typeface, size: size, line: line, relativeTo: style))
    }

    func typeset(_ typeface: Typeface, fixedSize size: CGFloat, line: CGFloat) -> some View {
        modifier(FixedTypeset(typeface: typeface, size: size, line: line))
    }
}

private struct ScaledTypeset: ViewModifier {
    let typeface: Typeface
    let lineRatio: CGFloat
    @ScaledMetric var size: CGFloat

    init(typeface: Typeface, size: CGFloat, line: CGFloat, relativeTo style: Font.TextStyle) {
        self.typeface = typeface
        lineRatio = line / size
        _size = ScaledMetric(wrappedValue: size, relativeTo: style)
    }

    func body(content: Content) -> some View {
        content.modifier(FixedTypeset(typeface: typeface, size: size, line: size * lineRatio))
    }
}

private struct FixedTypeset: ViewModifier {
    let typeface: Typeface
    let size: CGFloat
    let line: CGFloat

    func body(content: Content) -> some View {
        let natural = naturalLine
        LineHeightLayout(natural: natural, line: line) {
            content
                .font(.custom(typeface.rawValue, fixedSize: size))
                .textRenderer(LineHeightRenderer(shift: line - natural))
        }
    }

    private var naturalLine: CGFloat {
        UIFont(name: typeface.rawValue, size: size)?.lineHeight ?? line
    }
}

private struct LineHeightLayout: SwiftUI.Layout {
    let natural: CGFloat
    let line: CGFloat

    func sizeThatFits(proposal: ProposedViewSize, subviews: Subviews, cache: inout ()) -> CGSize {
        guard let text = subviews.first else { return .zero }
        let size = text.sizeThatFits(ProposedViewSize(width: proposal.width, height: nil))
        let lines = max((size.height / natural).rounded(), 1)
        return CGSize(width: size.width, height: lines * line)
    }

    func placeSubviews(in bounds: CGRect, proposal: ProposedViewSize, subviews: Subviews, cache: inout ()) {
        guard let text = subviews.first else { return }
        let width = proposal.width ?? bounds.width
        let size = text.sizeThatFits(ProposedViewSize(width: width, height: nil))
        text.place(
            at: CGPoint(x: bounds.minX, y: bounds.minY + (line - natural) / 2),
            proposal: ProposedViewSize(width: width, height: size.height)
        )
    }
}

private struct LineHeightRenderer: TextRenderer {
    let shift: CGFloat

    func draw(layout: Text.Layout, in context: inout GraphicsContext) {
        for (index, textLine) in layout.enumerated() {
            var lineContext = context
            lineContext.translateBy(x: 0, y: shift * CGFloat(index))
            lineContext.draw(textLine)
        }
    }
}
