package com.aiyakuaile.clonespace.app

import android.annotation.SuppressLint
import android.app.Activity
import android.app.Application
import android.os.Bundle
import android.content.Context
import android.util.Log
import androidx.appcompat.app.AppCompatDelegate
import com.aiyakuaile.clonespace.engine.CloneSpaceCore
import com.aiyakuaile.clonespace.util.AppLockManager
import com.aiyakuaile.clonespace.view.lock.LockActivity
import com.aiyakuaile.clonespace.view.main.ShortcutActivity
import com.aiyakuaile.clonespace.view.main.WelcomeActivity


class App : Application() {

    companion object {

        @SuppressLint("StaticFieldLeak")
        @Volatile
        private lateinit var mContext: Context

        @JvmStatic
        fun getContext(): Context {
            return mContext
        }
    }

    override fun attachBaseContext(base: Context?) {
        try {
            super.attachBaseContext(base)

            try {
                CloneSpaceCore.get().onBeforeMainApplicationAttach(this, base)
            } catch (e: Exception) {
                Log.e("App", "Error in onBeforeMainApplicationAttach: ${e.message}")
            }

            mContext = base!!

            try {
                AppManager.doAttachBaseContext(base)
            } catch (e: Exception) {
                Log.e("App", "Error in doAttachBaseContext: ${e.message}")
            }

            try {

                CloneSpaceCore.get().onAfterMainApplicationAttach(this, base)

            } catch (e: Exception) {

                Log.e("App", "Error in onAfterMainApplicationAttach: ${e.message}")

            }
        } catch (e: Exception) {
            Log.e("App", "Critical error in attachBaseContext: ${e.message}")
            if (base != null) {
                mContext = base
            }
        }
    }

    private var startedHostActivities = 0

    /**
     * Re-lock gate for host UI only. Guest clone activities live in guest
     * processes under their own class names, so they never pass through
     * here; the daemon/engine processes have no activities at all.
     */
    private fun registerAppLockGate() {
        registerActivityLifecycleCallbacks(object : ActivityLifecycleCallbacks {
            override fun onActivityStarted(activity: Activity) {
                if (!isHostUi(activity)) return
                startedHostActivities++
                if (activity !is LockActivity && activity !is WelcomeActivity &&
                    activity !is ShortcutActivity &&
                    AppLockManager.shouldLock(activity)
                ) {
                    activity.startActivity(LockActivity.unlockIntent(activity))
                }
            }

            override fun onActivityStopped(activity: Activity) {
                if (!isHostUi(activity)) return
                startedHostActivities--
                if (startedHostActivities <= 0) {
                    startedHostActivities = 0
                    AppLockManager.onHostUiBackgrounded()
                }
            }

            override fun onActivityCreated(activity: Activity, state: Bundle?) {}
            override fun onActivityResumed(activity: Activity) {}
            override fun onActivityPaused(activity: Activity) {}
            override fun onActivitySaveInstanceState(activity: Activity, state: Bundle) {}
            override fun onActivityDestroyed(activity: Activity) {}
        })
    }

    private fun isHostUi(activity: Activity): Boolean =
        activity.javaClass.name.startsWith("com.aiyakuaile.clonespace.view.")

    override fun onCreate() {
        try {
            // UI is designed light (cream) to match the mockup; never follow
            // system dark mode.
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
            super.onCreate()
            registerAppLockGate()
            AppManager.doOnCreate(mContext)
        } catch (e: Exception) {
            Log.e("App", "Error in onCreate: ${e.message}")
        }
    }
}