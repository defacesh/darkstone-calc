# Darkstone Calc

A fast, safe and scientific calculator for Android, built with Kotlin, Jetpack
Compose and Material 3. All arithmetic runs on `BigDecimal`, and the expression
engine is hardened against malformed input, division by zero and overflow.

<p align="center">
  <img src="assets/logo.png" width="140" alt="Darkstone Calc icon" />
</p>

| | |
|---|---|
| Application ID | `com.darkstone.calculator` |
| Version | 1.0.0 (versionCode 1) |
| minSdk / targetSdk | 24 / 35 |
| Permissions | **None** (no network, storage, location or any other permission) |
| Privacy | No telemetry, no ads, no tracking SDKs - fully offline |
| License | Proprietary (Darkstone) |

## Features

**Safe expression engine**
- Four operations with operator precedence and parentheses
- Percent (`%`), sign toggle (`±`), powers (`^`, `x²`, `xʸ`)
- `BigDecimal` (DECIMAL128) precision: `0.1 + 0.2 = 0.3`
- Division-by-zero and overflow handling (e.g. `9^99999` is rejected safely)

**Live preview and input control**
- Instant result preview while typing
- Backspace (`⌫`) and clear (`AC`) with undo
- Copy / paste with feedback; tap the result or long-press to select
- Hardware keyboard support: digits, operators, `Enter` (=), `Backspace`, `Esc`, `Ctrl+C/V`
- Auto-scrolling single line for long expressions
- "Show full result" for numbers wider than the screen

**History**
- Last 50 calculations, persisted across restarts
- One tap to restore an expression or copy a result; delete single entries

**Scientific tools**
- `sin`, `cos`, `tan`, `√`, `ln`, `log`, `π`, `e`; DEG / RAD angle mode

**Tools**
- Percentage, VAT (net/VAT/gross), discount & tip, average
- Unit converter: length, area, volume, weight, temperature, speed, time, energy, data
- Unit price comparison, date / age difference with a custom calendar dialog
- Number base converter (binary, octal, decimal, hex), loan installments, rule of three

**Personalization**
- Themes: Aurora, OLED (pure black) and Dynamic color (Android 12+)
- Key shapes (round, soft, sharp) and layout density (compact, comfortable)
- Haptic feedback, default angle mode, scientific keypad on launch

## Screenshots

| Home | Scientific | History |
|---|---|---|
| ![Home](screenshots/01-home.png) | ![Scientific](screenshots/02-scientific.png) | ![History](screenshots/03-history.png) |

| Landscape | Settings | About |
|---|---|---|
| ![Landscape](screenshots/04-landscape.png) | ![Settings](screenshots/05-settings.png) | ![About](screenshots/06-about.png) |

| Tools | Converter | OLED |
|---|---|---|
| ![Tools](screenshots/07-tools.png) | ![Converter](screenshots/08-converter.png) | ![OLED](screenshots/09-oled.png) |

| OLED green accent | Calendar |
|---|---|
| ![OLED green](screenshots/10-oled-green.png) | ![Calendar](screenshots/11-calendar.png) |

Feature graphic: `store-assets/feature-graphic-1024x500.png`

## Build

Requirements: JDK 17 and the Android SDK (compileSdk 35).

```bash
# Debug APK
./gradlew assembleDebug
# -> app/build/outputs/apk/debug/app-debug.apk

# Unit tests
./gradlew testDebugUnitTest

# Signed release APK (keystore from environment variables)
KEYSTORE_FILE=keystore/release.jks \
KEYSTORE_PASSWORD=... KEY_ALIAS=... KEY_PASSWORD=... \
./gradlew assembleRelease
```

`local.properties` must contain your SDK path, e.g. `sdk.dir=/opt/android-sdk`.

## APK verification (SHA-256)

Every release ships a single signed APK together with `SHA256SUMS.txt`:

```bash
sha256sum -c SHA256SUMS.txt
# or
sha256sum app-release.apk
```

> The release APK built locally or in CI is signed with an ephemeral key.
> The version uploaded to the store must be signed with the permanent key.

## Project layout

```
app/src/main/java/com/darkstone/calculator/
  MainActivity.kt          Compose UI (Material 3, responsive layout)
  Theme.kt                 Color schemes, key styles, layout density
  CalculatorViewModel.kt   Input, live preview, history state
  ExpressionEngine.kt      BigDecimal-based safe expression evaluator
  ToolsScreen.kt / Tools.kt        10 calculation tools
  SettingsScreen.kt / AboutScreen.kt / CalendarDialog.kt
app/src/test/              Unit tests (engine, view model, tools, theme)
assets/                    App icon (logo.png)
screenshots/               Store screenshots (01-home.png, ...)
store-assets/              Feature graphic
.github/workflows/         CI: tests + signed APK + GitHub Release
darkstone-store-entry.json Darkstone App Store catalog entry
```

## Expression syntax

`+ - * / ^ % ( )`, decimal point, `π`, `e`, `sin()`, `cos()`, `tan()`, `√()`,
`ln()`, `log()`. The symbols `×`, `÷`, `−` are accepted too. Implicit
multiplication is supported: `2(3+4)`, `3π`. Scientific notation input
(`1E-7`) is valid. `%` is a postfix percent: `50%` = `0.5`.

## Documentation

- Turkish end-user guide (used by the Darkstone App Store): [README.tr.md](README.tr.md)
- Store catalog entry: [darkstone-store-entry.json](darkstone-store-entry.json)
