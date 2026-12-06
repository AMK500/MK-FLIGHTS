package com.mkflights.ticket

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.content.FileProvider
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import org.json.JSONObject
import java.io.BufferedInputStream
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import kotlin.concurrent.thread

object AppUpdater {

    private const val GITHUB_OWNER = "AMK500"
    private const val GITHUB_REPO = "MK-FLIGHTS"
    private const val LATEST_RELEASE_API =
        "https://api.github.com/repos/$GITHUB_OWNER/$GITHUB_REPO/releases/latest"

    private val mainHandler = Handler(Looper.getMainLooper())

    data class ReleaseInfo(
        val versionName: String,
        val releaseNotes: String,
        val apkDownloadUrl: String
    )

    fun checkForUpdates(activity: Activity, silentIfUpToDate: Boolean) {
        thread {
            try {
                val url = URL(LATEST_RELEASE_API)
                val conn = (url.openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    setRequestProperty("Accept", "application/vnd.github+json")
                    setRequestProperty("User-Agent", "MKFlights-Android-App")
                    connectTimeout = 8000
                    readTimeout = 8000
                }

                val code = conn.responseCode
                if (code != 200) {
                    if (!silentIfUpToDate) {
                        mainHandler.post {
                            Toast.makeText(
                                activity,
                                "لا توجد تحديثات منشورة حالياً (كود $code)",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                    return@thread
                }

                val jsonText = conn.inputStream.bufferedReader().use { it.readText() }
                val json = JSONObject(jsonText)
                val tag = json.optString("tag_name", "").removePrefix("v").trim()
                val notes = json.optString("body", "تحديث جديد متاح لتطبيق MK Flights.")
                val assets = json.optJSONArray("assets")

                var apkUrl = ""
                if (assets != null) {
                    for (i in 0 until assets.length()) {
                        val asset = assets.getJSONObject(i)
                        val name = asset.optString("name", "")
                        if (name.endsWith(".apk", ignoreCase = true)) {
                            apkUrl = asset.optString("browser_download_url", "")
                            break
                        }
                    }
                }

                if (tag.isNotEmpty() && apkUrl.isNotEmpty() && isNewerVersion(tag, BuildConfig.VERSION_NAME)) {
                    val info = ReleaseInfo(tag, notes, apkUrl)
                    mainHandler.post {
                        if (!activity.isFinishing && !activity.isDestroyed) {
                            showUpdateDialog(activity, info)
                        }
                    }
                } else if (!silentIfUpToDate) {
                    mainHandler.post {
                        Toast.makeText(
                            activity,
                            "أنت تستخدم أحدث إصدار (${BuildConfig.VERSION_NAME})",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            } catch (e: Exception) {
                if (!silentIfUpToDate) {
                    mainHandler.post {
                        Toast.makeText(
                            activity,
                            "تعذر التحقق من التحديثات: ${e.localizedMessage}",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }
        }
    }

    private fun isNewerVersion(remote: String, local: String): Boolean {
        val rParts = remote.split(".").map { it.filter(Char::isDigit).toIntOrNull() ?: 0 }
        val lParts = local.split(".").map { it.filter(Char::isDigit).toIntOrNull() ?: 0 }
        val maxLen = maxOf(rParts.size, lParts.size)
        for (i in 0 until maxLen) {
            val r = rParts.getOrElse(i) { 0 }
            val l = lParts.getOrElse(i) { 0 }
            if (r > l) return true
            if (r < l) return false
        }
        return false
    }

    private fun showUpdateDialog(activity: Activity, info: ReleaseInfo) {
        MaterialAlertDialogBuilder(activity)
            .setTitle("تحديث جديد متاح (v${info.versionName})")
            .setMessage(info.releaseNotes.ifBlank { "يتوفر إصدار جديد من تطبيق MK Flights." })
            .setPositiveButton("تحميل وتثبيت") { _, _ ->
                downloadAndInstallApk(activity, info)
            }
            .setNegativeButton("لاحقاً", null)
            .show()
    }

    private fun downloadAndInstallApk(activity: Activity, info: ReleaseInfo) {
        val view = LayoutInflater.from(activity).inflate(R.layout.dialog_download_progress, null)
        val progressBar = view.findViewById<ProgressBar>(R.id.progressDownload)
        val statusText = view.findViewById<TextView>(R.id.tvDownloadStatus)

        val dialog: AlertDialog = MaterialAlertDialogBuilder(activity)
            .setTitle("جاري تحميل التحديث...")
            .setView(view)
            .setCancelable(false)
            .create()
        dialog.show()

        thread {
            try {
                val url = URL(info.apkDownloadUrl)
                val conn = (url.openConnection() as HttpURLConnection).apply {
                    instanceFollowRedirects = true
                    connectTimeout = 15000
                    readTimeout = 30000
                }
                val totalSize = conn.contentLength
                val outFile = File(activity.cacheDir, "MKFlights-update-${info.versionName}.apk")

                BufferedInputStream(conn.inputStream).use { input ->
                    FileOutputStream(outFile).use { output ->
                        val buffer = ByteArray(8192)
                        var downloaded = 0L
                        var read: Int
                        while (input.read(buffer).also { read = it } != -1) {
                            output.write(buffer, 0, read)
                            downloaded += read
                            if (totalSize > 0) {
                                val pct = ((downloaded * 100) / totalSize).toInt()
                                mainHandler.post {
                                    progressBar.progress = pct
                                    statusText.text = "$pct%"
                                }
                            }
                        }
                    }
                }

                mainHandler.post {
                    dialog.dismiss()
                    installApk(activity, outFile)
                }
            } catch (e: Exception) {
                mainHandler.post {
                    dialog.dismiss()
                    Toast.makeText(
                        activity,
                        "فشل تحميل التحديث: ${e.localizedMessage}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }

    private fun installApk(activity: Activity, apkFile: File) {
        val uri: Uri = FileProvider.getUriForFile(
            activity,
            "${activity.packageName}.fileprovider",
            apkFile
        )
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        activity.startActivity(intent)
    }
}
