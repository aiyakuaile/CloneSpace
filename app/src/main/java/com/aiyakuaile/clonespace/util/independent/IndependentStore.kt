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

    /** Every recorded independent copy as (space userId, original package). */
    fun listAll(ctx: Context): List<Pair<Int, String>> =
        prefs(ctx).all.keys.mapNotNull { key ->
            if (!key.startsWith(KEY_PREFIX)) return@mapNotNull null
            val rest = key.removePrefix(KEY_PREFIX)
            val separator = rest.indexOf('|')
            if (separator <= 0) return@mapNotNull null
            val userId = rest.substring(0, separator).toIntOrNull()
                ?: return@mapNotNull null
            userId to rest.substring(separator + 1)
        }.sortedWith(compareBy({ it.first }, { it.second }))

    /**
     * Version comparison between the original app and its independent copy.
     * [hasUpdate] is true only when the original is installed and strictly
     * newer than the copy actually on the device (the installed copy's
     * versionCode is ground truth; the recorded one can lag behind a
     * self-healed or manually updated install).
     */
    data class UpdateInfo(
        val originalVersionCode: Long?,
        val originalVersionName: String?,
        val independentVersionCode: Long,
        val independentVersionName: String?
    ) {
        val hasUpdate: Boolean
            get() = originalVersionCode != null &&
                originalVersionCode > independentVersionCode
    }

    /**
     * Update state of the independent copy of [orig] in [userId], or null
     * when no copy is installed. The original may be uninstalled meanwhile;
     * then [UpdateInfo.originalVersionCode] is null and no update is offered
     * (there is nothing to repackage from).
     */
    fun updateInfo(ctx: Context, userId: Int, orig: String): UpdateInfo? {
        val pm = ctx.packageManager
        val independentInfo = try {
            pm.getPackageInfo(independentPackageName(userId, orig), 0)
        } catch (e: PackageManager.NameNotFoundException) {
            return null
        }
        val originalInfo = try {
            pm.getPackageInfo(orig, 0)
        } catch (e: PackageManager.NameNotFoundException) {
            null
        }
        @Suppress("DEPRECATION")
        return UpdateInfo(
            originalVersionCode = originalInfo?.longVersionCode,
            originalVersionName = originalInfo?.versionName,
            independentVersionCode = independentInfo.longVersionCode,
            independentVersionName = independentInfo.versionName
        )
    }

    /** Signing certificate (DER) of an installed package, or null. */
    fun installedSigningCertificate(ctx: Context, packageName: String): ByteArray? =
        try {
            ctx.packageManager.getPackageInfo(
                packageName, PackageManager.GET_SIGNING_CERTIFICATES
            ).signingInfo?.apkContentsSigners?.firstOrNull()?.toByteArray()
        } catch (e: PackageManager.NameNotFoundException) {
            null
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

    // Hard cap from resources.arsc: its table package-name field is a fixed
    // 128-char array (127 usable), so a longer name cannot be patched in
    // and Resources lookups would keep seeing the original package. Names
    // past the cap take the hash form instead of silently skipping the patch.
    private const val MAX_PACKAGE_NAME_LENGTH = 127
}
