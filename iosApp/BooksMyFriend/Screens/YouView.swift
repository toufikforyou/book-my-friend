import Shared
import SwiftUI

struct YouView: View {
    @Environment(AppModel.self) private var model
    @State private var confirmsClear = false

    var body: some View {
        let strings = model.strings
        let settings = model.state.settings

        ScrollView {
            VStack(alignment: .leading, spacing: 20) {
                Text(model.state.readerName.isEmpty ? strings.navYou : model.state.readerName)
                    .font(.heading(40, relativeTo: .largeTitle))
                    .accessibilityAddTraits(.isHeader)
                WeekCard()
                Text(strings.settings)
                    .font(.heading(24, relativeTo: .title2))
                    .accessibilityAddTraits(.isHeader)
                setting(strings.yourName) {
                    TextField(strings.yourName, text: nameBinding)
                        .font(.label(18))
                        .textContentType(.givenName)
                        .submitLabel(.done)
                        .padding(.horizontal, 18)
                        .frame(minHeight: 54)
                        .background(Palette.surface, in: .rect(cornerRadius: 16))
                }
                setting(strings.languageLabel) {
                    ChoiceRow(options: AppLanguage.entries, selected: settings.language) {
                        strings.languageName(language: $0)
                    } onSelect: {
                        model.change(language: $0)
                    }
                }
                setting(strings.appearance) {
                    ChoiceRow(options: ThemeMode.entries, selected: settings.themeMode) {
                        strings.themeMode(mode: $0)
                    } onSelect: {
                        model.change(themeMode: $0)
                    }
                }
                Button(strings.clearData, role: .destructive) { confirmsClear = true }
                    .font(.heading(17, relativeTo: .headline))
                    .frame(minHeight: 44)
                Text(strings.version(name: appVersion))
                    .font(.label(14, relativeTo: .footnote))
                    .foregroundStyle(Palette.mutedText)
            }
            .foregroundStyle(Palette.text)
            .padding(.horizontal, Layout.margin)
            .padding(.vertical, 18)
            .frame(maxWidth: Layout.contentWidth, alignment: .leading)
            .frame(maxWidth: .infinity)
        }
        .scrollDismissesKeyboard(.interactively)
        .background(Palette.background)
        .alert(strings.clearDataTitle, isPresented: $confirmsClear) {
            Button(strings.clearData, role: .destructive) { model.store.clearEverything() }
            Button(strings.cancel, role: .cancel) {}
        } message: {
            Text(strings.clearDataBody)
        }
    }

    private var nameBinding: Binding<String> {
        Binding {
            model.state.readerName
        } set: { name in
            if name != model.state.readerName {
                model.store.rename(name: String(name.prefix(30)))
            }
        }
    }

    private var appVersion: String {
        Bundle.main.object(forInfoDictionaryKey: "CFBundleShortVersionString") as? String ?? ""
    }

    private func setting<Content: View>(_ title: String, @ViewBuilder content: () -> Content) -> some View {
        VStack(alignment: .leading, spacing: 10) {
            Text(title).font(.heading(17, relativeTo: .headline))
            content()
        }
    }
}

private struct WeekCard: View {
    @Environment(AppModel.self) private var model

    private let goalStep: Int32 = 5
    private let chartHeight: CGFloat = 120

    var body: some View {
        let strings = model.strings
        let goal = model.state.settings.dailyGoalMinutes
        let week = model.read { $0.week() }

        VStack(alignment: .leading, spacing: 18) {
            HStack(alignment: .top, spacing: 16) {
                fact(strings.today, strings.minutes(count: model.read { $0.todayMinutes() }))
                fact(strings.streak, strings.days(count: model.read { $0.streak() }))
                fact(strings.finished, strings.number(value: Int32(model.read { $0.finishedBooks().count })))
            }
            chart(week, goal: goal, strings: strings)
            StepperRow(
                title: strings.dailyGoal,
                value: strings.minutes(count: goal),
                decreaseLabel: strings.shorterGoal,
                increaseLabel: strings.longerGoal,
                canDecrease: goal > Shared.Settings.companion.MIN_GOAL,
                canIncrease: goal < Shared.Settings.companion.MAX_GOAL,
                onDecrease: { model.change(dailyGoalMinutes: goal - goalStep) },
                onIncrease: { model.change(dailyGoalMinutes: goal + goalStep) }
            )
        }
        .padding(20)
        .background(Palette.surface, in: .rect(cornerRadius: 24))
    }

    private func fact(_ label: String, _ value: String) -> some View {
        VStack(alignment: .leading, spacing: 2) {
            Text(value).font(.heading(24, relativeTo: .title2))
            Text(label).font(.label(14, relativeTo: .footnote)).foregroundStyle(Palette.mutedText)
        }
        .frame(maxWidth: .infinity, alignment: .leading)
        .accessibilityElement(children: .combine)
    }

    private func chart(_ week: [DayMinutes], goal: Int32, strings: Strings) -> some View {
        let peak = max(goal, week.map(\.minutes).max() ?? 0)
        return HStack(alignment: .bottom, spacing: 8) {
            ForEach(Array(week.enumerated()), id: \.offset) { index, day in
                VStack(spacing: 6) {
                    RoundedRectangle(cornerRadius: 5)
                        .fill(day.minutes == 0 ? Palette.raised : Catalog.shared.books[index].palette.highlightColor)
                        .frame(height: max(4, chartHeight * CGFloat(day.minutes) / CGFloat(peak)))
                        .frame(height: chartHeight, alignment: .bottom)
                    Text(strings.weekday(index: day.weekday))
                        .font(.label(13, relativeTo: .caption))
                        .foregroundStyle(Palette.mutedText)
                        .lineLimit(1)
                        .minimumScaleFactor(0.7)
                }
                .frame(maxWidth: .infinity)
                .accessibilityElement()
                .accessibilityLabel(strings.weekday(index: day.weekday))
                .accessibilityValue(strings.minutes(count: day.minutes))
            }
        }
    }
}
