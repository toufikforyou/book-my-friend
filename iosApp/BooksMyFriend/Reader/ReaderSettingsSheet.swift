import Shared
import SwiftUI

struct ReaderSettingsSheet: View {
    @Environment(AppModel.self) private var model

    var body: some View {
        let strings = model.strings
        let settings = model.state.settings

        VStack(alignment: .leading, spacing: 20) {
            StepperRow(
                title: strings.textSize,
                value: strings.number(value: settings.textSize),
                decreaseLabel: strings.smallerText,
                increaseLabel: strings.largerText,
                canDecrease: settings.textSize > Shared.Settings.companion.MIN_TEXT_SIZE,
                canIncrease: settings.textSize < Shared.Settings.companion.MAX_TEXT_SIZE,
                onDecrease: { model.change(textSize: settings.textSize - 1) },
                onIncrease: { model.change(textSize: settings.textSize + 1) }
            )
            Text(strings.pageColor)
                .font(.heading(17, relativeTo: .headline))
                .foregroundStyle(Palette.text)
            HStack(spacing: 10) {
                ForEach(ReaderTheme.entries, id: \.self) { theme in
                    themeButton(theme, isSelected: theme == settings.readerTheme)
                }
            }
        }
        .padding(Layout.margin)
        .frame(maxHeight: .infinity, alignment: .top)
        .background(Palette.surface.ignoresSafeArea())
        .presentationDetents([.height(250)])
        .presentationDragIndicator(.visible)
    }

    private func themeButton(_ theme: ReaderTheme, isSelected: Bool) -> some View {
        Button { model.change(readerTheme: theme) } label: {
            Text(model.strings.readerTheme(theme: theme))
                .font(.label(18))
                .foregroundStyle(Color(rgb: theme.text))
                .frame(maxWidth: .infinity, minHeight: 56)
                .background(Color(rgb: theme.background), in: .rect(cornerRadius: 16))
                .overlay {
                    RoundedRectangle(cornerRadius: 16)
                        .strokeBorder(isSelected ? Palette.primary : Palette.raised, lineWidth: isSelected ? 3 : 1)
                }
        }
        .buttonStyle(.plain)
        .accessibilityAddTraits(isSelected ? .isSelected : [])
    }
}
