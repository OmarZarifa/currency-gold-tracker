# Gold & FX Tracker

Android app (Kotlin + Jetpack Compose) for tracking gold and currency exchange rates, with price-history charts and background price alerts.

## Features

- Live gold price (per ounce and per gram in 24K / 21K / 18K)
- USD exchange rates for SEK, SYP, EUR and any other currency you add (any ISO code supported by the API)
- Quick USD converter
- 7 / 14 / 30 day interactive charts, shareable as PNG
- Alerts: price drops below, rises above, or changes by a given percent, delivered as Android notifications from a background job
- Languages: Arabic (RTL), English, Swedish
- Light / dark / system theme

## Data sources (free, no API key)

- [fawazahmed0/currency-api](https://github.com/fawazahmed0/exchange-api) (with Cloudflare Pages mirror) and open.er-api.com for exchange rates and history
- gold-api.com for the spot gold price (falls back to the XAU rate from the currency API)

## Build

Requires JDK 17+ and the Android SDK (API 35).

```
./gradlew testDebugUnitTest lintDebug assembleDebug
```

The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

## CI/CD

- `Android CI` runs unit tests, lint and a debug build on every push and pull request to `main`, and uploads the APK as an artifact.
- `Release` builds APKs on `v*` tags (or manually) and publishes them to GitHub Releases.
