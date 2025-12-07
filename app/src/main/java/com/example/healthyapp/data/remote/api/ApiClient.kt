package com.example.healthyapp.data.remote.api

import android.content.Context
import com.example.healthyapp.util.TokenStore
import okhttp3.Authenticator
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Route
import okhttp3.logging.HttpLoggingInterceptor
import org.json.JSONObject
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody

object ApiClient {
    private const val BASE_URL = "http://10.0.2.2:8000/"

    private lateinit var appContext: Context
    @Volatile
    lateinit var api: ApiService
        private set

    fun init(context: Context) {
        appContext = context.applicationContext

        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

        // Interceptor que agrega Authorization: Bearer <access> excepto en /auth/login/ y /auth/refresh/
        val authInterceptor = Interceptor { chain ->
            val original = chain.request()
            val path = original.url.encodedPath
            val builder = original.newBuilder()

            if (!isAuthPath(path)) {
                val token = TokenStore.getAccess(appContext)
                if (!token.isNullOrBlank()) {
                    builder.header("Authorization", "Bearer $token")
                }
            }

            chain.proceed(builder.build())
        }

        // Authenticator que ante 401 intenta refrescar el access token una sola vez y reintenta
        val tokenRefresher = Authenticator { _: Route?, response ->
            // Evitar bucles: no intentar si es llamada de auth o si ya reintentamos
            if (isAuthPath(response.request.url.encodedPath) || responseCount(response) >= 2) {
                return@Authenticator null
            }

            val refresh = TokenStore.getRefresh(appContext)
            if (refresh.isNullOrBlank()) return@Authenticator null

            try {
                val newAccess = refreshAccessBlocking(refresh) ?: return@Authenticator null
                TokenStore.updateAccess(appContext, newAccess)

                // Reintenta la request original con nuevo access
                return@Authenticator response.request.newBuilder()
                    .header("Authorization", "Bearer $newAccess")
                    .build()
            } catch (_: Exception) {
                null
            }
        }

        val http = OkHttpClient.Builder()
            .addInterceptor(logging)
            .addInterceptor(authInterceptor)
            .authenticator(tokenRefresher)
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .build()

        val retrofit = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(http)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        api = retrofit.create(ApiService::class.java)
    }

    private fun isAuthPath(path: String): Boolean {
        // path incluye prefijo "/" (p. ej., "/auth/login/")
        return path.endsWith("/auth/login/") || path.endsWith("/auth/refresh/")
    }

    private fun responseCount(response: okhttp3.Response): Int {
        var count = 1
        var prior = response.priorResponse
        while (prior != null) {
            count++
            prior = prior.priorResponse
        }
        return count
    }

    // Llama a /auth/refresh/ de forma bloqueante usando un cliente sin authenticator
    private fun refreshAccessBlocking(refresh: String): String? {
        val client = OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .build()

        val json = JSONObject().put("refresh", refresh).toString()
        val mediaType = "application/json; charset=utf-8".toMediaType()
        val body: RequestBody = json.toRequestBody(mediaType)

        val req: Request = Request.Builder()
            .url(BASE_URL + "auth/refresh/")
            .post(body)
            .build()

        client.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) return null
            val str = resp.body?.string() ?: return null
            val obj = JSONObject(str)
            return if (obj.has("access")) obj.getString("access") else null
        }
    }
}
