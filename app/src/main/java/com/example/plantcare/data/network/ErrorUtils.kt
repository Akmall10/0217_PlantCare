package com.example.plantcare.data.network

import com.example.plantcare.data.model.ApiResponse
import org.json.JSONObject
import retrofit2.Response
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

object ErrorUtils {
    fun parseErrorMessage(response: Response<*>?, exception: Throwable? = null): String {
        if (exception != null) {
            return when (exception) {
                is UnknownHostException,
                is SocketTimeoutException,
                is ConnectException -> "Tidak dapat terhubung ke server. Periksa koneksi internet Anda."
                else -> exception.localizedMessage ?: "Terjadi kesalahan jaringan. Periksa koneksi internet Anda."
            }
        }
        if (response != null) {
            try {
                val errorString = response.errorBody()?.string()
                if (!errorString.isNullOrEmpty()) {
                    val json = JSONObject(errorString)
                    val msg = json.optString("message")
                    if (!msg.isNullOrEmpty()) {
                        return msg
                    }
                }
            } catch (_: Exception) {}
            val bodyMsg = response.body()?.let {
                if (it is ApiResponse<*>) it.message else null
            }
            if (!bodyMsg.isNullOrEmpty()) return bodyMsg
            return if (response.message().isNotEmpty()) response.message() else "Permintaan gagal (Status: ${response.code()})"
        }
        return "Terjadi kesalahan pada sistem"
    }
}
