## فارسی

نسخهٔ **۱.۱.۰** — اصلاح تشخیص بانک و لوگوی رسمی بانک‌ها.

**تشخیص بانک**
- جدول BIN بازبینی شد؛ تشخیص با ارقام فارسی و عربی هم کار می‌کند
- کارت‌های ذخیره‌شدهٔ قبلی هنگام اجرای برنامه با BIN فعلی هم‌تراز می‌شوند
- در فرم ویرایش و در لیست کارت، بانک از روی شمارهٔ کارت تشخیص داده می‌شود (نه فقط مقدار ذخیره‌شدهٔ قدیمی)
- بانک‌های ادغام‌شده (مثل قوامین، انصار، حکمت) هویت تاریخی خود را نگه می‌دارند و به بانک مادر متصل‌اند

**لوگوها**
- لوگوی بانک‌ها از مجموعهٔ رسمی [zegond/logos-per-banks](https://github.com/zegond/logos-per-banks) و [houtan-rocky/iranian-banks-react-icons](https://github.com/houtan-rocky/iranian-banks-react-icons) جایگزین شد (از جمله ملت، قوامین، پارسیان، تجارت، شهر و …)

**امنیت و تنظیمات**
- زمان قفل خودکار قابل تنظیم است (فوری تا ۳۰ دقیقه، یا مقدار دلخواه)
- مسدود کردن اسکرین‌شات از تنظیمات روشن/خاموش می‌شود

**حریم خصوصی:** همچنان بدون `INTERNET`، بدون تبلیغ و آنالیتیکس.

---

## English

**1.1.0** — bank detection fixes and official bank logos.

**Bank detection**
- BIN table audited; Persian and Arabic digits are supported
- Existing saved cards are re-aligned to the current BIN table on startup
- Edit form and card list resolve the bank from the card number (not only a stale stored id)
- Merged banks keep their historical identity and link to the parent bank

**Logos**
- Bank logos refreshed from [zegond/logos-per-banks](https://github.com/zegond/logos-per-banks) and [houtan-rocky/iranian-banks-react-icons](https://github.com/houtan-rocky/iranian-banks-react-icons)

**Security and settings**
- Configurable auto-lock delay (immediate through 30 minutes, or a custom value)
- Screenshot blocking can be toggled in Settings

**Privacy:** still no `INTERNET` permission, no ads, no analytics.

> The app's interface is Persian-only.

---

## Downloads

- **APK** for direct installation and Cafe Bazaar
- **AAB** for Google Play Console upload

Both artifacts are signed with the project release key.

`com.afrouzi.mycard` · versionName 1.1.0 · versionCode 2 · minSdk 26 · targetSdk 35

---

Full documentation: [فارسی](https://github.com/mostafaafrouzi/MyCard/blob/main/README.md) · [English](https://github.com/mostafaafrouzi/MyCard/blob/main/README.en.md)

Built by [Mostafa Afrouzi](https://afrouzi.ir/?utm_source=github&utm_medium=release_notes&utm_campaign=mycard)
