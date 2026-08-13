# Kart-e Man | کارت من

[🇮🇷 فارسی](README.md) | [🇺🇸 English](README.en.md)

An Android app for managing Iranian bank cards — **fully offline**, no ads, no tracking.

Current version: **1.0.0** (`versionCode` 1)

---

## Features

- **My Cards** (with CVV2 & expiry) and **Others' Cards**
- Bank detection from BIN, brand color, and bank badge; unknown banks use a building icon
- Tap card number / IBAN / account / CVV2 to **copy**; optional short haptic
- **Share** via the Android system sheet
- **Search** from the FAB; Back hides the keyboard first, then closes search
- **Drag-and-drop reorder** (order is persisted)
- **PIN** + **fingerprint** unlock; lock when the app goes to the background
- Encrypted Room DB (SQLCipher) + encrypted `.mycard` backup (optional password)
- Light / Dark / System theme
- **Iran Yekan** & **Iran Sans** fonts (switchable)
- Digits stay ASCII in data, copy, and share; Persian look via FaNum fonts
- Expiry and CVV2 values are LTR; the CVV2 visibility toggle sits to the left of the value
- Expiry month must be 1–12; filling month or year requires both

### Experimental (off by default, in Settings)

- Local expiry reminders (no internet; needs notification permission)
- Group and filter by bank
- Compact list (tap a row to expand details)

---

## Privacy

No `INTERNET` permission. No analytics. Android cloud backup disabled. Storage access only via SAF when backing up or restoring.

---

## Permissions

| Permission | Why | When |
|------------|-----|------|
| `USE_BIOMETRIC` | Fingerprint unlock | Only if the user enables it |
| `VIBRATE` | Haptic on copy | If haptic copy is on |
| `POST_NOTIFICATIONS` | Expiry reminders | Only if the experimental toggle is on |
| `RECEIVE_BOOT_COMPLETED` | Reschedule reminders after reboot | Only if reminders are on |

---

## Get the app

- **GitHub Releases:** [github.com/mostafaafrouzi/MyCard/releases](https://github.com/mostafaafrouzi/MyCard/releases)
- **Cafe Bazaar:** after the first store upload, using this same signing key
- **Google Play:** after uploading the signed AAB

---

## Changelog

### v1.0.0

Initial public release: my/others cards, copy & share, PIN/biometric lock, `.mycard` backup, theme & fonts, encrypted DB, search, drag-and-drop reorder, and experimental expiry reminders / group-by-bank / compact list.

---

## Build

```bash
./gradlew assembleDebug
```

Local release (needs `keystore.properties` in the repo root; copy `keystore.properties.example`):

```bash
./gradlew assembleRelease bundleRelease
```

- **APK** for Cafe Bazaar and sideload
- **AAB** for Google Play Console

## Release

`.github/workflows/release.yml` runs on `v*` tags, signs APK + AAB with your upload key, and creates a GitHub Release.

Secrets: `KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_PASSWORD`, `KEY_ALIAS`

```bash
git tag -a v1.0.0 -m "Release version 1.0.0"
git push origin v1.0.0
```

The keystore is not in git. Back up your local `keystore/` folder securely.

## Developer

**Mostafa Afrouzi**

- [GitHub](https://github.com/mostafaafrouzi)
- [LinkedIn](https://linkedin.com/in/mostafaafrouzi)
- Website (Persian, UTM) — [afrouzi.ir](https://afrouzi.ir/?utm_source=github&utm_medium=readme_en&utm_campaign=mycard)
- Website (English, UTM) — [afrouzi.ir/en](https://afrouzi.ir/en/?utm_source=github&utm_medium=readme_en&utm_campaign=mycard)
- Cafe Bazaar developer page — [cafebazaar.ir/developer/057657612999](https://cafebazaar.ir/developer/057657612999)

## License

MIT
