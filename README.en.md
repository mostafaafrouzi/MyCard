# MyCard

[فارسی](README.md) · **English**

An Android app for keeping Iranian bank card numbers, IBANs (Sheba) and account numbers entirely on your own phone, with no network access whatsoever.

Every time someone asks for your card number, or you need to dig up the IBAN of an account, you end up scrolling through old chats and notes. MyCard keeps all of it in one encrypted place on your device: one tap to copy, one button to share.

`Version 1.2.0` · Android 8 (API 26)+ · MIT

> The app's interface is Persian-only. This README is in English for developers.

---

## What it does

### Two separate sections

**My Cards** is where you store your own cards with full details, including CVV2 and expiry date. **Others' Cards** is for numbers you only ever need in order to send money, so there are no CVV2 or expiry fields there.

### Automatic bank detection

Type the first six digits and the bank is identified, with its logo and brand color applied to the card. If a number isn't recognized, pick the bank from the list.

The list currently covers **45 Iranian banks, credit institutions and neo-banks**, 39 of which are detected automatically by BIN. Neo-banks (Blu, WePod, Hi-Bank, Bankino, Banket, Metabank, Digipay) are shown nested under their parent bank.

### Copy and share

Tap any value to copy it: card number, IBAN, account number, CVV2. What lands on the clipboard is always plain ASCII digits with no spaces or dashes, so it pastes correctly into any app. On Android 13+ the clipboard entry is flagged as sensitive so its contents don't appear in the clipboard preview toast.

The share button sends the card's details as clean formatted text to WhatsApp, Telegram or anything else. **CVV2 and expiry date are never included in shared text.**

CVV2 is masked by default. Tapping the eye icon reveals it; tapping again copies it and re-hides it.

### Finding and arranging

Search matches on cardholder name, bank name, card number, IBAN and account number. New cards are appended to the end of the list so they never disturb an arrangement you have already made, and you can long-press and drag cards into any order you like. Whatever order you build is persisted.

### Security

- **PIN** (4 to 8 digits) and **fingerprint** unlock
- The app locks as soon as it goes to the background; an auto-lock delay can be set in Settings
- When the app itself sends you elsewhere (share sheet, file picker, links), you have up to 2 minutes to come back before it locks
- After 5 wrong PINs in a row, PIN entry is blocked for 30 seconds, and longer after each further mistake (up to 30 minutes)
- Screenshots and recent-apps previews are blocked by default (`FLAG_SECURE`), with a toggle in Settings
- The database is encrypted with **SQLCipher**, and its key lives in `EncryptedSharedPreferences` backed by the Android Keystore
- The PIN is hashed with PBKDF2 and a random salt, so the PIN itself is never stored

The lock is off by default, but the app doesn't wait for you to discover it in Settings. A one-time sheet offers to turn it on right after your first card is saved, and a small dismissible banner sits above the list for as long as no lock is set. Accepting sets up a PIN first, then offers fingerprint unlock only when the device actually has biometrics enrolled.

### Backup

Settings lets you export a `.mycard` file containing all cards and appearance preferences. The file is encrypted with AES-256-GCM using a key derived from your password via PBKDF2 with 120,000 iterations.

**A password is mandatory**, with a minimum of six characters. Since a backup contains full card numbers and CVV2 codes, the app will not write one without a password; the alternative would be deriving the key from a constant baked into the APK, which would let anyone with the app open the file.

> Keep the password somewhere safe. The key is derived from it and nothing else, so a forgotten password means the file cannot be opened by anyone.

Restoring replaces your entire card list with the contents of the file. PIN and biometric settings are never written to the backup and must be set up again afterwards. That is deliberate: the PIN hash never leaves the device, so restoring only the "lock enabled" flag would leave you behind a lock with no PIN to enter.

### Appearance

- Light, dark, or follow-system theme
- Choice of **Iran Yekan X** or **Iran Sans X** typeface
- Persian or Latin digits, configured independently for the UI and for card numbers (defaults: Persian for the UI, Latin for card numbers). This only affects rendering, and stored, copied and shared data is always ASCII digits.

### Experimental features

Found under "Experimental" in Settings:

| Feature | What it does | Default |
|---|---|---|
| Expiry reminders | Local notification for cards expiring within a month | Off |
| Group by bank | Groups cards under bank headers with a per-bank filter | Off |
| Compact list | Collapses each card to a single row that expands on tap | Off |
| Haptic on copy | Short tactile feedback after copying | On |

Expiry reminders are fully local: WorkManager runs a daily check, each card is announced once per stage (the month before, the last month, after expiry), and no request ever leaves the device.

---

## Privacy

**The app does not declare the `INTERNET` permission.** It physically cannot send anything anywhere, and you can verify this in `AndroidManifest.xml`.

- No ads, no analytics, no tracking SDKs
- Android cloud backup is deliberately disabled (`allowBackup="false"`) so card data never reaches Google's servers
- No storage permissions are requested, and backup files are written through the system file picker (SAF)

### Permissions requested

| Permission | Why | When |
|---|---|---|
| `USE_BIOMETRIC` | Fingerprint unlock | Only if you enable it |
| `VIBRATE` | Short buzz after copying | Only if haptic-on-copy is on |
| `POST_NOTIFICATIONS` | Expiry reminder notifications | Only if you enable reminders |
| `RECEIVE_BOOT_COMPLETED` | Reschedule the reminder check after a reboot | Only if reminders are on |

---

## Download

