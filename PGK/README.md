# PGK Keyboard v1 (فارسی + English)

## ساخت APK
1. پروژه را در Android Studio (نسخه Koala یا جدیدتر) با JDK 17 باز کنید و Sync را بزنید.
2. Build > Build APK(s)  یا  `./gradlew assembleDebug` (در Android Studio فایل wrapper خودکار ساخته می‌شود).
3. خروجی: app/build/outputs/apk/debug/app-debug.apk

## فعال‌سازی
برنامه را باز کنید: ۱) فعال‌سازی ← PGK را روشن کنید. ۲) انتخاب کیبورد. ۳) در کادر تست تایپ کنید.

## ساختار
- Layouts.kt: چینش حروف (fa/en)، اعداد، نمادها
- KeyboardView.kt: رندر با Canvas، لمس، نگه‌داشتن، تکرار Backspace
- PgkImeService.kt: InputMethodService، Enter، فیلد رمز (پیش‌فرض انگلیسی)
- MainActivity.kt / Prefs.kt: تنظیمات ماندگار

## افزودن زبان
در Layouts.kt ردیف‌های حروف زبان جدید را اضافه و در PgkImeService کلید LANG را به لیست زبان‌ها وصل کنید.
