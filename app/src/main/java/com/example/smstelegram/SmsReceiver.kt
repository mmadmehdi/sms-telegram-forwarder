package com.example.smstelegram

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Telephony
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class SmsReceiver : BroadcastReceiver() {
    override fun onReceive(ctx: Context, intent: Intent) {
        if (intent.action != Telephony.Sms.Intents.SMS_RECEIVED_ACTION) return
        val messages = Telephony.Sms.Intents.getMessagesFromIntent(intent) ?: return
        val body = StringBuilder()
        var sender = ""
        var timestamp = 0L
        for (msg in messages) {
            if (sender.isEmpty()) sender = msg.originatingAddress ?: "unknown"
            body.append(msg.messageBody ?: "")
            if (timestamp == 0L) timestamp = msg.timestampMillis
        }
        val timeStr = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US)
            .format(Date(timestamp))
        val text = buildString {
            append("<b>📩 SMS</b>\n")
            append("از: <code>").append(sender).append("</code>\n")
            append("زمان: ").append(timeStr).append("\n")
            append("متن:\n")
            append(body.toString())
        }
        TelegramSender.send(ctx, text)
    }
}
