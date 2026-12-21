package com.aiyakuaile.clonespace.view.log

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.TextView
import androidx.core.content.FileProvider
import com.aiyakuaile.clonespace.R
import com.aiyakuaile.clonespace.databinding.ActivityLogBinding
import com.aiyakuaile.clonespace.engine.core.log.CloneLog
import com.aiyakuaile.clonespace.util.inflate
import com.aiyakuaile.clonespace.util.toast
import com.aiyakuaile.clonespace.view.base.BaseActivity
import java.io.File
import kotlin.concurrent.thread

/**
 * Per-clone log viewer: runtime logcat (filtered to the clone's guest
 * pids while running, last snapshot otherwise) plus the crash log
 * appended by the guest uncaught-exception handler.
 */
class LogActivity : BaseActivity() {

    private val viewBinding: ActivityLogBinding by inflate()

    private var userId: Int = 0
    private var packageName: String = ""
    private var appName: String = ""

    private enum class Filter { ALL, CRASH, ERROR }

    private var filter: Filter = Filter.ALL
    private var runtimeText: String = ""
    private var crashText: String = ""
    private var running: Boolean = false
    private var loading: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(viewBinding.root)
        userId = intent.getIntExtra(EXTRA_USER_ID, 0)
        packageName = intent.getStringExtra(EXTRA_PACKAGE) ?: ""
        appName = intent.getStringExtra(EXTRA_APP_NAME) ?: packageName
        initToolbar(viewBinding.toolbarLayout.toolbar, R.string.log_title, true)
        supportActionBar?.title = getString(R.string.log_title_of, appName)
        supportActionBar?.subtitle = getString(R.string.log_space, userId + 1)

