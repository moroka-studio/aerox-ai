package com.moroka.aeroxai

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.core.content.FileProvider
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.Executors

class UpdateChecker(private val activity: Activity) {
    private val worker = Executors.newSingleThreadExecutor()
    private val manifestUrl = "https://moroka-studio.github.io/updates/manifest.json"

    fun check() {
        worker.execute {
            try {
                val connection = URL("$manifestUrl?t=${System.currentTimeMillis()}").openConnection() as HttpURLConnection
                connection.connectTimeout = 10000
                connection.readTimeout = 10000
                connection.useCaches = false
                connection.setRequestProperty("Cache-Control", "no-cache")
                connection.setRequestProperty("Accept", "application/json")
                val json = connection.inputStream.bufferedReader().use { it.readText() }
                connection.disconnect()

                val app = JSONObject(json).getJSONObject("apps").optJSONObject(activity.packageName)
                    ?: return@execute
                val latestCode = app.optLong("versionCode", 0L)
                val latestName = app.optString("versionName", "новая версия")
                val currentCode = if (Build.VERSION.SDK_INT >= 28) {
                    activity.packageManager.getPackageInfo(activity.packageName, 0).longVersionCode
                } else {
                    @Suppress("DEPRECATION")
                    activity.packageManager.getPackageInfo(activity.packageName, 0).versionCode.toLong()
                }

                if (latestCode > currentCode && !activity.isFinishing) {
                    val notes = app.optString("releaseNotes", "Исправления и улучшения.")
                    val downloadUrl = app.optString("downloadUrl")
                    activity.runOnUiThread {
                        val dialog = AlertDialog.Builder(activity)
                            .setTitle("Доступно обновление")
                            .setMessage("$latestName\n\n$notes\n\nУстановщик Android попросит подтвердить установку.")
                        if (downloadUrl.startsWith("https://")) {
                            dialog.setNegativeButton("Позже", null)
                            dialog.setPositiveButton("Обновить") { _, _ -> downloadAndInstall(downloadUrl) }
                        } else {
                            dialog.setPositiveButton("Понятно", null)
                        }
                        dialog.show()
                    }
                }
            } catch (_: Exception) {
                // Offline or manifest temporarily unavailable: keep the app usable.
            }
        }
    }

    private fun downloadAndInstall(downloadUrl: String) {
        Toast.makeText(activity, "Загрузка обновления…", Toast.LENGTH_LONG).show()
        worker.execute {
            try {
                val connection = URL(downloadUrl).openConnection() as HttpURLConnection
                connection.connectTimeout = 15000
                connection.readTimeout = 30000
                connection.instanceFollowRedirects = true
                if (connection.responseCode !in 200..299) error("HTTP ${connection.responseCode}")

                val directory = File(activity.filesDir, "updates").apply { mkdirs() }
                val apk = File(directory, "update.apk")
                connection.inputStream.use { input -> apk.outputStream().use { output -> input.copyTo(output) } }
                connection.disconnect()

                activity.runOnUiThread { install(apk) }
            } catch (error: Exception) {
                activity.runOnUiThread {
                    Toast.makeText(activity, "Не удалось загрузить обновление: ${error.message}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun install(apk: File) {
        try {
            if (Build.VERSION.SDK_INT >= 26 && !activity.packageManager.canRequestPackageInstalls()) {
                val settings = Intent(
                    Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                    Uri.parse("package:${activity.packageName}")
                )
                activity.startActivity(settings)
                Toast.makeText(activity, "Разреши установку для этого приложения и запусти проверку обновлений ещё раз.", Toast.LENGTH_LONG).show()
                return
            }

            val uri = FileProvider.getUriForFile(
                activity,
                "${activity.packageName}.fileprovider",
                apk
            )
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            activity.startActivity(intent)
        } catch (error: Exception) {
            Toast.makeText(activity, "Не удалось открыть установщик: ${error.message}", Toast.LENGTH_LONG).show()
        }
    }
}
