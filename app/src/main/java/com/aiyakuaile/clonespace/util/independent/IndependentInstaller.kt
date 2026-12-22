package com.aiyakuaile.clonespace.util.independent

import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageInstaller
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.util.Log
import java.io.File
import java.security.MessageDigest
import java.util.UUID
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger

/**
 * Builds and installs an independent copy of an installed app for one space:
 * repackage the base APK and every split under
 * [IndependentStore.independentPackageName] (see [AxmlRewriter]), re-sign
 * all of them with the dedicated identity (v2/v3, see
 * [IndependentSigningKey]), then hand them to the system installer in one
 * [PackageInstaller] session. On success the copy is recorded in
 * [IndependentStore].
 *
 * The same pipeline serves first install and update: when a copy already
 * exists, the full-install session replaces base+splits in place under the
 * same package name and signature, so its data is preserved. Downgrades
 * (original older than the installed copy) are refused up front.
 *
 * Installs are serialized on a single background thread (including waiting
 * for the user to confirm in the system installer UI, up to
 * [INSTALL_TIMEOUT_MINUTES] minutes). [onResult] is always invoked exactly
 * once, on the main thread, with a user-facing message.
 */
object IndependentInstaller {

    private const val TAG = "IndependentInstaller"
    private const val INSTALL_TIMEOUT_MINUTES = 10L
    private const val ACTION_PREFIX =
        "com.aiyakuaile.clonespace.action.INDEPENDENT_INSTALL."

    private val executor = Executors.newSingleThreadExecutor { runnable ->
        Thread(runnable, "independent-installer").apply { isDaemon = true }
    }
    private val mainHandler = Handler(Looper.getMainLooper())
    private val requestCodes = AtomicInteger(0)

    fun install(
        ctx: Context,
        userId: Int,
        origPackage: String,
        onResult: (Boolean, String) -> Unit
    ) {
        val appContext = ctx.applicationContext
        executor.execute {
            val (success, message) = try {
                installBlocking(appContext, userId, origPackage)
            } catch (e: Exception) {
                Log.e(TAG, "independent install failed for $origPackage", e)
                false to "独立包安装失败：${e.message ?: e.javaClass.simpleName}"
            }
            mainHandler.post {
                try {
                    onResult(success, message)
                } catch (e: Exception) {
                    Log.e(TAG, "onResult callback threw", e)
                }
            }
        }
    }

