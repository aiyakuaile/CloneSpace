package com.aiyakuaile.clonespace.shell;

import android.app.Activity;
import android.app.ActivityManager;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.Gravity;
import android.widget.TextView;
import android.widget.Toast;

import com.aiyakuaile.clonespace.engine.CloneSpaceCore;
import com.aiyakuaile.clonespace.engine.core.GmsCore;
import com.aiyakuaile.clonespace.engine.entity.pm.InstallResult;
import com.aiyakuaile.clonespace.engine.utils.compat.CloneDisplayName;

/**
 * Launcher entry of a generated shell clone. Ensures the original app is
 * virtual-installed inside this shell (first launch, or after the
 * original was updated on the device), then launches it through the
 * engine and finishes; the clone's own task card is this shell's.
 */
public class ShellActivity extends Activity {

    private static final String TAG = "ShellActivity";
    /** Single virtual user inside a shell; space isolation is the shell. */
    private static final int VIRTUAL_USER_ID = 0;
    /** Splash only if launch is still pending after this long. */
    private static final long SPLASH_DELAY_MS = 700L;

    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private Runnable splashRunnable;
    /** Clone task has reached the front; splash no longer needed. */
    private volatile boolean cloneTaskFront;
    /** User backed out: stop waiting, never bring the clone forward. */
    private volatile boolean userCancelled;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // No content view up front: this activity is a translucent
        // trampoline (ShellTheme), so host/desktop -> shell -> clone
        // reads as one direct switch. An opaque splash page here was
        // the visible "cut" between the two task switches. Only a
        // slow first-launch virtual install earns a splash.
        ShellConfig config = ShellConfig.load(this);
        String title = config.label != null && !config.label.isEmpty()
                ? config.label : "CloneSpace";
        splashRunnable = () -> {
            // Show until the clone task is actually in front, not
            // merely until launchApk returned: a slow bridge/stub
            // switch otherwise leaves a frozen transparent screen
            // with no feedback. Transparent like the trampoline
            // itself, so first-install and normal opens look the
            // same (no opaque white cut).
            if (cloneTaskFront || userCancelled || isFinishing()) {
                return;
            }
            TextView splash = new TextView(this);
            splash.setText(title);
            splash.setTextSize(20f);
            splash.setGravity(Gravity.CENTER);
            splash.setTextColor(0xFF333333);
            splash.setShadowLayer(6f, 0f, 1f, 0x66FFFFFF);
            splash.setBackgroundColor(Color.TRANSPARENT);
            setContentView(splash);
        };
        mainHandler.postDelayed(splashRunnable, SPLASH_DELAY_MS);