- **GitHub Releases:** [latest release](https://github.com/mostafaafrouzi/MyCard/releases/latest)
- **Cafe Bazaar:** [MyCard](https://cafebazaar.ir/app/com.afrouzi.mycard)
- **Myket:** [MyCard](https://myket.ir/app/com.afrouzi.mycard)
- **Google Play:** coming soon

---

## Changelog

### 1.2.0

- Auto-lock is no longer skipped after a fingerprint unlock or a cancelled share
- The fingerprint prompt opens when you return to an auto-locked app
- Limit on PIN attempts
- If restoring a backup fails, the previous cards stay in place
- Manually chosen neo-banks without a BIN (Hibank, Bankino, Banket, Metabank, Digipay) are kept
- Expiry reminders treat a card as valid until the last day of its Jalali month
- Rotating the screen or switching the theme no longer clears a half-filled form
- A backup is reported as saved only when the file was actually written
- The duplicate card error shows inside the form, and a suspicious card number or Sheba gets a warning
- Expiry reminders announce each stage once instead of every day
- A missing browser or file picker, or a broken device security key, shows a message instead of crashing
- The PIN is masked in the dialog that turns the lock off
- Privacy text on the About screen

### 1.1.0

- Audited BIN table; Persian/Arabic digit detection; repair of stored bank ids on startup
- Official bank logos from zegond / houtan icon sets (Mellat and others corrected)
- Merged banks keep historical identity with parent bank links
- Configurable auto-lock delay; screenshot blocking toggle in Settings

### 1.0.0

First public release. Everything described above ships in this version:

- Separate sections for your own cards and other people's cards
- Automatic BIN-based bank detection with brand logos and colors for 45 banks and neo-banks
- Four-box card number entry with auto-advance, whole-number paste, and backspace that crosses box boundaries
- One-tap copy, share without CVV2 or expiry, masked CVV2
- Search across every field, plus manual drag-to-reorder
- PIN and fingerprint lock, automatic lock in the background, screenshot blocking
- A lock suggestion after the first card is saved, for people who never open Settings
- SQLCipher-encrypted database
- `.mycard` backup and restore with a mandatory password
- Light, dark and system themes, two typefaces, independent Persian and Latin digit settings
- Four experimental features: expiry reminders, group by bank, compact list, haptic on copy

---

## Development

### Stack

Kotlin · Jetpack Compose · Material 3 · Room + SQLCipher · DataStore · BiometricPrompt · WorkManager

| | |
|---|---|
| Package | `com.afrouzi.mycard` |
| minSdk / targetSdk / compileSdk | 26 / 35 / 35 |
| AGP / Kotlin | 8.7.3 / 2.0.21 |
| versionName / versionCode | 1.2.0 / 3 |

### Project layout

```
app/src/main/java/com/afrouzi/mycard/
├── data/
│   ├── bank/          bank list and BIN detection
│   ├── backup/        .mycard container reader/writer
│   ├── db/            Room and SQLCipher setup
│   ├── model/         BankCard entity
│   └── prefs/         DataStore-backed settings
├── reminders/         expiry reminders via WorkManager
├── security/          PIN hashing and database key
├── ui/                Compose screens and components
└── util/              number formatting, digit rendering, share text
```

### Database and migrations

Room schemas are exported to `app/schemas/` and committed, and there is no `fallbackToDestructiveMigration` anywhere in the code. If the database version is bumped without a matching migration, opening the database fails loudly on purpose, rather than silently wiping the user's cards. Whenever you change the `BankCard` entity, bump `version` and add the new migration to `ALL_MIGRATIONS` in `AppDatabase.kt`.

### Building

```bash
git clone https://github.com/mostafaafrouzi/MyCard.git
cd MyCard
./gradlew assembleDebug
```

For a locally signed release build, create `keystore.properties` in the project root. It is gitignored and must never be committed:

```properties
storeFile=keystore/mycard-release.jks
storePassword=...
keyAlias=...
keyPassword=...
```

Then:

```bash
./gradlew assembleRelease bundleRelease
```

The APK is for direct installation and Cafe Bazaar; the AAB is for the Google Play Console. Without `keystore.properties` the release build is produced unsigned.

### Release automation

`.github/workflows/release.yml` runs on any `v*` tag push. It signs the APK and AAB with the project key, verifies both with `apksigner` and `jarsigner`, and publishes a GitHub release whose body is read from `.github/release-notes.md`.

Required repository secrets:

| Secret | Contents |
|---|---|
| `KEYSTORE_BASE64` | The `.jks` file, base64-encoded |
| `KEYSTORE_PASSWORD` | Keystore password |
| `KEY_ALIAS` | Key alias |
| `KEY_PASSWORD` | Key password |

```bash
git tag -a v1.2.0 -m "Release 1.2.0"
git push origin v1.2.0
```

The signing key is not in the repository and never should be. Keep a secure backup of the `.jks` file and its passwords, because losing them means you can no longer ship updates for this application ID.

### Fonts

The app uses the **Iran Yekan X** and **Iran Sans X** families. The license text is in `app/src/main/assets/fontiran/`. If you intend to reuse this project commercially, review the font license separately.

---

## Author

**Mostafa Afrouzi**

- Website: [afrouzi.ir/en](https://afrouzi.ir/en/?utm_source=github&utm_medium=readme_en&utm_campaign=mycard)
- GitHub: [github.com/mostafaafrouzi](https://github.com/mostafaafrouzi)
- LinkedIn: [linkedin.com/in/mostafaafrouzi](https://linkedin.com/in/mostafaafrouzi)
- Other apps on Cafe Bazaar: [cafebazaar.ir/developer/057657612999](https://cafebazaar.ir/developer/057657612999)

## Contributing

Issues and pull requests are welcome. If a bank is missing or a BIN is wrong, edit `data/bank/IranianBanks.kt`.

## License

MIT, see [LICENSE](LICENSE)
