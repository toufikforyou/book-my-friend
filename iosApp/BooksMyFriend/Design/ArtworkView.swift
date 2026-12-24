import Shared
import SwiftUI

struct ArtworkView: View {
    let artwork: Artwork

    var body: some View {
        Canvas { context, size in
            context.scaleBy(x: size.width / artwork.width, y: size.width / artwork.width)
            for shape in artwork.shapes {
                let shading = GraphicsContext.Shading.color(Color(rgb: shape.color))
                if shape.strokeWidth > 0 {
                    context.stroke(shape.path, with: shading, style: StrokeStyle(lineWidth: shape.strokeWidth, lineCap: .round))
                } else {
                    context.fill(shape.path, with: shading)
                }
            }
        }
        .aspectRatio(artwork.width / artwork.height, contentMode: .fit)
        .accessibilityHidden(true)
    }
}

private extension ArtShape {
    var path: Path {
        var path = Path()
        for step in steps {
            let point = CGPoint(x: step.x, y: step.y)
            switch step.kind {
            case .move: path.move(to: point)
            case .line: path.addLine(to: point)
            case .quad: path.addQuadCurve(to: point, control: CGPoint(x: step.controlX, y: step.controlY))
            default: path.closeSubpath()
            }
        }
        return path
    }
}
