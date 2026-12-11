package com.tungsten.fcl.kcl

import android.content.Intent
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.content.pm.Signature
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.core.content.FileProvider
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import com.tungsten.fcl.BuildConfig
import com.tungsten.fcl.R
import com.tungsten.fclcore.util.Logging
import com.tungsten.fcllibrary.component.FCLActivity
import com.tungsten.fcllibrary.component.dialog.FCLAlertDialog
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URI
import java.net.URL
import java.security.MessageDigest
import java.util.Base64
import java.util.WeakHashMap
import java.util.logging.Level
import kotlin.coroutines.coroutineContext

object KclUpdates {
    private const val KEY = "MIIBojANBgkqhkiG9w0BAQEFAAOCAY8AMIIBigKCAYEAtxzy7VtvqF7DHwP5c3Fo6ZolN7dnLuFC9JylVk5TTW5a6mU6oOgni3kbij95002/iIMmchjaXhePhHJlA56c8D4TGxiar3XgqjoBIsHPeetAHAfodV7OMbQtBWiwEBWNZfjwWl3tQ86ZvEa4WlpNU0kQ4QTEpMOJ+hrVIJq8LtqLLsgNEDVG8uHbXRodaQ9pAd7x/zY6WhIXqa+RO8Hf2cvzc4W12Hgbl5N7dSo+UZ4/JwPM3TBTl/rvR41TMtZjzFFWFeNIVnzT1lO0DSk7TkebRx8QSSblHnqkU7pEffrkHrvN3gMd6cMyiBB+ddf3u826J7pwJ0CtnluUlmd2vu565R9AfX5+97dYoV+RKG6sAS/rHHao08G23x5hZhgkpkWND3/tg8dmMM8hIgQ6kRJGh+h/vVZc1P6zV6hlvY9SSt2NB3+hZYnA72uaA0XeQaRZfTgWpm+H4wi4+L7RmYfr/MB572dFlbosMAUJxhEapTnswPSEKVr16QMcC8xZAgMBAAE="
    private const val FEED = "update.json"
    private const val MAX_JSON_BYTES = 64 * 1024
    private const val MAX_APK_BYTES = 768L * 1024 * 1024
    private val busy = WeakHashMap<FCLActivity, Unit>()

    private data class Release(val version: String, val code: Int, val apk: String, val size: Long, val sha256: String, val notes: String)

    @JvmStatic
    fun check(activity: FCLActivity, showNotes: Boolean) {
        onWorker(activity, R.string.kcl_update_checking, { fetchRelease() }) { release ->
            val hasUpdate = release.code > BuildConfig.VERSION_CODE
            if (!hasUpdate && !showNotes) {
                message(activity, activity.getString(R.string.kcl_update_current, BuildConfig.VERSION_NAME))
            } else {
                val dialog = FCLAlertDialog.Builder(activity)
                    .setTitle(activity.getString(if (hasUpdate) R.string.kcl_update_available else R.string.settings_launcher_update_changelog))
                    .setMessage(listOf("KCL Android " + release.version, release.notes).filter { it.isNotBlank() }.joinToString("\n\n"))
                if (hasUpdate) dialog.setPositiveButton(activity.getString(R.string.kcl_update_download)) { download(activity, release) }
                    .setNegativeButton(null)
                else dialog.setPositiveButton(null)
                dialog.create().show()
            }
        }
    }

    private fun fetchRelease(): Release {
        val data = readJson(downloadUrl(FEED))
        val payload = Base64.getDecoder().decode(data.getString("payload"))
        val signature = Base64.getDecoder().decode(data.getString("signature"))
        if (!KclFeedTrust.verify(payload, signature, KEY)) throw IOException("Invalid KCL update signature")
        val body = JSONObject(payload.toString(Charsets.UTF_8))
        if (body.getInt("schema") != 1 || body.getString("platform") != "android-arm64") throw IOException("Unsupported KCL update")
        val version = body.getString("version")
        val apk = KclFeedTrust.apkName(version)
        val code = body.getInt("versionCode")
        val size = body.getLong("size")
        val sha = body.getString("sha256")
        if (apk != body.getString("apk") || code < 1 || size !in 1..MAX_APK_BYTES ||
            !sha.matches(Regex("[a-f0-9]{64}"))) throw IOException("Invalid KCL update metadata")
        return Release(version, code, apk, size, sha, body.optString("notes").take(4000))
    }

