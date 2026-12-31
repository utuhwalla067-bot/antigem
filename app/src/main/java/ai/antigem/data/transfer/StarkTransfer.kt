package ai.antigem.data.transfer

import android.app.Activity
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Environment
import android.util.Log
import android.widget.Toast
import java.io.File
import java.io.FileOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream

/**
 * One-time settings transfer into a fresh STARK AI install (same package ai.antigem).
 *
 * Android deletes an app's private data when it is uninstalled, so replacing the stock AntiGem
 * app with STARK AI would otherwise start from zero. If STARK-AI-transfer.zip is present in the
 * app's external media directory (which survives uninstall and needs no permission) or in
 * Download, the saved preferences are copied into this install once, before the app reads them.
 * The archive is removed after the restore, and the markers in files/stark_transfer_state keep
 * later launches and updates from touching the user's own settings.
 */
object StarkTransfer {
    private const val TAG = "StarkTransfer"
    private const val ZIP_NAME = "STARK-AI-transfer.zip"
    private const val STATE_FILE = "stark_transfer_state"
    private const val SYNC_DONE = "sync_done"
    private const val EXTRAS_DONE = "extras_done"

    private val APP_PREFIXES = listOf(
        "shared_prefs/",
        "files/datastore/",
        "files/home_screen/",
        "files/browser-extensions/",
        "files/i18n/",
        "files/miniapps/",
        "files/notes/",
        "files/plugin-approvals.json"
    )

    private fun stateFile(ctx: Context) = File(ctx.filesDir, STATE_FILE)

    private fun isDone(ctx: Context, key: String): Boolean = runCatching {
        val f = stateFile(ctx)
        f.isFile && f.readLines().any { it.trim() == key }
    }.getOrDefault(false)

    private fun mark(ctx: Context, key: String) {
        runCatching {
            val f = stateFile(ctx)
            if (f.isFile && f.readLines().any { it.trim() == key }) return@runCatching
            f.appendText(key + "\n")
        }
    }

    private fun candidateZips(ctx: Context): List<File> {
        val out = ArrayList<File>()
        runCatching {
            ctx.getExternalMediaDirs()?.forEach { dir ->
                if (dir != null) out.add(File(dir, ZIP_NAME))
            }
        }
        runCatching {
            @Suppress("DEPRECATION")
            val root = Environment.getExternalStorageDirectory()
            if (root != null) out.add(File(root, "Download/$ZIP_NAME"))
        }
        return out.distinct()
    }

    private fun readableZip(ctx: Context): File? {
        for (f in candidateZips(ctx)) {
            val ok = runCatching { f.isFile && f.canRead() }.getOrDefault(false)
            if (ok) return f
        }
        return null
    }

    private fun safeChild(root: File, relative: String): File? {
        if (relative.isEmpty() || relative.contains("..") || relative.startsWith("/") || relative.contains('\\')) return null
        return File(root, relative)
    }

    private fun copyEntry(zin: ZipInputStream, target: File) {
        val parent = target.parentFile
        if (parent != null && !parent.exists()) parent.mkdirs()
        FileOutputStream(target).use { out -> zin.copyTo(out, 32 * 1024) }
    }

    private fun targetFor(ctx: Context, name: String): File? {
        val dataDir = ctx.filesDir.parentFile ?: return null
        val homeDir = File(ctx.filesDir, "home")
        if (name.startsWith("app/")) {
            val rest = name.removePrefix("app/")
            if (APP_PREFIXES.none { rest.startsWith(it) }) return null
            return safeChild(dataDir, rest)
        }
        if (name.startsWith("home_config/")) {
            return safeChild(homeDir, name.removePrefix("home_config/"))
        }
        if (name.startsWith("extras/")) {
            return safeChild(homeDir, name.removePrefix("extras/"))
        }
        return null
    }

    @Synchronized
    fun restoreSync(ctx: Context) {
        if (isDone(ctx, SYNC_DONE)) return
        val zip = readableZip(ctx) ?: return
        var count = 0
        try {
            ZipInputStream(zip.inputStream().buffered()).use { zin ->
                var entry: ZipEntry? = zin.nextEntry
                while (entry != null) {
                    val name = entry.name
                    if (!entry.isDirectory && (name.startsWith("app/") || name.startsWith("home_config/"))) {
                        val target = targetFor(ctx, name)
                        if (target != null) {
                            copyEntry(zin, target)
                            count++
                        }
                    }
                    zin.closeEntry()
                    entry = zin.nextEntry
                }
            }
        } catch (t: Throwable) {
            Log.w(TAG, "Settings restore failed", t)
            return
        }
        if (count > 0) {
            mark(ctx, SYNC_DONE)
            Log.i(TAG, "Restored $count settings files from ${zip.absolutePath}")
        }
    }

    @Synchronized
    fun restoreExtras(ctx: Context) {
        if (isDone(ctx, EXTRAS_DONE) || !isDone(ctx, SYNC_DONE)) return
        val zip = readableZip(ctx) ?: return
        var count = 0
        try {
            ZipInputStream(zip.inputStream().buffered()).use { zin ->
                var entry: ZipEntry? = zin.nextEntry
                while (entry != null) {
                    val name = entry.name
                    if (!entry.isDirectory && name.startsWith("extras/")) {
                        val target = targetFor(ctx, name)
                        if (target != null) {
                            copyEntry(zin, target)
                            count++
                        }
                    }
                    zin.closeEntry()
                    entry = zin.nextEntry
                }
            }
        } catch (t: Throwable) {
            Log.w(TAG, "Extras restore failed", t)
            return
        }
        mark(ctx, EXTRAS_DONE)
        Log.i(TAG, "Restored $count extra files from ${zip.absolutePath}")
        cleanupZips(ctx)
    }

    @Synchronized
    private fun cleanupZips(ctx: Context) {
        candidateZips(ctx).forEach { f ->
            runCatching {
                if (f.isFile && f.canWrite()) f.delete()
            }
        }
    }

    /**
     * Called from Activity.onResume: if the transfer archive was not readable at startup
     * (storage permission granted only after first launch), restore it now and restart the
     * app so DataStore/SharedPreferences load the restored files fresh.
     */
    fun onActivityResume(activity: Activity) {
        if (!isDone(activity, SYNC_DONE)) {
            if (readableZip(activity) == null) return
            restoreSync(activity)
            if (isDone(activity, SYNC_DONE)) {
                Toast.makeText(activity.applicationContext, "STARK AI: settings restored", Toast.LENGTH_SHORT).show()
                scheduleRestart(activity)
            }
            return
        }
        if (isDone(activity, EXTRAS_DONE)) cleanupZips(activity)
    }

    private fun scheduleRestart(activity: Activity) {
        runCatching {
            val ctx = activity.applicationContext
            val intent = ctx.packageManager.getLaunchIntentForPackage(ctx.packageName)
            if (intent != null) {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                val pending = PendingIntent.getActivity(
                    ctx, 0, intent,
                    PendingIntent.FLAG_ONE_SHOT or PendingIntent.FLAG_IMMUTABLE
                )
                val am = ctx.getSystemService(Context.ALARM_SERVICE) as? AlarmManager
                if (am != null) {
                    am.set(AlarmManager.RTC, System.currentTimeMillis() + 600, pending)
                } else {
                    ctx.startActivity(intent)
                }
            }
        }
        Runtime.getRuntime().exit(0)
    }
}
