package com.aiyakuaile.clonespace.engine.fake.service;

import android.app.ActivityManager;

import java.lang.reflect.Method;

import black.android.app.BRActivityTaskManager;
import black.android.app.BRIActivityTaskManagerStub;
import black.android.os.BRServiceManager;
import black.android.util.BRSingleton;
import com.aiyakuaile.clonespace.engine.fake.hook.BinderInvocationStub;
import com.aiyakuaile.clonespace.engine.fake.hook.MethodHook;
import com.aiyakuaile.clonespace.engine.fake.hook.ProxyMethod;
import com.aiyakuaile.clonespace.engine.fake.hook.ProxyMethods;
import com.aiyakuaile.clonespace.engine.fake.hook.ScanClass;
import com.aiyakuaile.clonespace.engine.utils.compat.TaskDescriptionCompat;


@ScanClass(ActivityManagerCommonProxy.class)
public class IActivityTaskManagerProxy extends BinderInvocationStub {
    public static final String TAG = "ActivityTaskManager";

    public IActivityTaskManagerProxy() {
        super(BRServiceManager.get().getService("activity_task"));
    }

    @Override
    protected Object getWho() {
        return BRIActivityTaskManagerStub.get().asInterface(BRServiceManager.get().getService("activity_task"));
    }

    @Override
    protected void inject(Object baseInvocation, Object proxyInvocation) {
        replaceSystemService("activity_task");
        BRActivityTaskManager.get().getService();
        Object o = BRActivityTaskManager.get().IActivityTaskManagerSingleton();
        BRSingleton.get(o)._set_mInstance(BRIActivityTaskManagerStub.get().asInterface(this));
    }

    @Override
    public boolean isBadEnv() {
        return false;
    }

    
    @ProxyMethod("setTaskDescription")
    public static class SetTaskDescription extends MethodHook {
        @Override
        protected Object hook(Object who, Method method, Object[] args) throws Throwable {
            ActivityManager.TaskDescription td = (ActivityManager.TaskDescription) args[1];
            args[1] = TaskDescriptionCompat.fix(td);
            return method.invoke(who, args);
        }
    }

    // Screen-capture detection (API 34+): the guest declares
    // DETECT_SCREEN_CAPTURE but the shell/host manifest did not, so
    // the real service denied registration and the central fail-soft
    // swallowed it (Muse shell log x2). The manifest now declares
    // it; shells generated before that still get a clean local
    // no-op instead of an exception path. Screenshot callbacks
    // simply never fire for those old shells.
    @ProxyMethods({"registerScreenCaptureObserver", "unregisterScreenCaptureObserver"})
    public static class ScreenCaptureObserver extends MethodHook {
        @Override
        protected Object hook(Object who, Method method, Object[] args) throws Throwable {
            try {
                return method.invoke(who, args);
            } catch (Throwable t) {
                Throwable cause = t;
                while (cause instanceof java.lang.reflect.InvocationTargetException
                        && cause.getCause() != null) {
                    cause = cause.getCause();
                }
                if (cause instanceof SecurityException) {
                    try {
                        com.aiyakuaile.clonespace.engine.core.log.CloneLog.breadcrumb(
                                method.getName() + " denied (old shell manifest), local no-op");
                    } catch (Throwable ignored) {
                    }
                    return null;
                }
                throw cause;
            }
        }
    }
}
