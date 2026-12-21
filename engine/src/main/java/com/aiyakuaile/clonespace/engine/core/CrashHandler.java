package com.aiyakuaile.clonespace.engine.core;

import com.aiyakuaile.clonespace.engine.CloneSpaceCore;
import com.aiyakuaile.clonespace.engine.app.BActivityThread;
import com.aiyakuaile.clonespace.engine.core.log.CloneLog;
import com.aiyakuaile.clonespace.engine.entity.AppConfig;

/**
 * Guest-process uncaught-exception handler: records the crash into the
 * clone's crash log (viewable from the clone's ··· menu), then chains to
 * the previous handler so crash behavior is unchanged.
 */
public class CrashHandler implements Thread.UncaughtExceptionHandler {
    private static volatile boolean sInstalled;

    private final Thread.UncaughtExceptionHandler mDefaultHandler;
    private final int mUserId;
    private final String mPackageName;
    private final String mProcessName;

    /** Idempotent; safe to call from initProcess and handleBindApplication. */
    public static void create() {
        if (sInstalled) {
            return;
        }
        synchronized (CrashHandler.class) {
            if (sInstalled) {
                return;
            }
            sInstalled = true;
            new CrashHandler();
        }
    }

    public CrashHandler() {
        AppConfig config = null;
        try {
            config = BActivityThread.getAppConfig();
        } catch (Throwable ignored) {
        }
        mUserId = config != null ? config.userId : BActivityThread.getUserId();
        mPackageName = config != null ? config.packageName : BActivityThread.getAppPackageName();
        mProcessName = config != null ? config.processName : BActivityThread.getAppProcessName();
        mDefaultHandler = Thread.getDefaultUncaughtExceptionHandler();
        Thread.setDefaultUncaughtExceptionHandler(this);
    }

    @Override
    public void uncaughtException(Thread t, Throwable e) {
        try {
            if (mPackageName != null) {
                String appVersion = null;
                try {
                    android.content.pm.PackageInfo info = CloneSpaceCore.getBPackageManager()
                            .getPackageInfo(mPackageName, 0, mUserId);
                    if (info != null) {
                        appVersion = info.versionName + " (" + info.versionCode + ")";
                    }
                } catch (Throwable ignored) {
                }
                CloneLog.appendCrash(mUserId, mPackageName, mProcessName, appVersion, t, e);
            }
        } catch (Throwable ignored) {
        }
        if (CloneSpaceCore.get().getExceptionHandler() != null) {
            CloneSpaceCore.get().getExceptionHandler().uncaughtException(t, e);
        }
        if (mDefaultHandler != null) {
            mDefaultHandler.uncaughtException(t, e);
        }
    }
}
