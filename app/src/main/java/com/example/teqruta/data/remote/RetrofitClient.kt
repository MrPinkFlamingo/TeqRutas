package com.example.teqruta.data.remote

import android.os.Build
import com.example.teqruta.data.remote.api.TeqRutaApiService
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.io.IOException
import java.util.concurrent.TimeUnit

object RetrofitClient {

    private const val EMULATOR_HOST = "10.0.2.2"
    private const val USB_REVERSE_HOST = "127.0.0.1"
    private const val WIFI_PC_HOST = "10.155.14.220"
    private const val API_PORT = 9090

    private const val BASE_URL = "http://$EMULATOR_HOST:$API_PORT/api/"

    private fun esEmulador(): Boolean {
        return Build.FINGERPRINT.startsWith("generic")
            || Build.FINGERPRINT.startsWith("unknown")
            || Build.MODEL.contains("google_sdk")
            || Build.MODEL.contains("Emulator")
            || Build.MODEL.contains("Android SDK built for x86")
            || Build.PRODUCT.contains("sdk_gphone")
            || Build.HARDWARE.contains("ranchu")
            || Build.HARDWARE.contains("goldfish")
    }

    /**
     * Enruta automáticamente según el dispositivo:
     * - Emulador Android Studio -> 10.0.2.2:9090
     * - Celular físico por USB (adb reverse) -> 127.0.0.1:9090
     * - Celular físico por Wi-Fi -> IP local del PC (10.155.14.220:9090)
     */
    private val hostRouterInterceptor = Interceptor { chain ->
        val original = chain.request()
        if (esEmulador()) {
            return@Interceptor chain.proceed(original)
        }

        val usbRequest = original.newBuilder()
            .url(original.url.newBuilder().host(USB_REVERSE_HOST).build())
            .build()

        try {
            chain.proceed(usbRequest)
        } catch (e: IOException) {
            val wifiRequest = original.newBuilder()
                .url(original.url.newBuilder().host(WIFI_PC_HOST).build())
                .build()
            chain.proceed(wifiRequest)
        }
    }

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(hostRouterInterceptor)
        .addInterceptor(loggingInterceptor)
        .connectTimeout(5, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .writeTimeout(15, TimeUnit.SECONDS)
        .build()

    val apiService: TeqRutaApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(TeqRutaApiService::class.java)
    }
}
