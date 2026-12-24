# Books My Friend

A calm reading app for Android and iPhone. Every book brings its own colour to the screen, and the page itself stays quiet.

## What it does

- Eight real public-domain books and samples, in English and Bangla, all readable offline
- Your place, saved books, highlights, daily goal and reading streak stay on your phone
- Adjustable text size and paper, sepia or night pages
- English and Bangla interface, light and dark mode
- No account, no ads, no tracking

## Screens

Android

![Android: welcome, home, explore, book detail, reader and library](docs/screenshots/android.png)

iPhone

![iPhone: welcome, home, explore, book detail, reader and library](docs/screenshots/iphone.png)

Dark mode and Bangla, on Android and iPhone

![Home and reader in dark mode, and home in Bangla, on Android and iPhone](docs/screenshots/dark.png)

## How it is built

| Folder | What it holds |
| --- | --- |
| `shared` | Kotlin Multiplatform core: catalogue, book texts, artwork, strings, reading state |
| `androidApp` | Android screens in Jetpack Compose |
| `iosApp` | iPhone and iPad screens in SwiftUI |

## Run it

You need JDK 17 or newer, and Xcode for the iPhone app.

```bash
./gradlew :androidApp:installDebug
./gradlew :shared:jvmTest
open iosApp/BooksMyFriend.xcodeproj
```

## Release it

Raise `bmf.version` and `bmf.build` in `gradle.properties` and merge to `main`. When CI passes, GitHub publishes one release with the Android and iPhone files.

Android releases need the repository secrets `KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS` and `KEY_PASSWORD`. The iPhone build is unsigned.

## History

This repository joins three earlier projects with their full histories: the Kotlin Android app, the SwiftUI iPhone app and the first Java Android app.

## Contributing

See [the contributing guide](docs/contributing.md) and the [code of conduct](docs/CODE_OF_CONDUCT.md).

## License

MIT, see [LICENSE](LICENSE). Fonts are under the SIL Open Font License, see [licenses](licenses).
