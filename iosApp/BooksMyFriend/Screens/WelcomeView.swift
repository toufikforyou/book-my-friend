import Shared
import SwiftUI

struct WelcomeView: View {
    @Environment(AppModel.self) private var model
    @State private var name = ""

    private let book = Catalog.shared.find(id: "treasure_island") ?? Catalog.shared.books[0]

    var body: some View {
        let strings = model.strings
        let other: AppLanguage = model.state.settings.language == .english ? .bangla : .english

        ScrollView {
            VStack(alignment: .leading, spacing: 0) {
                VStack(alignment: .leading, spacing: 0) {
                    HStack {
                        Spacer()
                        Button(strings.languageName(language: other)) {
                            model.change(language: other)
                        }
                        .font(.heading(18, relativeTo: .headline))
                        .frame(minHeight: 48)
                    }
                    Text(strings.welcomeTitle)
                        .typeset(.heading, 52, line: 50, relativeTo: .largeTitle)
                        .fixedSize(horizontal: false, vertical: true)
                }
                .padding(.horizontal, Layout.margin)
                .frame(maxWidth: Layout.contentWidth)
                ArtworkView(artwork: BookArt.shared.hero(book: book))
                    .frame(maxWidth: Layout.contentWidth)
                    .padding(.bottom, -1)
            }
            .frame(maxWidth: .infinity)
            .background { book.palette.baseColor.padding(.top, -1000) }

            VStack(alignment: .leading, spacing: 16) {
                Text(strings.welcomeBody)
                    .typeset(.label, 18, line: 26)
                    .fixedSize(horizontal: false, vertical: true)
                TextField("", text: $name, prompt: Text(strings.yourName).foregroundStyle(.white.opacity(0.75)))
                    .font(.label(18))
                    .textContentType(.givenName)
                    .submitLabel(.done)
                    .onSubmit(finish)
                    .padding(.horizontal, 18)
                    .frame(minHeight: 56)
                    .overlay { RoundedRectangle(cornerRadius: 16).stroke(.white.opacity(0.6), lineWidth: 1.5) }
                    .accessibilityLabel(strings.yourName)
                    .accessibilityIdentifier("name")
                PillButton(
                    title: name.trimmingCharacters(in: .whitespaces).isEmpty ? strings.skipForNow : strings.startReading,
                    background: .white,
                    foreground: book.palette.deepColor,
                    action: finish
                )
                .accessibilityIdentifier("start")
                Text(strings.privacyNote)
                    .font(.label(14, relativeTo: .footnote))
                    .opacity(0.85)
            }
            .padding(Layout.margin)
            .frame(maxWidth: Layout.contentWidth)
        }
        .foregroundStyle(.white)
        .scrollDismissesKeyboard(.interactively)
        .scrollBounceBehavior(.basedOnSize)
        .background(book.palette.deepColor)
    }

    private func finish() {
        model.store.completeOnboarding(name: name)
    }
}
