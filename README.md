# بلو ایجنت — BluBank Agent

داشبورد هوشمند تحلیل صورتحساب اکسل بلوبانک و دستیار مالی مبتنی بر هوش مصنوعی

[![Build Android APK](https://github.com/arefkyanmehr1/blubank/actions/workflows/android-apk.yml/badge.svg)](https://github.com/arefkyanmehr1/blubank/actions/workflows/android-apk.yml)
[![Version](https://img.shields.io/github/v/release/arefkyanmehr1/blubank?label=release&color=blue)](https://github.com/arefkyanmehr1/blubank/releases/latest)
[![Android](https://img.shields.io/badge/Android-7.0%2B%20%28API%2024%29-green)](https://github.com/arefkyanmehr1/blubank/releases/latest)

## معرفی

بلو ایجنت یک برنامه اندرویدی است که صورتحسابهای اکسل بلوبانک را تحلیل میکند و با کمک یک دستیار مالی هوش مصنوعی، خلاصهای از تراکنشها و الگوهای مالی در اختیار کاربر قرار میدهد. پردازش مدل از سمت سرور و با استفاده از Gemini انجام میشود تا نیازی به کلید API داخل دستگاه نباشد.

## قابلیتها

- بارگذاری و تحلیل فایلهای اکسل صورتحساب بلوبانک
- نمایش خلاصه و دستهبندی تراکنشها در یک داشبورد
- دستیار مالی هوش مصنوعی برای پرسش و پاسخ درباره دادهها
- پردازش مدل سمت سرور بدون نیاز به کلید API محلی
- رابط کاربری بومی اندروید با Jetpack Compose

## دانلود و نصب

آخرین نسخه پایدار: **v1.1.0**

[دانلود مستقیم فایل APK](https://github.com/arefkyanmehr1/blubank/releases/latest/download/blubank-v1.1.0-debug.apk)

روش نصب:

1. فایل APK را از لینک بالا دانلود کنید.
2. فایل را باز کنید و گزینه نصب از منابع ناشناخته را تأیید کنید.
3. نصب را کامل کنید و برنامه را اجرا نمایید.

حداقل اندروید مورد نیاز: **7.0 (API 24)** — هدف ساخت: **Android 16 (API 36)**.

## اطلاعات فنی

| مورد | مقدار |
| --- | --- |
| نام بسته | `com.aistudio.bluagent.kxmzpq` |
| نام نسخه | `1.1.0` |
| کد نسخه | `2` |
| زبان | Kotlin |
| رابط کاربری | Jetpack Compose |
| حداقل اندروید | 7.0 (API 24) |
| اندروید هدف | 16 (API 36) |

## ساخت از منبع

```bash
git clone https://github.com/arefkyanmehr1/blubank.git
cd blubank
./gradlew assembleDebug
```

فایل خروجی در مسیر `app/build/outputs/apk/debug/app-debug.apk` قرار میگیرد.
همچنین میتوانید از فایل `.github/workflows/android-apk.yml` برای ساخت خودکار در GitHub Actions استفاده کنید.

## نسخهها

تمام انتشارها و یادداشتهای هر نسخه در [بخش Releases](https://github.com/arefkyanmehr1/blubank/releases) موجود است.
نسخهها از الگوی نسخهسازی معنایی پیروی میکنند: `v<بزرگ>.<کوچک>.<وصله>`.

## یادداشت

فایل منتشرشده در این ریلیز، بیلد دیباگ حاصل از GitHub Actions است و با کلید دیباگ امضا شده است. برای انتشار رسمی در فروشگاهها باید بیلد امضاشده با کلید انتشار تهیه شود.

## لوگوهای بانکها

از نسخه ۱.۱.۰، لوگوهای واقعی بانکها بهصورت فایلهای برداری داخل خود اپ قرار دارند و بدون نیاز به اینترنت نمایش داده میشوند. این لوگوها از مجموعه [لوگوهای بانک و درگاههای پرداخت ایرانی](https://github.com/zegond/logos-per-banks) گرفته شدهاند که تحت لیسانس CC0 1.0 است.

برای بانک بلوبانک که لوگوی اختصاصی در این مجموعه وجود ندارد، از نشانگر رنگی پیشفرض استفاده میشود.