    /** Runs on the installer thread; blocks until the system installer answers. */
    private fun installBlocking(
        ctx: Context,
        userId: Int,
        origPackage: String
    ): Pair<Boolean, String> {
        if (origPackage == ctx.packageName) {
            return false to "不能为 CloneSpace 本身生成独立包"
        }
        if (IndependentStore.isIndependentPackageName(origPackage)) {
            return false to "该应用已经是独立包"
        }
        val newPackage = IndependentStore.independentPackageName(userId, origPackage)

        val pm = ctx.packageManager
        val origInfo = try {
            pm.getPackageInfo(origPackage, 0)
        } catch (e: PackageManager.NameNotFoundException) {
            return false to "原应用未安装：$origPackage"
        }
        val appInfo = origInfo.applicationInfo
            ?: return false to "无法读取原应用信息：$origPackage"
        // Base first, then every split in the order the system reports.
        // Config splits for other devices are not installed, so whatever
        // is present here is exactly the set this device needs; feature
        // splits must all come along or the copy breaks at runtime.
        val sourcePaths = listOfNotNull(appInfo.sourceDir) +
            appInfo.splitSourceDirs.orEmpty().toList()
        val sources = sourcePaths.distinct().map { File(it) }
        if (sources.isEmpty() || sources.any { !it.isFile || it.length() == 0L }) {
            return false to "找不到原应用的安装包文件"
        }
        val splitNames = appInfo.splitNames?.toList().orEmpty()
        Log.i(
            TAG,
            "$origPackage sources: base + ${sources.size - 1} splits $splitNames"
        )

        // An existing copy signed by a different (lost) key can never be
        // updated in place; fail before spending time repackaging.
        signatureConflict(ctx, newPackage)?.let { return false to it }

        // Downgrading an installed copy would be rejected by the system
        // installer anyway; say so before repackaging hundreds of MB.
        @Suppress("DEPRECATION")
        val origVersionCode = origInfo.longVersionCode
        val existingVersionCode = try {
            @Suppress("DEPRECATION")
            pm.getPackageInfo(newPackage, 0).longVersionCode
        } catch (e: PackageManager.NameNotFoundException) {
            null
        }
        if (existingVersionCode != null && origVersionCode < existingVersionCode) {
            return false to "原应用版本（$origVersionCode）低于已安装的独立包" +
                "（$existingVersionCode），不能降级覆盖；如需回退请先卸载独立包"
        }
        val isUpdate = existingVersionCode != null

        if (!pm.canRequestPackageInstalls()) {
            openInstallPermissionSettings(ctx)
            return false to "请先允许 CloneSpace 安装未知应用（已打开系统设置），然后重试"
        }

        val workDir = File(ctx.cacheDir, "independent/$newPackage")
        workDir.deleteRecursively()
        workDir.mkdirs()
        try {
            val totalBytes = sources.sumOf { it.length() }
            val needed = totalBytes * 2 + 16L * 1024 * 1024
            if (workDir.usableSpace in 1L until needed) {
                return false to "存储空间不足，生成独立包约需 ${needed / (1024 * 1024)} MB"
            }
            Log.i(
                TAG,
                "repackaging $origPackage -> $newPackage " +
                    "(${sources.size} files, $totalBytes bytes, update=$isUpdate)"
            )
            val unsignedFiles = ApkRepackager.repackageAll(
                sources, origPackage, newPackage, workDir
            )
            val signedFiles = unsignedFiles.mapIndexed { index, unsigned ->
                val signed = File(workDir, "signed_$index.apk")
                IndependentSigningKey.sign(ctx, unsigned, signed)
                unsigned.delete()
                signed
            }

            val (success, message) =
                installViaSession(ctx, signedFiles, newPackage, isUpdate)
            if (success) {
                IndependentStore.record(ctx, userId, origPackage, origVersionCode)
                Log.i(TAG, "independent copy installed: $newPackage")
            }
            return success to message
        } finally {
            workDir.deleteRecursively()
        }
    }

    /**
     * Returns an error message when [newPackage] is already installed but
     * signed by something other than our dedicated key (or our key does not
     * exist yet, meaning any existing copy came from a lost key).
     */
    private fun signatureConflict(ctx: Context, newPackage: String): String? {
        val installedCert =
            IndependentStore.installedSigningCertificate(ctx, newPackage)
                ?: return null // not installed: no conflict possible
        val ourCert = IndependentSigningKey.existingCertificate(ctx)
            ?: return "已存在同名独立包 $newPackage，但签名密钥已丢失，" +
                "请先在系统设置中卸载该独立包后重试"
        return if (MessageDigest.isEqual(installedCert, ourCert.encoded)) {
            null
        } else {
            "已存在同名包 $newPackage 且签名不同，请先卸载它后重试"
        }
    }

