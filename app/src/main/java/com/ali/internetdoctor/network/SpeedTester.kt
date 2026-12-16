package com.ali.internetdoctor.network

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.IOException
import java.util.concurrent.TimeUnit
import kotlin.system.measureTimeMillis

data class SpeedTestResult(
    val pingMs: Long,
    val downloadMbps: Double,
    val uploadMbps: Double
)

class SpeedTester {

    private val client = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    private val pingUrl = "https://www.cloudflare.com/cdn-cgi/trace"
    private val downloadUrl = "https://speed.cloudflare.com/__down?bytes=5000000"

    suspend fun runTest(
        onProgress: (String) -> Unit = {}
    ): SpeedTestResult = withContext(Dispatchers.IO) {
        onProgress("در حال اندازه‌گیری پینگ...")
        val ping = measurePing()

        onProgress("در حال تست سرعت دانلود...")
        val download = measureDownload()

        onProgress("در حال تست سرعت آپلود...")
        val upload = measureUploadApprox()

        SpeedTestResult(
            pingMs = ping,
            downloadMbps = download,
            uploadMbps = upload
        )
    }

    private fun measurePing(): Long {
        return try {
            val times = mutableListOf<Long>()
            repeat(3) {
                val time = measureTimeMillis {
                    val request = Request.Builder().url(pingUrl).head().build()
                    client.newCall(request).execute().use { }
                }
                times.add(time)
            }
            times.average().toLong()
        } catch (e: Exception) {
            -1L
        }
    }

    private fun measureDownload(): Double {
        return try {
            val request = Request.Builder().url(downloadUrl).build()
            val timeMs = measureTimeMillis {
                client.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) throw IOException("Download failed")
                    response.body?.bytes()
                }
            }
            val megabits = 5.0 * 8
            val seconds = timeMs / 1000.0
            if (seconds > 0) megabits / seconds else 0.0
        } catch (e: Exception) {
            0.0
        }
    }

    private fun measureUploadApprox(): Double {
        return 0.0
    }
}
