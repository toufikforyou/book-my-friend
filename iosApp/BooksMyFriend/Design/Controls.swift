import SwiftUI

struct PillButton: View {
    let title: String
    var trailing: String?
    var background: Color = Palette.primary
    var foreground: Color = Palette.onPrimary
    let action: () -> Void

    var body: some View {
        Button(action: action) {
            HStack {
                Text(title)
                if let trailing {
                    Spacer()
                    Text(trailing)
                }
            }
            .font(.heading(19, relativeTo: .headline))
            .foregroundStyle(foreground)
            .padding(.horizontal, 24)
            .padding(.vertical, 14)
            .frame(maxWidth: .infinity, minHeight: 58)
            .background(background, in: .capsule)
            .contentShape(.capsule)
        }
        .buttonStyle(.plain)
    }
}

struct ProgressLine: View {
    let progress: Double
    let track: Color
    let fill: Color

    var body: some View {
        GeometryReader { proxy in
            Capsule().fill(track)
            Capsule().fill(fill).frame(width: proxy.size.width * min(max(progress, 0), 1))
        }
        .frame(height: 5)
        .accessibilityHidden(true)
    }
}

struct IconButton: View {
    let symbol: String
    let label: String
    let action: () -> Void

    var body: some View {
        Button(action: action) {
            Image(systemName: symbol)
                .font(.system(size: 20, weight: .bold))
                .frame(width: 48, height: 48)
                .contentShape(.rect)
        }
        .buttonStyle(.plain)
        .accessibilityLabel(label)
    }
}

struct ChoiceRow<Option: Hashable>: View {
    let options: [Option]
    let selected: Option
    let label: (Option) -> String
    let onSelect: (Option) -> Void

    var body: some View {
        HStack(spacing: 4) {
            ForEach(options, id: \.self) { option in
                let isSelected = option == selected
                Button { onSelect(option) } label: {
                    Text(label(option))
                        .font(.label(16))
                        .foregroundStyle(isSelected ? Palette.onPrimary : Palette.text)
                        .frame(maxWidth: .infinity, minHeight: 48)
                        .background(isSelected ? Palette.primary : .clear, in: .rect(cornerRadius: 12))
                        .contentShape(.rect)
                }
                .buttonStyle(.plain)
                .accessibilityAddTraits(isSelected ? .isSelected : [])
            }
        }
        .padding(4)
        .background(Palette.raised, in: .rect(cornerRadius: 16))
    }
}

struct StepperRow: View {
    let title: String
    let value: String
    let decreaseLabel: String
    let increaseLabel: String
    let canDecrease: Bool
    let canIncrease: Bool
    let onDecrease: () -> Void
    let onIncrease: () -> Void

    var body: some View {
        HStack(spacing: 8) {
            Text(title)
                .font(.heading(17, relativeTo: .headline))
                .frame(maxWidth: .infinity, alignment: .leading)
            stepButton("minus", label: decreaseLabel, enabled: canDecrease, action: onDecrease)
            Text(value)
                .font(.heading(17, relativeTo: .headline))
                .frame(minWidth: 64)
            stepButton("plus", label: increaseLabel, enabled: canIncrease, action: onIncrease)
        }
        .foregroundStyle(Palette.text)
    }

    private func stepButton(_ symbol: String, label: String, enabled: Bool, action: @escaping () -> Void) -> some View {
        Button(action: action) {
            Image(systemName: symbol)
                .font(.system(size: 16, weight: .bold))
                .frame(width: 44, height: 44)
                .background(Palette.raised, in: .circle)
                .contentShape(.circle)
        }
        .buttonStyle(.plain)
        .disabled(!enabled)
        .opacity(enabled ? 1 : 0.4)
        .accessibilityLabel(label)
    }
}

struct EmptyMessage: View {
    let text: String
    let actionTitle: String
    let action: () -> Void

    var body: some View {
        VStack(alignment: .leading, spacing: 20) {
            Text(text)
                .typeset(.label, 18, line: 26)
                .foregroundStyle(Palette.mutedText)
            PillButton(title: actionTitle, action: action)
        }
        .padding(.vertical, 32)
    }
}