    private fun openInstallPermissionSettings(ctx: Context) {
        try {
            ctx.startActivity(
                Intent(
                    Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                    Uri.parse("package:${ctx.packageName}")
                ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
        } catch (e: Exception) {
            Log.w(TAG, "open install-permission settings failed", e)
        }
    }

    /**
     * Streams every signed APK (base + splits) into one PackageInstaller
     * session and waits for the system installer's verdict, launching its
     * confirmation UI when asked. MODE_FULL_INSTALL replaces the previous
     * copy wholesale, so an update whose split set changed (new language /
     * feature split, dropped split) still lands cleanly with data kept.
     */
    private fun installViaSession(
        ctx: Context,
        signedApks: List<File>,
        newPackage: String,
        isUpdate: Boolean
    ): Pair<Boolean, String> {
        val installer = ctx.packageManager.packageInstaller
        val params = PackageInstaller.SessionParams(
            PackageInstaller.SessionParams.MODE_FULL_INSTALL
        ).apply {
            setAppPackageName(newPackage)
            setSize(signedApks.sumOf { it.length() })
        }
        val sessionId = installer.createSession(params)
        val latch = CountDownLatch(1)
        val finished = AtomicBoolean(false)
        var result: Pair<Boolean, String> = false to "独立包安装未完成"

        fun finish(success: Boolean, message: String) {
            if (finished.compareAndSet(false, true)) {
                result = success to message
                latch.countDown()
            }
        }

        val action = ACTION_PREFIX + UUID.randomUUID()
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) {
                val status = intent.getIntExtra(
                    PackageInstaller.EXTRA_STATUS,
                    PackageInstaller.STATUS_FAILURE
                )
                when (status) {
                    PackageInstaller.STATUS_PENDING_USER_ACTION -> {
                        val confirm = intent.getParcelableExtra(
                            Intent.EXTRA_INTENT, Intent::class.java
                        )
                        if (confirm == null) {
                            finish(false, "系统安装器未返回确认界面")
                        } else {
                            try {
                                context.startActivity(
                                    confirm.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                )
                            } catch (e: Exception) {
                                Log.e(TAG, "launch installer confirmation failed", e)
                                finish(false, "无法打开系统安装器：${e.message}")
                            }
                        }
                    }
                    PackageInstaller.STATUS_SUCCESS -> finish(
                        true,
                        if (isUpdate) "独立包已更新（数据保留）：$newPackage"
                        else "独立包已安装：$newPackage"
                    )
                    else -> {
                        val detail = intent.getStringExtra(
                            PackageInstaller.EXTRA_STATUS_MESSAGE
                        )
                        Log.w(TAG, "install status=$status detail=$detail")
                        finish(
                            false,
                            "系统安装器拒绝安装（状态 $status）" +
                                if (detail.isNullOrBlank()) "" else "：$detail"
                        )
                    }
                }
            }
        }

        var session: PackageInstaller.Session? = null
        try {
            ctx.registerReceiver(
                receiver, IntentFilter(action), Context.RECEIVER_NOT_EXPORTED
            )
            session = installer.openSession(sessionId)
            signedApks.forEachIndexed { index, signedApk ->
                // Session entry names are arbitrary; the manifest inside
                // each file carries its split identity.
                val entryName = if (index == 0) "base.apk" else "split_$index.apk"
                session.openWrite(entryName, 0, signedApk.length()).use { out ->
                    signedApk.inputStream().use { input -> input.copyTo(out) }
                    session.fsync(out)
                }
            }
            val callbackIntent = Intent(action).setPackage(ctx.packageName)
            val pendingIntent = PendingIntent.getBroadcast(
                ctx,
                requestCodes.incrementAndGet(),
                callbackIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
            )
            session.commit(pendingIntent.intentSender)

            if (!latch.await(INSTALL_TIMEOUT_MINUTES, TimeUnit.MINUTES)) {
                finish(false, "等待系统安装器确认超时，独立包未安装")
            }
            if (!result.first) {
                try {
                    session.abandon()
                } catch (e: Exception) {
                    Log.w(TAG, "abandon session failed", e)
                }
            }
            return result
        } catch (e: Exception) {
            try {
                session?.abandon()
            } catch (abandonError: Exception) {
                Log.w(TAG, "abandon session after error failed", abandonError)
            }
            throw e
        } finally {
            try {
                ctx.unregisterReceiver(receiver)
            } catch (e: Exception) {
                Log.w(TAG, "unregister receiver failed", e)
            }
            try {
                session?.close()
            } catch (e: Exception) {
                Log.w(TAG, "close session failed", e)
            }
        }
    }
}