    private fun download(activity: FCLActivity, release: Release) {
        if (release.code <= BuildConfig.VERSION_CODE) return
        if (!activity.packageManager.canRequestPackageInstalls()) {
            val settings = Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:" + activity.packageName))
            FCLAlertDialog.Builder(activity).setMessage(activity.getString(R.string.kcl_update_install_permission))
                .setPositiveButton {
                    try {
                        activity.startActivity(settings)
                    } catch (_: android.content.ActivityNotFoundException) {
                        message(activity, activity.getString(R.string.kcl_update_install_permission))
                    }
                }.setNegativeButton(null).create().show()
            return
        }
        onWorker(activity, R.string.kcl_update_downloading, { fetchApk(activity, release) }) {
            val uri = FileProvider.getUriForFile(activity, activity.packageName + ".provider", it)
            val installer = Intent(Intent.ACTION_VIEW).setDataAndType(uri, "application/vnd.android.package-archive")
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            try {
                activity.startActivity(installer)
            } catch (_: android.content.ActivityNotFoundException) {
                message(activity, activity.getString(R.string.kcl_update_failed))
            }
        }
    }

    private suspend fun fetchApk(activity: FCLActivity, release: Release): File {
        val directory = File(activity.cacheDir, "kcl-updates").apply { mkdirs() }
        val target = File(directory, release.apk)
        // The result is never exposed to the installer until hash and package checks pass.
        if (target.isFile && target.length() == release.size && sha256(target) == release.sha256) {
            verifyPackage(activity, target, release)
            return target
        }
        val temp = File.createTempFile("kcl-", ".part", directory)
        try {
            val connection = connect(downloadUrl(release.apk))
            val hash = MessageDigest.getInstance("SHA-256")
            try {
                val declared = connection.contentLengthLong
                if (declared != -1L && declared != release.size) throw IOException("APK size mismatch")
                var downloaded = 0L
                connection.inputStream.use { input ->
                    temp.outputStream().use { output ->
                        val buffer = ByteArray(128 * 1024)
                        while (true) {
                            coroutineContext.ensureActive()
                            val n = input.read(buffer)
                            if (n < 0) break
                            downloaded += n
                            if (downloaded > release.size) throw IOException("APK exceeds declared size")
                            hash.update(buffer, 0, n)
                            output.write(buffer, 0, n)
                        }
                    }
                }
                if (downloaded != release.size || hex(hash.digest()) != release.sha256) throw IOException("APK hash mismatch")
            } finally {
                connection.disconnect()
            }
            if (!temp.renameTo(target)) throw IOException("Could not move verified APK into cache")
            try {
                verifyPackage(activity, target, release)
            } catch (e: Exception) {
                target.delete()
                throw e
            }
            directory.listFiles()?.filter { it != target && it.extension == "apk" }?.forEach { it.delete() }
            return target
        } finally {
            temp.delete()
        }
    }

    @Suppress("DEPRECATION")
    private fun verifyPackage(activity: FCLActivity, file: File, release: Release) {
        val manager = activity.packageManager
        val flags = if (Build.VERSION.SDK_INT >= 28) PackageManager.GET_SIGNING_CERTIFICATES else PackageManager.GET_SIGNATURES
        fun signatures(info: PackageInfo): Set<Signature> =
            (if (Build.VERSION.SDK_INT >= 28) info.signingInfo?.apkContentsSigners else info.signatures)
                ?.toSet().orEmpty()
        val current = manager.getPackageInfo(activity.packageName, flags)
        val next = manager.getPackageArchiveInfo(file.absolutePath, flags) ?: throw IOException("Unreadable APK")
        val code = if (Build.VERSION.SDK_INT >= 28) next.longVersionCode else next.versionCode.toLong()
        if (next.packageName != activity.packageName || code != release.code.toLong()
            || next.versionName != release.version || signatures(current).isEmpty() ||
            signatures(current) != signatures(next)) throw IOException("Unexpected APK identity or signer")
    }

