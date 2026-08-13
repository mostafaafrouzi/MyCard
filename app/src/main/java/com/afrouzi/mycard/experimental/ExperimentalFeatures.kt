package com.afrouzi.mycard.experimental

/**
 * کلید خاموش‌کردن سریع قابلیت‌های آزمایشی.
 *
 * اگر [UI_ENABLED] را `false` کنید:
 * - بخش «آزمایشی» از تنظیمات حذف می‌شود
 * - همهٔ این قابلیت‌ها به حالت پیش‌فرض برمی‌گردند
 *   (یادآوری و گروه‌بندی و لیست فشرده خاموش؛ لرزش کپی روشن)
 *
 * برای حذف کامل بعداً: این فایل، Worker یادآوری، و فلگ‌های
 * `exp_*` در SettingsRepository را بردارید.
 */
object ExperimentalFeatures {
    const val UI_ENABLED = true
}
