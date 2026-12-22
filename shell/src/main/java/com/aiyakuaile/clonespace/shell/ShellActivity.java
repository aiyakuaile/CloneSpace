package com.aiyakuaile.clonespace.shell;

import android.app.Activity;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.widget.TextView;
import android.widget.Toast;

import com.aiyakuaile.clonespace.engine.CloneSpaceCore;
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

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ShellConfig config = ShellConfig.load(this);
        String title = config.label != null && !config.label.isEmpty()
                ? config.label : "CloneSpace";
        TextView splash = new TextView(this);
        splash.setText(title);
        splash.setTextSize(20f);
        splash.setGravity(Gravity.CENTER);
        setContentView(splash);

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
                    runOnUiThread(() -> {
                        toast("分身初始化失败：" + msg);
                        finish();
                    });
                    return;
                }
            }
            boolean launched = core.launchApk(orig, VIRTUAL_USER_ID);
            runOnUiThread(() -> {
                if (!launched) {
                    toast("分身启动失败，请确认原应用已安装");
                }
                finish();
            });
        } catch (Exception e) {
            Log.e(TAG, "launch clone failed for " + orig, e);
            runOnUiThread(() -> {
                toast("分身启动失败：" + e.getMessage());
                finish();
            });
        }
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

    @Override
    public void finish() {
        super.finish();
        overridePendingTransition(0, 0);
    }

    private void toast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }
}
