package com.myownapp.notifier

import android.app.Notification
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.util.Log
import org.json.JSONObject
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import kotlin.concurrent.thread

class NotificationListener : NotificationListenerService() {

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        sbn?.let {
            val packageName = it.packageName

            // Sadece Çağrı (Dialer) ve Mesajlar (SMS) uygulamalarına izin ver
            val allowedPackages = listOf(
                "com.google.android.dialer",
                "com.google.android.apps.messaging"
            )

            if (packageName in allowedPackages) {
                val extras = it.notification.extras
                
                // Bildirimi gönderen - String yerine CharSequence ile alınmalı (Spannable text hatasını önler)
                val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString() ?: "Numara Okunamadı"
                
                // Bildirim içeriği - EXTRA_TEXT desteklemeyen cihazlar için alternatifleri de okuyalım
                val text = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString() 
                    ?: extras.getCharSequence(Notification.EXTRA_BIG_TEXT)?.toString() 
                    ?: it.notification.tickerText?.toString() 
                    ?: ""

                // KESİN FİLTRE: Sadece "Mesajlar arka planda çalışıyor" uyarısını atla. Diğer BÜTÜN SMS ve Çağrıları geçir!
                val textLower = text.lowercase()
                if (textLower.contains("arka planda çalışıyor") || title.lowercase().contains("arka planda çalışıyor")) {
                    return
                }

                // Grup özetlerini (Group Summary) engelle ki arka arkaya 5 mesaj gelince 1 tane de "5 Yeni Mesaj" diyen özet bildirimi gelmesin.
                val isGroupSummary = (it.notification.flags and Notification.FLAG_GROUP_SUMMARY) != 0
                if (isGroupSummary) {
                    return
                }

                // Boş bildirimleri engelle
                if (text.isBlank() && title == "Numara Okunamadı") {
                    return
                }

                // Web arayüzünde isimlendirmeyi düzelt
                val readableAppName = if (packageName == "com.google.android.dialer") "Çağrı" else "SMS"

                sendToServer(readableAppName, title, text)
            }
        }
    }

    private fun sendToServer(appName: String, title: String, text: String) {
        // Ağ işlemlerini arka planda yapmalıyız
        thread {
            try {
                // Sizin belirttiğiniz LAN IP adresiniz
                val url = URL("http://192.168.1.101:3000/api/notify")
                val conn = url.openConnection() as HttpURLConnection
                conn.requestMethod = "POST"
                conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8")
                conn.doOutput = true

                // JSON verisini hazırla
                val jsonParam = JSONObject()
                jsonParam.put("token", "benim-gizli-sifrem-123")
                jsonParam.put("type", appName)
                jsonParam.put("sender", title)
                jsonParam.put("message", text)

                // İsteği gönder
                val os = OutputStreamWriter(conn.outputStream)
                os.write(jsonParam.toString())
                os.flush()
                os.close()

                // Sunucu cevabını bekle (200 OK)
                val responseCode = conn.responseCode
                Log.d("MyNotifier", "Sunucu cevabı: $responseCode")
                
            } catch (e: Exception) {
                e.printStackTrace()
                Log.e("MyNotifier", "Sunucuya bağlanılamadı: ${e.message}")
            }
        }
    }
}