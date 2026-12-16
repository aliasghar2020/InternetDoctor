# دکتر اینترنت (Internet Doctor)

اپلیکیشن شخصی اندروید برای بررسی وضعیت اینترنت و مودم D-Link.

## قابلیت‌ها

- تشخیص نوع شبکه (WiFi / داده موبایل)
- پیدا کردن خودکار IP دستگاه و Gateway (مودم)
- تست پینگ و سرعت دانلود
- تشخیص مشکل و پیشنهاد راهکار عملی
- ذخیره اطلاعات ورود به مودم
- باز کردن پنل مودم D-Link داخل اپ (WebView)

## نیازمندی‌ها

- Android Studio Ladybug (2024.2.1) یا جدیدتر
- JDK 17
- حداقل اندروید ۸ (API 26)

## نحوه اجرا

1. پروژه را در Android Studio باز کنید.
2. صبر کنید تا Gradle Sync انجام شود.
3. یک امولاتور یا گوشی واقعی وصل کنید.
4. روی Run کلیک کنید.

## ساختار پروژه

```
app/src/main/java/com/ali/internetdoctor/
├── MainActivity.kt
├── ui/
│   ├── theme/Theme.kt
│   └── screens/
│       ├── MainScreen.kt
│       ├── ResultScreen.kt
│       ├── ModemSettingsScreen.kt
│       └── ModemWebViewScreen.kt
├── network/
│   ├── NetworkInfoProvider.kt
│   └── SpeedTester.kt
├── data/
│   └── ModemPreferences.kt
├── diagnosis/
│   └── ProblemAnalyzer.kt
└── viewmodel/
    └── MainViewModel.kt
```

## نکات

- اطلاعات مودم فقط روی گوشی ذخیره می‌شود.
- تست آپلود فعلاً پیاده‌سازی نشده (نیاز به سرور تست دارد).
- برای مودم‌های D-Link معمولاً آدرس `192.168.0.1` یا `192.168.1.1` و کاربر `admin` است.
