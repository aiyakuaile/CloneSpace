package com.aiyakuaile.clonespace.view.log

/**
 * Automatic root-cause classification of a clone log session.
 *
 * Groups the noisy lines (FATAL blocks, self-finish, permission
 * denials, bind/provider failures) into a short deduplicated summary
 * so one glance at the top of the log page — or one self-check
 * report — shows what actually went wrong, instead of scrolling
 * thousands of lines. Known signatures get a stable category; the
 * sample line keeps the concrete exception for the developer.
 */
object LogAnalyzer {

    enum class Category {
        FATAL_CRASH,
        SELF_FINISH,
        SECURITY_DENIED,
        BIND_FAILURE,
        PROVIDER_DENIED,
        NATIVE_CRASH,
        ANR,
        OTHER_ERROR
    }

    data class Finding(
        val category: Category,
        val signature: String,
        val count: Int,
        val sample: String
    )

    private val EXCEPTION_RE = Regex(
        """((?:java|android|kotlin|com\.google|org\.chromium)[\w.$]*(?:Exception|Error|Throwable))(?::\s*(.*))?"""
    )

    /** Classify [text]; findings sorted by severity then count. */
    fun analyze(text: String): List<Finding> {
        if (text.isBlank()) return emptyList()
        val counts = LinkedHashMap<Pair<Category, String>, Int>()
        val samples = HashMap<Pair<Category, String>, String>()

        fun add(category: Category, signature: String, sample: String) {
            val key = category to signature
            counts[key] = (counts[key] ?: 0) + 1
            if (!samples.containsKey(key)) samples[key] = sample.trim().take(220)
        }

        var inFatalBlock = false
        for (raw in text.lineSequence()) {
            val line = raw.trim()
            when {
                line.contains("FATAL EXCEPTION") || line.startsWith("==== CRASH") -> {
                    inFatalBlock = true
                }
                line.contains("finishAffinity called") -> {
                    add(Category.SELF_FINISH, "finishAffinity", line)
                }
                line.contains("Fatal signal") || line.contains("tombstone") ||
                    line.contains("SIGSEGV") || line.contains("SIGABRT") -> {
                    add(Category.NATIVE_CRASH, "native signal", line)
                }
                line.contains("ANR in ") || line.contains("Input dispatching timed out") -> {
                    add(Category.ANR, "anr", line)
                }
            }

            val match = EXCEPTION_RE.find(line) ?: continue
            val exception = match.groupValues[1].substringAfterLast('.')
            val message = match.groupValues.getOrNull(2)?.trim().orEmpty()
            val signature = knownSignature(exception, message)
            val category = when {
                inFatalBlock -> Category.FATAL_CRASH
                exception == "SecurityException" &&
                    (message.contains("provider", true) ||
                        message.contains("INTERNAL_BROADCAST") ||
                        message.contains("Calling uid")) -> Category.PROVIDER_DENIED
                exception == "SecurityException" -> Category.SECURITY_DENIED
                message.contains("bind", true) ||
                    exception == "IllegalArgumentException" &&
                    message.contains("cannot schedule job") -> Category.BIND_FAILURE
                else -> Category.OTHER_ERROR
            }
            // Stack frames repeat the same exception; only count lines
            // that carry the exception header, not "at ..." frames.
            if (line.startsWith("at ") || line.contains(" at ") && line.contains("(") ||
                exception == "createException" || exception == "readException" ||
                line.startsWith("Caused by:") && inFatalBlock.not()
            ) {
                continue
            }
            add(category, signature, line)
            if (inFatalBlock && exception.isNotEmpty()) {
                // One FATAL block = one finding; following frames are noise.
                inFatalBlock = false
            }
        }

        return counts.entries
            .map { (key, count) ->
                Finding(key.first, key.second, count, samples[key].orEmpty())
            }
            .sortedWith(
                compareBy<Finding> { it.category.ordinal }
                    .thenByDescending { it.count }
            )
            .take(MAX_FINDINGS)
    }

    /**
     * Stable signature for known root causes seen in the field, so the
     * same failure groups together across sessions and versions.
     */
    private fun knownSignature(exception: String, message: String): String {
        val m = message.lowercase()
        return when {
            m.contains("safetycenter") -> "SafetyCenter denied by real service"
            m.contains("application restrictions") ->
                "getApplicationRestrictions denied (system-only)"
            m.contains("interact_across_users") ->
                "broadcast as other user denied"
            m.contains("callerpackagename does not match") ->
                "caller package / uid mismatch"
            m.contains("calling uid") && m.contains("source uid") ->
                "provider attribution uid mismatch"
            m.contains("change_configuration") ->
                "setApplicationLocales permission denied"
            m.contains("cannot schedule job") -> "job scheduled under guest package"
            m.contains("not allowed to bind") -> "bind to unexported service denied"
            m.contains("cn.google") -> "CN GMS feature marker"
            else -> if (message.isEmpty()) exception
            else "$exception: ${message.take(90)}"
        }
    }

    /** Plain-text summary for reports (developer-facing, English). */
    fun summarizeText(text: String): String {
        val findings = analyze(text)
        if (findings.isEmpty()) return "no FATAL/error findings"
        return findings.joinToString("\n") { f ->
            "- [${f.category}] x${f.count} ${f.signature}"
        }
    }

    private const val MAX_FINDINGS = 12
}
