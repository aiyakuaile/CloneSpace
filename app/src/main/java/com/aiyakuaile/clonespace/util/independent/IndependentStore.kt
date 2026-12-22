package com.aiyakuaile.clonespace.util.independent

import android.content.Context
import android.content.pm.PackageManager
import android.util.Log
import java.security.MessageDigest

/**
 * Registry of "independent" copies: real, separately installed packages
 * produced by repackaging an original app under a CloneSpace-owned package
 * name (see [IndependentInstaller]), one per (space, original package).
 *
 * The mapping itself is deterministic ([independentPackageName]); this store
 * only remembers which originals were made independent in which space and at
 * which versionCode, so the UI can list/badge them without scanning every
 * installed package.
 */
object IndependentStore {

    private const val TAG = "IndependentStore"
    private const val PREFS = "independent_packages"
    private const val KEY_PREFIX = "v1|"

    /** Package-name prefix owned by CloneSpace for independent copies. */
    const val PACKAGE_PREFIX = "com.aiyakuaile.clonespace.ind"

    /**
     * Deterministic package name of the independent copy of [orig] inside
     * space [userId], e.g. `com.aiyakuaile.clonespace.ind.s0.com.tencent.mm`.
     *
     * Very long original names fall back to a hash form
     * (`...ind.s<userId>.h<sha256-prefix>`) so the result always stays well
     * inside Android's package-name length limits; the store mapping keeps
     * the reverse lookup, so reversibility of the name itself is not needed.
     */
    fun independentPackageName(userId: Int, orig: String): String {
        require(userId >= 0) { "userId must be >= 0, was $userId" }
        require(orig.isNotBlank() && orig.none { it.isWhitespace() }) {
            "invalid package name: '$orig'"
        }
        val full = "$PACKAGE_PREFIX.s$userId.$orig"
        if (full.length <= MAX_PACKAGE_NAME_LENGTH) return full
        val digest = MessageDigest.getInstance("SHA-256")
            .digest(orig.toByteArray(Charsets.UTF_8))
        val hex = digest.take(16).joinToString("") { "%02x".format(it) }
        return "$PACKAGE_PREFIX.s$userId.h$hex"
    }

    /** True if [packageName] looks like one of our independent copies. */
    fun isIndependentPackageName(packageName: String): Boolean =
        packageName.startsWith("$PACKAGE_PREFIX.s")

    /**
     * True when an independent copy of [orig] exists for space [userId]:
     * recorded here *and* actually present on the device. A record whose
     * package was uninstalled behind our back reports false (the stale
     * record is left for [remove]/reinstall to clean up). Conversely, an
     * installed copy whose record was lost (e.g. process death between the
     * system installer's success and [record]) self-heals: the record is
     * rewritten from the installed package and true is returned.
     */
    fun isIndependent(ctx: Context, userId: Int, orig: String): Boolean {
        val independentPkg = independentPackageName(userId, orig)
        val installedVersion = installedVersionCode(ctx, independentPkg)
        val recorded = prefs(ctx).contains(key(userId, orig))
        if (installedVersion == null) return false
        if (!recorded) {
            Log.i(TAG, "self-healing missing record for $independentPkg")
            record(ctx, userId, orig, installedVersion)
        }
        return true
    }

    /** Remember that [orig] was installed independently in [userId]. */
    fun record(ctx: Context, userId: Int, orig: String, versionCode: Long) {
        prefs(ctx).edit().putLong(key(userId, orig), versionCode).apply()
    }

    /** Forget the independent copy of [orig] in [userId] (does not uninstall). */
    fun remove(ctx: Context, userId: Int, orig: String) {
        prefs(ctx).edit().remove(key(userId, orig)).apply()
    }

    /** Original package names recorded as independent in space [userId]. */
    fun listForSpace(ctx: Context, userId: Int): List<String> {
        val prefix = "$KEY_PREFIX$userId|"
        return prefs(ctx).all.keys
            .filter { it.startsWith(prefix) }
            .map { it.removePrefix(prefix) }
            .sorted()
    }

    /** Recorded versionCode of the independent copy, or null if unrecorded. */
    fun recordedVersionCode(ctx: Context, userId: Int, orig: String): Long? {
        val prefs = prefs(ctx)
        val key = key(userId, orig)
        return if (prefs.contains(key)) prefs.getLong(key, -1L) else null
    }

    private fun installedVersionCode(ctx: Context, packageName: String): Long? =
        try {
            @Suppress("DEPRECATION")
            ctx.packageManager.getPackageInfo(packageName, 0).longVersionCode
        } catch (e: PackageManager.NameNotFoundException) {
            null
        }

    private fun key(userId: Int, orig: String): String = "$KEY_PREFIX$userId|$orig"

    private fun prefs(ctx: Context) =
        ctx.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    // Android accepts longer names, but authorities derived from the package
    // name and the resources.arsc package-name field (127 chars) argue for
    // keeping the common case short; 200 leaves room for authority suffixes.
    private const val MAX_PACKAGE_NAME_LENGTH = 200
}
