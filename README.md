# Gold & FX Tracker

Android app (Kotlin + Jetpack Compose) for tracking gold and currency exchange rates, with cross-currency conversion, price-history charts, and background price alerts.

## Features

- Live gold price (per ounce and per gram in 24K / 21K / 18K)
- Flexible base currency and tracked list (SEK, SYP, EUR, USD, plus any ISO currency code supported by the API)
- Interactive any-to-any currency converter with one-tap swap (e.g. USD ↔ SEK, EUR ↔ SYP, EUR ↔ SEK)
- Interactive charts for gold and any currency pair across `7D`, `1M`, `3M`, `6M`, and `1Y`, shareable as PNG
- Alerts for gold or any currency pair: drops below, rises above, or changes by a given percent, delivered as Android notifications from a background job
- Languages: Arabic (RTL), English, Swedish
- Light / dark / system theme

## Data sources (free, no API key)

- [fawazahmed0/currency-api](https://github.com/fawazahmed0/exchange-api) (with Cloudflare Pages mirror) and open.er-api.com for exchange rates and history
- gold-api.com for the spot gold price (falls back to the XAU rate from the currency API)

## Build

Requires JDK 17+ and the Android SDK (API 35).

```
./gradlew testDebugUnitTest lintDebug assembleDebug assembleRelease
```

The APKs are written to `app/build/outputs/apk/debug/app-debug.apk` and `app/build/outputs/apk/release/app-release.apk`.

## CI/CD & Release Signing

- `Android CI` runs unit tests, lint, and APK builds on every push and pull request to `main`. On pushes to `main`, it also builds a signed release APK when signing secrets are configured.
- `Release` builds signed `APK` and `AAB` artifacts on `v*` tags (or manually via workflow dispatch) and publishes them to GitHub Releases.
- Signing reads `KEYSTORE_FILE`, `KEY_STORE_PASSWORD`, `KEY_ALIAS`, and `KEY_PASSWORD` from the environment (populated in GitHub Actions from the `SIGNING_KEY`, `KEY_STORE_PASSWORD`, `KEY_ALIAS`, and `KEY_PASSWORD` repository secrets).