    private fun downloadUrl(name: String): URL {
        val api = URL("http", KclFeedTrust.HOST, KclFeedTrust.PORT, "/api/fs/get")
        val reply = readJson(api, JSONObject().put("path", KclFeedTrust.FOLDER + name).toString())
        if (reply.getInt("code") != 200) throw IOException("NAS file unavailable")
        val uri = URI(reply.getJSONObject("data").getString("raw_url"))
        if (!KclFeedTrust.isDownloadUri(uri, name)) throw IOException("Unexpected NAS download URL")
        return uri.toURL()
    }

    private fun connect(url: URL, body: String? = null): HttpURLConnection {
        val conn = url.openConnection() as HttpURLConnection
        try {
            conn.connectTimeout = 12000
            conn.readTimeout = 20000
            conn.instanceFollowRedirects = false
            conn.useCaches = false
            conn.setRequestProperty("Cache-Control", "no-cache")
            conn.setRequestProperty("Accept-Encoding", "identity")
            if (body != null) {
                val bytes = body.toByteArray(Charsets.UTF_8)
                conn.requestMethod = "POST"
                conn.doOutput = true
                conn.setRequestProperty("Content-Type", "application/json; charset=utf-8")
                conn.setFixedLengthStreamingMode(bytes.size)
                conn.outputStream.use { it.write(bytes) }
            }
            if (conn.responseCode != 200) throw IOException("NAS request failed (" + conn.responseCode + ")")
            return conn
        } catch (e: Exception) {
            conn.disconnect()
            throw e
        }
    }

    private fun readJson(url: URL, body: String? = null): JSONObject {
        val conn = connect(url, body)
        try {
            val result = ByteArrayOutputStream()
            conn.inputStream.use { input ->
                val buf = ByteArray(4096)
                while (true) {
                    val count = input.read(buf)
                    if (count < 0) break
                    if (result.size() + count > MAX_JSON_BYTES) throw IOException("NAS response too large")
                    result.write(buf, 0, count)
                }
            }
            return JSONObject(result.toString("UTF-8"))
        } finally {
            conn.disconnect()
        }
    }

    private fun sha256(file: File): String = file.inputStream().use { input ->
        val hash = MessageDigest.getInstance("SHA-256")
        val bytes = ByteArray(128 * 1024)
        while (true) {
            val n = input.read(bytes)
            if (n < 0) break
            hash.update(bytes, 0, n)
        }
        hex(hash.digest())
    }

    private fun hex(data: ByteArray): String = data.joinToString("") { "%02x".format(it.toInt() and 0xff) }

    private fun <T> onWorker(activity: FCLActivity, status: Int, work: suspend () -> T, done: (T) -> Unit) {
        if (busy.put(activity, Unit) != null) return
        Toast.makeText(activity, status, Toast.LENGTH_SHORT).show()
        activity.lifecycleScope.launch {
            try {
                val value = withContext(Dispatchers.IO) { work() }
                if (!activity.isFinishing && activity.lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)) done(value)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Logging.LOG.log(Level.WARNING, "KCL update: " + e.javaClass.simpleName)
                if (!activity.isFinishing && activity.lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)) {
                    message(activity, activity.getString(R.string.kcl_update_failed))
                }
            } finally {
                busy.remove(activity)
            }
        }
    }

    private fun message(activity: FCLActivity, text: String) {
        FCLAlertDialog.Builder(activity).setMessage(text).setPositiveButton(null).create().show()
    }
}
