# بلو ایجنت

داشبورد هوشمند تحلیل صورتحساب اکسل بلوبانک و دستیار مالی مبتنی بر هوش مصنوعی.

[![Build](https://github.com/arefkyanmehr1/aref-blubank/actions/workflows/android-apk.yml/badge.svg)](https://github.com/arefkyanmehr1/aref-blubank/actions/workflows/android-apk.yml)
[![Release](https://img.shields.io/github/v/release/arefkyanmehr1/aref-blubank?label=version&color=blue)](https://github.com/arefkyanmehr1/aref-blubank/releases/latest)
[![Android](https://img.shields.io/badge/Android-7.0%2B-green)](https://github.com/arefkyanmehr1/aref-blubank/releases/latest)

## معرفی

بلو ایجنت صورتحساب اکسل بلوبانک را تحلیل میکند و با کمک دستیار مالی هوش مصنوعی، خلاصهای از تراکنشها و الگوهای مالی در اختیار کاربر قرار میدهد. پردازش مدل سمت سرور انجام میشود و نیازی به وارد کردن کلید API در دستگاه نیست.

## قابلیتها

- بارگذاری و تحلیل فایل اکسل صورتحساب بلوبانک
- داشبورد شاخصها، نمودارها و دستهبندی تراکنشها
- جستجو و فیلتر بر اساس تاریخ، نوع تراکنش، مبلغ و طرف حساب
- دستیار مالی هوش مصنوعی برای پرسش و پاسخ درباره دادهها
- تهیه و اشتراکگذاری رسید تراکنشها
- نمایش لوگوی بانکها و مؤسسات اعتباری

## دانلود

[دانلود آخرین نسخه](https://github.com/arefkyanmehr1/aref-blubank/releases/latest)

[دانلود مستقیم فایل APK](https://github.com/arefkyanmehr1/aref-blubank/releases/latest/download/blubank-v1.3.0-debug.apk)

اندروید ۷.۰ (API 24) یا بالاتر مورد نیاز است.

## ساخت از منبع

```bash
git clone https://github.com/arefkyanmehr1/aref-blubank.git
cd aref-blubank
./gradlew assembleDebug
```

خروجی در `app/build/outputs/apk/debug/app-debug.apk` قرار میگیرد.

## فناوریها

Kotlin · Jetpack Compose · Paging 3 · Coil · DataStore · Gemini API
