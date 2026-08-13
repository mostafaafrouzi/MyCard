## فارسی

اولین نسخهٔ عمومی **کارت من**، برنامه‌ای برای نگه‌داری شماره کارت، شبا و شماره حساب، کاملاً روی گوشی خودتان و بدون هیچ ارتباطی با اینترنت.

**کارت‌ها**
- دو بخش جدا: «کارت‌های من» با CVV2 و تاریخ انقضا، و «کارت‌های دیگران» فقط با اطلاعات لازم برای واریز
- تشخیص خودکار بانک از شش رقم اول کارت، همراه با لوگو و رنگ برند؛ ۴۵ بانک، مؤسسهٔ اعتباری و نئوبانک ایرانی در فهرست
- فرم شماره کارت با چهار خانهٔ جدا: جابه‌جایی خودکار، جای‌گذاری کل شماره در یک حرکت، و بک‌اسپیس که بین خانه‌ها عقب می‌رود

**کپی و اشتراک‌گذاری**
- لمس هر مقدار برای کپی، همیشه با رقم استاندارد انگلیسی و بدون فاصله تا همه‌جا درست جای‌گذاری شود
- CVV2 پیش‌فرض پوشانده است و متن اشتراک‌گذاری هیچ‌وقت CVV2 و تاریخ انقضا را شامل نمی‌شود
- روی اندروید ۱۳ و بالاتر، محتوای کپی‌شده به‌عنوان «حساس» علامت می‌خورد

**امنیت**
- ورود با پین و اثر انگشت، قفل خودکار به محض رفتن برنامه به پس‌زمینه
- مسدود کردن اسکرین‌شات و پیش‌نمایش در فهرست برنامه‌های اخیر
- پیشنهاد فعال کردن قفل بعد از ذخیرهٔ اولین کارت، برای کسانی که سراغ تنظیمات نمی‌روند
- پایگاه‌دادهٔ رمزنگاری‌شده با SQLCipher و کلید نگه‌داری‌شده در ناحیهٔ امن دستگاه
- بکاپ و بازگردانی با فایل `.mycard` رمزنگاری‌شده (AES-256-GCM)؛ گذاشتن رمز اجباری است تا فایل بدون رمز شما باز نشود

**ظاهر و راحتی**
- تم روشن، تاریک یا مطابق دستگاه؛ فونت ایران‌یکان X و ایران‌سنس X
- تنظیم جداگانهٔ ارقام فارسی و انگلیسی برای رابط کاربری و شماره کارت
- جستجو در نام، بانک، شماره کارت، شبا و حساب؛ چیدمان دستی کارت‌ها با کشیدن

**قابلیت‌های آزمایشی** در تنظیمات: یادآوری محلی انقضای کارت، گروه‌بندی بر اساس بانک، لیست فشرده و لرزش هنگام کپی.

**حریم خصوصی:** برنامه مجوز `INTERNET` ندارد، بدون تبلیغ و آنالیتیکس است و بکاپ ابری اندروید هم عمداً غیرفعال شده است.

---

## English

The first public release of **MyCard**, an app for keeping Iranian bank card numbers, IBANs and account numbers entirely on your own device, with no network access at all.

**Cards**
- Two separate sections: "My Cards" with CVV2 and expiry, and "Others' Cards" with only what you need to send money
- Automatic bank detection from the first six digits, with brand logo and color; 45 Iranian banks, credit institutions and neo-banks included
- Four-box card number entry with auto-advance, whole-number paste, and backspace that crosses box boundaries

**Copy and share**
- Tap any value to copy it, always as plain ASCII digits with no separators so it pastes cleanly anywhere
- CVV2 is masked by default, and shared text never includes CVV2 or expiry date
- On Android 13+ the clipboard entry is flagged as sensitive

**Security**
- PIN and fingerprint unlock, with automatic locking the moment the app is backgrounded
- Screenshots and recent-apps previews blocked
- A lock suggestion right after the first card is saved, for people who never open Settings
- SQLCipher-encrypted database with its key held in the Android Keystore backed secure store
- Encrypted `.mycard` backup and restore (AES-256-GCM); a password is required, so no backup is ever readable without it

**Appearance and convenience**
- Light, dark or follow-system theme; Iran Yekan X and Iran Sans X typefaces
- Persian or Latin digits, configured independently for the UI and for card numbers
- Search across name, bank, card number, IBAN and account; manual drag-to-reorder

**Experimental features** in Settings: local expiry reminders, group by bank, compact list, and haptic feedback on copy.

**Privacy:** no `INTERNET` permission, no ads, no analytics, and Android cloud backup is deliberately disabled.

> The app's interface is Persian-only.

---

## Downloads

- **APK** for direct installation and Cafe Bazaar
- **AAB** for Google Play Console upload

Both artifacts are signed with the project release key.

`com.afrouzi.mycard` · versionName 1.0.0 · versionCode 1 · minSdk 26 · targetSdk 35

---

Full documentation: [فارسی](https://github.com/mostafaafrouzi/MyCard/blob/main/README.md) · [English](https://github.com/mostafaafrouzi/MyCard/blob/main/README.en.md)

Built by [Mostafa Afrouzi](https://afrouzi.ir/?utm_source=github&utm_medium=release_notes&utm_campaign=mycard)