        viewBinding.chipAll.setOnClickListener { setFilter(Filter.ALL) }
        viewBinding.chipCrash.setOnClickListener { setFilter(Filter.CRASH) }
        viewBinding.chipError.setOnClickListener { setFilter(Filter.ERROR) }
        viewBinding.btnRefresh.setOnClickListener { loadLogs() }
        viewBinding.btnCopy.setOnClickListener { copyLogs() }
        viewBinding.btnShare.setOnClickListener { shareLogs() }
        viewBinding.btnClear.setOnClickListener { clearLogs() }
        viewBinding.logSearch.addTextChangedListener(object : TextWatcher {
            // Searching must not yank the view to the bottom on each keystroke.
            override fun afterTextChanged(s: Editable?) = render(scrollToBottom = false)
            override fun beforeTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
            override fun onTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
        })
        filter = savedInstanceState?.getString(KEY_FILTER)
            ?.let { runCatching { Filter.valueOf(it) }.getOrNull() } ?: Filter.ALL
        setFilter(filter)
        loadLogs()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString(KEY_FILTER, filter.name)
    }

    private fun setFilter(newFilter: Filter) {
        filter = newFilter
        val chips = mapOf(
            Filter.ALL to viewBinding.chipAll,
            Filter.CRASH to viewBinding.chipCrash,
            Filter.ERROR to viewBinding.chipError
        )
        for ((f, chip) in chips) {
            val selected = f == filter
            chip.setBackgroundResource(if (selected) R.drawable.bg_segment_selected else 0)
            chip.setTextColor(getColor(if (selected) R.color.white else R.color.primary_text))
            chip.typeface = if (selected) android.graphics.Typeface.DEFAULT_BOLD
            else android.graphics.Typeface.DEFAULT
        }
        render()
    }

    private fun loadLogs() {
        if (loading) return
        loading = true
        viewBinding.logStatus.text = getString(R.string.log_loading)
        thread {
            val pids = CloneLog.getLivePids(userId, packageName)
            val isRunning = pids.isNotEmpty()
            var runtime: String
            if (isRunning) {
                val captured = captureLogcat(pids)
                if (captured.isNotBlank()) {
                    CloneLog.saveRuntimeSnapshot(userId, packageName, captured)
                    runtime = captured
                } else {
                    runtime = CloneLog.readFile(CloneLog.getRuntimeLogFile(userId, packageName))
                }
            } else {
                runtime = CloneLog.readFile(CloneLog.getRuntimeLogFile(userId, packageName))
            }
            val crash = CloneLog.readFile(CloneLog.getCrashLogFile(userId, packageName))
            runOnUiThread {
                loading = false
                if (isFinishing || isDestroyed) return@runOnUiThread
                running = isRunning
                runtimeText = runtime
                crashText = crash
                viewBinding.logStatus.text = getString(
                    if (running) R.string.log_status_running else R.string.log_status_stopped
                )
                render()
            }
        }
    }

    /**
     * Guest processes share the host UID, so the host may read their
     * logcat. Filter strictly by the clone's registered pids.
     */
    private fun captureLogcat(pids: List<Int>): String {
        return try {
            val process = Runtime.getRuntime().exec(
                arrayOf(
                    "logcat", "-d", "-v", "threadtime", "-t", "3000",
                    "--pid=" + pids.joinToString(",")
                )
            )
            val text = process.inputStream.bufferedReader().readText()
            process.waitFor()
            // Drop logcat's own header lines.
            text.lineSequence()
                .filterNot { it.startsWith("--------- beginning of") }
                .joinToString("\n")
        } catch (e: Exception) {
            ""
        }
    }

    private fun visibleText(): String {
        val base = when (filter) {
            Filter.ALL -> buildString {
                if (crashText.isNotBlank()) {
                    append(crashText)
                    if (!crashText.endsWith("\n")) append("\n")
                }
                append(runtimeText)
            }
            Filter.CRASH -> crashText
            Filter.ERROR -> (crashText + "\n" + runtimeText).lineSequence()
                .filter { isErrorLine(it) }
                .joinToString("\n")
        }
        val query = viewBinding.logSearch.text?.toString()?.trim().orEmpty()
        if (query.isEmpty()) return base
        return base.lineSequence()
            .filter { it.contains(query, ignoreCase = true) }
            .joinToString("\n")
    }

    private fun isErrorLine(line: String): Boolean {
        // threadtime: "MM-DD HH:MM:SS.mmm  pid  tid E Tag: ..."
        if (line.contains("==== CRASH")) return true
        val parts = line.trim().split(Regex("\\s+"), limit = 6)
        return parts.size >= 5 && (parts[4] == "E" || parts[4] == "F")
    }

    private fun render(scrollToBottom: Boolean = true) {
        val full = visibleText()
        // A 3000-line log in one TextView janks layout; show the newest
        // lines only. Copy/share still use the full text.
        val lines = full.lineSequence().toList()
        val text = if (lines.size > MAX_DISPLAY_LINES) {
            getString(R.string.log_truncated, lines.size - MAX_DISPLAY_LINES) +
                "\n" + lines.takeLast(MAX_DISPLAY_LINES).joinToString("\n")
        } else {
            full
        }
        viewBinding.logText.text = text
        viewBinding.logEmpty.visibility = if (full.isBlank()) View.VISIBLE else View.GONE
        if (scrollToBottom) {
            viewBinding.logScroll.post {
                viewBinding.logScroll.fullScroll(View.FOCUS_DOWN)
            }
        }
    }

    private fun copyLogs() {
        val text = visibleText()
        if (text.isBlank()) {
            toast(R.string.log_empty)
            return
        }
        val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        // Clipboard transactions fail silently on very large text; cap it.
        val capped = if (text.length > MAX_COPY_CHARS) {
            text.substring(text.length - MAX_COPY_CHARS)
        } else {
            text
        }
        clipboard.setPrimaryClip(ClipData.newPlainText(appName, capped))
        toast(R.string.log_copied)
    }

    private fun shareLogs() {
        if (crashText.isBlank() && runtimeText.isBlank()) {
            toast(R.string.log_empty)
            return
        }
        val text = buildString {
            appendLine("$appName ($packageName) space ${userId + 1}")
            appendLine("---- crash ----")
            appendLine(crashText)
            appendLine("---- runtime ----")
            append(runtimeText)
        }
        thread {
            try {
                val dir = File(cacheDir, "log_share").apply { mkdirs() }
                val file = File(dir, "${packageName}_space${userId + 1}_log.txt")
                file.writeText(text)
                val uri = FileProvider.getUriForFile(
                    this, "${applicationContext.packageName}.fileprovider", file
                )
                val intent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_STREAM, uri)
                    putExtra(Intent.EXTRA_SUBJECT, "$appName log")
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                runOnUiThread {
                    startActivity(Intent.createChooser(intent, getString(R.string.log_share)))
                }
            } catch (e: Exception) {
                runOnUiThread { toast(R.string.log_share_failed) }
            }
        }
    }

    private fun clearLogs() {
        if (crashText.isBlank() && runtimeText.isBlank()) {
            toast(R.string.log_empty)
            return
        }
        com.google.android.material.dialog.MaterialAlertDialogBuilder(this)
            .setTitle(R.string.log_clear)
            .setMessage(R.string.log_clear_confirm)
            .setPositiveButton(R.string.done) { _, _ -> doClearLogs() }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    private fun doClearLogs() {
        thread {
            CloneLog.clearLogs(userId, packageName)
            // Also clear the logcat buffer, otherwise a running clone's
            // old lines reappear on the next refresh and clear looks broken.
            try {
                Runtime.getRuntime().exec(arrayOf("logcat", "-c")).waitFor()
            } catch (e: Exception) {
                // Best effort only.
            }
            runOnUiThread {
                crashText = ""
                runtimeText = ""
                render()
                toast(R.string.log_cleared)
            }
        }
    }

    companion object {
        private const val EXTRA_USER_ID = "userID"
        private const val EXTRA_PACKAGE = "packageName"
        private const val EXTRA_APP_NAME = "appName"
        private const val KEY_FILTER = "filter"
        private const val MAX_DISPLAY_LINES = 1000
        private const val MAX_COPY_CHARS = 200_000

        fun start(context: Context, userId: Int, packageName: String, appName: String) {
            val intent = Intent(context, LogActivity::class.java).apply {
                putExtra(EXTRA_USER_ID, userId)
                putExtra(EXTRA_PACKAGE, packageName)
                putExtra(EXTRA_APP_NAME, appName)
            }
            context.startActivity(intent)
        }
    }
}
