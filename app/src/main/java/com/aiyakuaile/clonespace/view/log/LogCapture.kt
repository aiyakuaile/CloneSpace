package com.aiyakuaile.clonespace.view.log

import com.aiyakuaile.clonespace.engine.core.log.CloneLog

/**
 * Host-side logcat capture for a clone. Guest processes share the host
 * UID, so the host may read their logcat; filter strictly by the
 * clone's registered live pids and finalize the snapshot into the
 * clone's current log session.
 */
object LogCapture {

    /** Returns true when the clone is running (snapshot finalized). */
    fun finalizeCurrentSession(userId: Int, packageName: String): Boolean {
        val pids = CloneLog.getLivePids(userId, packageName)
        if (pids.isEmpty()) return false
        // User deleted/cleared the current session while the clone is
        // running: do not resurrect it on viewer refresh. The next
        // launch or crash starts a fresh session.
        if (CloneLog.getCurrentSessionFile(userId, packageName) == null) return true
        val captured = captureLogcat(pids)
        if (captured.isNotBlank()) {
            CloneLog.finalizeSnapshot(userId, packageName, captured)
        }
        return true
    }

    fun captureLogcat(pids: List<Int>): String {
        return try {
            val process = Runtime.getRuntime().exec(
                arrayOf(
                    "logcat", "-d", "-v", "threadtime", "-t", "3000",
                    "--pid=" + pids.joinToString(",")
                )
            )
            val text = process.inputStream.bufferedReader().readText()
            process.waitFor()
            text.lineSequence()
                .filterNot { it.startsWith("--------- beginning of") }
                .joinToString("\n")
        } catch (e: Exception) {
            ""
        }
    }

    fun formatSize(bytes: Long): String = when {
        bytes < 1024 -> "$bytes B"
        bytes < 1024 * 1024 -> String.format("%.1f KB", bytes / 1024.0)
        else -> String.format("%.1f MB", bytes / 1024.0 / 1024.0)
    }
}
