package com.ali.internetdoctor.diagnosis

enum class ProblemLevel {
    OK, WARNING, ERROR
}

data class DiagnosisResult(
    val level: ProblemLevel,
    val title: String,
    val message: String,
    val solutions: List<String>
)

class ProblemAnalyzer {

    fun analyze(
        hasInternet: Boolean,
        networkType: String,
        pingMs: Long,
        downloadMbps: Double,
        gatewayIp: String
    ): DiagnosisResult {

        if (!hasInternet) {
            return DiagnosisResult(
                level = ProblemLevel.ERROR,
                title = "اینترنت قطع است",
                message = "دستگاه به اینترنت دسترسی ندارد.",
                solutions = listOf(
                    "مودم را از برق بکشید، ۳۰ ثانیه صبر کنید و دوباره وصل کنید.",
                    "بررسی کنید که سیم تلفن یا فیبر به مودم وصل باشد.",
                    "اگر از WiFi استفاده می‌کنید، یک‌بار حالت هواپیما را روشن و خاموش کنید.",
                    "در صورت ادامه مشکل با پشتیبانی مخابرات تماس بگیرید."
                )
            )
        }

        if (gatewayIp.isBlank()) {
            return DiagnosisResult(
                level = ProblemLevel.WARNING,
                title = "مودم پیدا نشد",
                message = "آدرس مودم (Gateway) شناسایی نشد.",
                solutions = listOf(
                    "مطمئن شوید به WiFi مودم D-Link خود متصل هستید.",
                    "در تنظیمات مودم، IP را به‌صورت دستی وارد کنید (معمولاً 192.168.0.1)."
                )
            )
        }

        if (pingMs > 150) {
            return DiagnosisResult(
                level = ProblemLevel.WARNING,
                title = "تأخیر (پینگ) بالا",
                message = "پینگ شما ${pingMs} میلی‌ثانیه است.",
                solutions = listOf(
                    "به مودم نزدیک‌تر شوید یا از باند ۵ گیگاهرتز استفاده کنید.",
                    "دستگاه‌های پرمصرف را موقتاً قطع کنید.",
                    "مودم را ریستارت کنید.",
                    "کانال WiFi را در پنل مودم تغییر دهید."
                )
            )
        }

        if (downloadMbps in 0.1..5.0) {
            return DiagnosisResult(
                level = ProblemLevel.WARNING,
                title = "سرعت دانلود پایین",
                message = "سرعت دانلود حدود %.1f مگابیت بر ثانیه است.".format(downloadMbps),
                solutions = listOf(
                    "تست را یک‌بار با کابل LAN انجام دهید.",
                    "مودم را ریستارت کنید.",
                    "در پنل مودم وضعیت خط را بررسی کنید.",
                    "با پشتیبانی مخابرات تماس بگیرید."
                )
            )
        }

        return DiagnosisResult(
            level = ProblemLevel.OK,
            title = "وضعیت اینترنت خوب است",
            message = "اتصال پایدار به نظر می‌رسد. پینگ ${pingMs} ms و دانلود حدود %.1f Mbps.".format(downloadMbps),
            solutions = emptyList()
        )
    }
}