        if (config.hasTarget() && config.label != null && !config.label.isEmpty()) {
            // Seed the clone name into this shell's own store so the
            // recents task card (guest process, virtual user 0) shows
            // the same name as the desktop icon and home card.
            CloneDisplayName.set(this, VIRTUAL_USER_ID, config.origPackage, config.label);
        }
        if (!config.hasTarget()) {
            toast("分身配置缺失，请在分身空间中重新生成");
            finish();
            return;
        }
        new Thread(() -> launchClone(config), "shell-launch").start();
    }

    private void launchClone(ShellConfig config) {
        String orig = config.origPackage;
        try {
            CloneSpaceCore core = CloneSpaceCore.get();
            if (needsInstall(core, orig)) {
                InstallResult result = core.installPackageAsUser(orig, VIRTUAL_USER_ID);
                if (result == null || !result.success) {
                    String msg = result != null && result.msg != null
                            ? result.msg : "unknown";
                    Log.e(TAG, "virtual install failed for " + orig + ": " + msg);
                    if (!userCancelled) {
                        runOnUiThread(() -> {
                            toast("分身初始化失败：" + msg);
                            finish();
                        });
                    }
                    return;
                }
            }
            if (userCancelled) {
                // Backed out during virtual install: do not launch.
                return;
            }
            if (!ensureGmsIfNeeded(core, orig)) {
                return;
            }
            if (userCancelled) {
                return;
            }
            boolean launched = core.launchApk(orig, VIRTUAL_USER_ID);
            if (!launched) {
                if (!userCancelled) {
                    runOnUiThread(() -> {
                        toast("分身启动失败，请确认原应用已安装");
                        finish();
                    });
                }
                return;
            }
            // launchApk only kicks off the bridge -> stub task switch;
            // the clone task is not front yet. Finishing now drops the
            // user back to the host/desktop for a beat, then the clone
            // task cuts in: the double switch. Stay (invisible) until
            // the clone task exists in front, then finish behind it.
            waitCloneTaskThenFinish(orig);
        } catch (Exception e) {
            Log.e(TAG, "launch clone failed for " + orig, e);
            if (!userCancelled) {
                runOnUiThread(() -> {
                    toast("分身启动失败：" + e.getMessage());
                    finish();
                });
            }
        }
    }

    /**
     * A shell's virtual space starts empty: unlike a host space it
     * has no settings GMS switch, so nothing ever installed Google
     * Play services into it. A Google app (YouTube) launched there
     * finds no GMS and reports "device not compatible with Google
     * Play services" even though the device itself has it. When the
     * target needs GMS, virtual-install the GMS core into this shell
     * before launching. Checked on every launch, so shells created
     * before this fix heal themselves once updated. Domestic apps
     * without a GMS marker skip this entirely. Failures only warn:
     * some GMS-marked apps degrade gracefully without it, so the
     * launch still proceeds.
     */
    private boolean ensureGmsIfNeeded(CloneSpaceCore core, String orig) {
        boolean googleApp = orig != null && orig.startsWith("com.google.");
        try {
            if (!GmsCore.targetNeedsGms(orig)) {
                return true;
            }
            boolean corePresent = core.isInstallGms(VIRTUAL_USER_ID)
                    && core.isInstalled(GmsCore.GSF_PKG, VIRTUAL_USER_ID)
                    && core.isInstalled(GmsCore.VENDING_PKG, VIRTUAL_USER_ID);
            // Version drift: host GMS upgrades never reached the shell
            // (existence-only check), and a shell has no settings UI
            // to heal itself. Reinstall stale core packages.
            boolean stale = corePresent && gmsCoreStale(core);
            if (!corePresent || stale) {
                if (!core.isSupportGms()) {
                    Log.w(TAG, orig + " needs GMS but host GMS missing/disabled");
                    if (googleApp) {
                        if (!userCancelled) {
                            runOnUiThread(() -> {
                                toast("此应用需要 Google Play 服务，但设备未启用，"
                                        + "请在系统设置中启用后重试");
                                finish();
                            });
                        }
                        return false;
                    }
                    return true;
                }
                Log.i(TAG, "installing GMS core into shell for " + orig
                        + (stale ? " (stale core)" : ""));
                InstallResult result = core.installGms(VIRTUAL_USER_ID);
                if (result == null || !result.success) {
                    String msg = result != null && result.msg != null
                            ? result.msg : "unknown";
                    Log.e(TAG, "GMS virtual install failed: " + msg);
                    if (googleApp) {
                        if (!userCancelled) {
                            runOnUiThread(() -> {
                                toast("Google Play 服务初始化失败：" + msg);
                                finish();
                            });
                        }
                        return false;
                    }
                    return true;
                }
            }
            prewarmGms();
            return true;
        } catch (Exception e) {
            Log.e(TAG, "ensure GMS failed for " + orig, e);
            return !googleApp;
        }
    }

    private boolean gmsCoreStale(CloneSpaceCore core) {
        for (String pkg : new String[]{GmsCore.GMS_PKG, GmsCore.GSF_PKG,
                GmsCore.VENDING_PKG}) {
            try {
                long host = getPackageManager().getPackageInfo(pkg, 0)
                        .getLongVersionCode();
                PackageInfo guest = CloneSpaceCore.getBPackageManager()
                        .getPackageInfo(pkg, 0, VIRTUAL_USER_ID);
                if (guest == null || host > guest.getLongVersionCode()) {
                    return true;
                }
            } catch (Exception ignored) {
            }
        }
        return false;
    }

    /**
     * Prewarm GMS before the target launches. installGApps only
     * registers packages; chimera module staging (extract/download
     * into app_chimera/m) otherwise starts lazily on the target's
     * first bind and races its availability check -- YouTube saw a
     * half-staged GMS and self-finished. Start the chimera API
     * service inside the virtual space, wait (bounded) for module
     * APKs to appear and for the GMS main process to survive
     * chimera's post-staging self-restart. Warm, already-staged
     * shells skip the wait. Best effort: timeout still launches,
     * with a breadcrumb naming the staging state.
     */
    private void prewarmGms() {
        try {
            java.io.File modules = new java.io.File(
                    com.aiyakuaile.clonespace.engine.core.env.BEnvironment
                            .getDeDataDir(GmsCore.GMS_PKG, VIRTUAL_USER_ID),
                    "app_chimera/m");
            boolean staged = countApks(modules) > 0;
            int pidBefore = CloneSpaceCore.getGuestProcessPid(
                    GmsCore.GMS_PKG, GmsCore.GMS_PKG, VIRTUAL_USER_ID);
            if (staged && pidBefore > 0) {
                // Warm GMS with modules already staged: nothing to wait
                // out, do not tax every Google-app launch.
                return;
            }
            startGmsApiService();
            long deadline = System.currentTimeMillis() + 30_000L;
            // Wait for staging, then for the GMS main process to stay
            // alive continuously. Chimera kills its own main process
            // (SIGKILL, no crash) when a freshly staged module set
            // activates; in the 2026-12-22 log that restart landed
            // ~1.8s after YouTube bound in, the API connection died
            // under it and YouTube self-finished. Absorb the restart
            // here, before the target launches.
            int stablePid = -1;
            long stableSince = 0L;
            int restarts = 0;
            while (!userCancelled && System.currentTimeMillis() < deadline) {
                int pid = CloneSpaceCore.getGuestProcessPid(
                        GmsCore.GMS_PKG, GmsCore.GMS_PKG, VIRTUAL_USER_ID);
                if (pid <= 0) {
                    if (stablePid > 0) {
                        restarts++;
                        stablePid = -1;
                        startGmsApiService();
                    }
                } else if (pid != stablePid) {
                    if (stablePid > 0) restarts++;
                    stablePid = pid;
                    stableSince = System.currentTimeMillis();
                } else if (countApks(modules) > 0
                        && System.currentTimeMillis() - stableSince >= 3_000L) {
                    break;
                }
                Thread.sleep(400L);
            }
            com.aiyakuaile.clonespace.engine.core.log.CloneLog.breadcrumb(
                    "gms prewarm staging modules=" + countApks(modules)
                            + " pid=" + stablePid + " restarts=" + restarts
                            + " dir=" + modules.getAbsolutePath());
        } catch (Exception e) {
            Log.w(TAG, "GMS prewarm failed", e);
        }
    }

    private void startGmsApiService() {
        try {
            android.content.Intent svc = new android.content.Intent();
            svc.setComponent(new android.content.ComponentName(GmsCore.GMS_PKG,
                    "com.google.android.gms.chimera.PersistentApiService"));
            CloneSpaceCore.getBActivityManager()
                    .startService(svc, null, false, VIRTUAL_USER_ID);
        } catch (Exception e) {
            Log.w(TAG, "GMS api service start failed", e);
        }
    }

    private int countApks(java.io.File dir) {
        java.io.File[] files = dir.listFiles();
        if (files == null) return 0;
        int count = 0;
        for (java.io.File f : files) {
            if (f.isDirectory()) count += countApks(f);
            else if (f.getName().endsWith(".apk")) count++;
        }
        return count;
    }

    /**
     * Install on first launch; reinstall when the original app on the
     * device is newer than the copy virtual-installed in this shell
     * (engine reinstall keeps clone data).
     */
    private boolean needsInstall(CloneSpaceCore core, String orig) {
        if (!core.isInstalled(orig, VIRTUAL_USER_ID)) {
            return true;
        }
        try {
            PackageInfo deviceInfo = getPackageManager().getPackageInfo(orig, 0);
            PackageInfo guestInfo = CloneSpaceCore.getBPackageManager()
                    .getPackageInfo(orig, 0, VIRTUAL_USER_ID);
            return guestInfo == null
                    || deviceInfo.getLongVersionCode() > guestInfo.getLongVersionCode();
        } catch (PackageManager.NameNotFoundException e) {
            // Original uninstalled: keep launching the existing copy.
            return false;
        } catch (Exception e) {
            Log.w(TAG, "version check failed, launching existing copy", e);
            return false;
        }
    }

    /**
     * Poll own app tasks until the clone stub task (base intent type
     * carries the original package, top is a stub activity) exists
     * apart from this shell task, then finish behind it with no
     * transition. Timeout finishes anyway so the shell never lingers.
     */
    private void waitCloneTaskThenFinish(String orig) {
        int shellTaskId = getTaskId();
        long deadline = System.currentTimeMillis() + 5000L;
        while (!userCancelled && System.currentTimeMillis() < deadline) {
            try {
                ActivityManager am = (ActivityManager)
                        getSystemService(ACTIVITY_SERVICE);
                if (am != null) {
                    for (ActivityManager.AppTask task : am.getAppTasks()) {
                        ActivityManager.RecentTaskInfo info = task.getTaskInfo();
                        if (info == null || info.id == shellTaskId
                                || info.topActivity == null
                                || info.numActivities <= 0) {
                            continue;
                        }
                        String type = info.baseIntent != null
                                ? info.baseIntent.getType() : null;
                        if (type != null && type.startsWith(orig + "/")) {
                            cloneTaskFront = true;
                            Thread.sleep(150L);
                            if (!userCancelled) {
                                runOnUiThread(this::finish);
                            }
                            return;
                        }
                    }
                }
            } catch (Exception ignored) {
            }
            try {
                Thread.sleep(80L);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
        // Timeout (or cancellation): finish anyway so the shell never
        // lingers. After a user cancel the activity is already
        // finishing; do not touch the clone task either way.
        cloneTaskFront = true;
        if (!userCancelled) {
            runOnUiThread(this::finish);
        }
    }

    @Override
    public void onBackPressed() {
        // Abandon the wait. If launchApk has not run yet it is skipped
        // (see launchClone); if the bridge switch is already in
        // flight it cannot be recalled, but nothing here will wait
        // for it or bring it forward after this finish.
        userCancelled = true;
        finish();
    }

    @Override
    protected void onDestroy() {
        if (isFinishing()) {
            userCancelled = true;
        }
        if (splashRunnable != null) {
            mainHandler.removeCallbacks(splashRunnable);
        }
        super.onDestroy();
    }

    @Override
    public void finish() {
        if (splashRunnable != null) {
            mainHandler.removeCallbacks(splashRunnable);
        }
        super.finish();
        overridePendingTransition(0, 0);
    }

    private void toast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }
}
