package com.daniel.flighttracker.data

import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.IOException
import java.util.concurrent.TimeUnit

/**
 * One shared HTTP client for the whole app, so connections and threads are
 * reused instead of every service keeping its own pool.
 */
object Http {
    val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .build()

    /** Runs [request] and returns the body text. The response is always closed. */
    fun getString(request: Request, service: String): String =
        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                throw HttpStatusException(response.code, "$service HTTP ${response.code}")
            }
            response.body?.string() ?: throw IOException("$service sent an empty response")
        }
}
