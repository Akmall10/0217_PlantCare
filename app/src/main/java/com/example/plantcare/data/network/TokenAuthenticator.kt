package com.example.plantcare.data.network

import android.content.Context
import okhttp3.Authenticator
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

class TokenAuthenticator(private val context: Context) : Authenticator {
    private val tokenManager = TokenManager(context)

    override fun authenticate(route: Route?, response: Response): Request? {
        val refreshToken = tokenManager.getRefreshToken() ?: return null

        // Prevent infinite loops if refresh request itself fails with 401
        if (response.request.url.encodedPath.contains("/api/auth/refresh")) {
            tokenManager.clear()
            return null
        }

        try {
            // Synchronous call to refresh token endpoint
            val url = URL("http://10.0.2.2:5000/api/auth/refresh")
            val conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                setRequestProperty("Content-Type", "application/json")
                doOutput = true
                outputStream.write("{\"refreshToken\":\"$refreshToken\"}".toByteArray())
                outputStream.flush()
            }

            if (conn.responseCode == 200) {
                val responseBody = conn.inputStream.bufferedReader().readText()
                val json = JSONObject(responseBody)
                if (json.optBoolean("success")) {
                    val dataObj = json.optJSONObject("data")
                    val newAccessToken = dataObj?.optString("accessToken")
                    if (!newAccessToken.isNullOrEmpty()) {
                        tokenManager.saveAccessToken(newAccessToken)
                        return response.request.newBuilder()
                            .header("Authorization", "Bearer $newAccessToken")
                            .build()
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        // If refresh fails, clear tokens
        tokenManager.clear()
        return null
    }
}
