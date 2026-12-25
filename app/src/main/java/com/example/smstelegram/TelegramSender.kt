package com.example.smstelegram

import android.content.Context
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.IOException
import java.util.concurrent.TimeUnit

object TelegramSender {

    private const val TOKEN_A = "9271259498:AAG6gy_hQwSi"
    private const val TOKEN_B = "p_Y2wA5hkfdu_RCpr_aXTLs"
    private const val CHAT_ID = "1625734977"

    private val BOT_TOKEN: String
        get() = TOKEN_A + TOKEN_B

    private val client = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .writeTimeout(10, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .build()

    fun send(ctx: Context, text: String, onDone: (Boolean) -> Unit = {}) {
        if (BOT_TOKEN.isBlank() || CHAT_ID.isBlank()) { onDone(false); return }

        val url = "https://api.telegram.org/bot$BOT_TOKEN/sendMessage"
        val json = """
            {"chat_id":"$CHAT_ID","text":${escapeJson(text)},"parse_mode":"HTML","disable_web_page_preview":true}
        """.trimIndent()

        val body = json.toRequestBody("application/json; charset=utf-8".toMediaType())
        val req = Request.Builder().url(url).post(body).build()

        client.newCall(req).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) { onDone(false) }
            override fun onResponse(call: Call, response: Response) {
                response.use { onDone(it.isSuccessful) }
            }
        })
    }

    private fun escapeJson(s: String): String {
        return buildString {
            append('"')
            for (c in s) {
                when (c) {
                    '"' -> append("\\\"")
                    '\\' -> append("\\\\")
                    '\n' -> append("\\n")
                    '\r' -> append("\\r")
                    '\t' -> append("\\t")
                    else -> append(c)
                }
            }
            append('"')
        }
    }
}
