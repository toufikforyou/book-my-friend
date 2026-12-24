import Foundation
import Observation
import Shared

@Observable
@MainActor
final class AppModel {
    let store: AppStore
    private(set) var state: Shared.AppState

    init(defaults: UserDefaults = .standard) {
        if ProcessInfo.processInfo.arguments.contains("-resetState") {
            defaults.removeObject(forKey: "bmf.state")
        }
        store = AppStore(storage: UserDefaultsStore(defaults: defaults), clock: SystemClock())
        state = store.state
        store.observe { [weak self] newState in
            self?.state = newState
        }
    }

    var strings: Strings {
        Strings.companion.of(language: state.settings.language)
    }

    func read<Value>(_ query: (AppStore) -> Value) -> Value {
        _ = state
        return query(store)
    }

    func change(
        language: AppLanguage? = nil,
        themeMode: ThemeMode? = nil,
        readerTheme: ReaderTheme? = nil,
        textSize: Int32? = nil,
        dailyGoalMinutes: Int32? = nil
    ) {
        let current = state.settings
        store.updateSettings(
            settings: current.doCopy(
                language: language ?? current.language,
                themeMode: themeMode ?? current.themeMode,
                readerTheme: readerTheme ?? current.readerTheme,
                textSize: textSize ?? current.textSize,
                dailyGoalMinutes: dailyGoalMinutes ?? current.dailyGoalMinutes
            )
        )
    }
}

extension Book: @retroactive Identifiable {}
extension Highlight: @retroactive Identifiable {}
