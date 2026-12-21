package com.aiyakuaile.clonespace.engine.fake.service;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

import black.android.os.BRServiceManager;
import com.aiyakuaile.clonespace.engine.fake.hook.BinderInvocationStub;
import com.aiyakuaile.clonespace.engine.utils.Slog;

/**
 * ISafetyCenterManager ("safety_center" service, API 33+) proxy.
 *
 * The real service requires READ_SAFETY_CENTER_STATUS /
 * SEND_SAFETY_CENTER_UPDATE, which the host uid does not hold. GMS module
 * initializers call isSafetyCenterEnabled() uncaught, so the SecurityException
 * kills the whole clone GMS process (FATAL in GmsIntentOperationChimeraService
 * executor, process SIGKILLed). Answer locally: safety center disabled,
 * everything else fail-soft defaults; never throw back to the guest.
 */
public class ISafetyCenterManagerProxy extends BinderInvocationStub {

    private static final String TAG = "ISafetyCenterManagerProxy";
    private static final String SERVICE_NAME = "safety_center";

    public ISafetyCenterManagerProxy() {
        super(safeGetService());
    }

    private static android.os.IBinder safeGetService() {
        try {
            return BRServiceManager.get().getService(SERVICE_NAME);
        } catch (Throwable t) {
            Slog.e(TAG, "safety_center lookup failed, proxy disabled", t);
            return null;
        }
    }

    @Override
    protected Object getWho() {
        try {
            android.os.IBinder binder = BRServiceManager.get().getService(SERVICE_NAME);
            if (binder == null) {
                return null;
            }
            Class<?> stub = Class.forName("android.safetycenter.ISafetyCenterManager$Stub");
            Method asInterface = stub.getMethod("asInterface", android.os.IBinder.class);
            return asInterface.invoke(null, binder);
        } catch (Throwable t) {
            Slog.e(TAG, "safety_center unavailable, proxy disabled", t);
            return null;
        }
    }

    @Override
    protected void inject(Object baseInvocation, Object proxyInvocation) {
        replaceSystemService(SERVICE_NAME);
    }

    @Override
    public boolean isBadEnv() {
        return false;
    }

    @Override
    public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
        String name = method.getName();
        if ("isSafetyCenterEnabled".equals(name)) {
            return false;
        }
        try {
            return super.invoke(proxy, method, args);
        } catch (InvocationTargetException e) {
            if (e.getCause() instanceof SecurityException) {
                return defaultValue(method.getReturnType());
            }
            throw e;
        } catch (SecurityException e) {
            return defaultValue(method.getReturnType());
        }
    }

    private static Object defaultValue(Class<?> type) {
        if (type == boolean.class) return false;
        if (type == int.class || type == short.class || type == byte.class) return 0;
        if (type == long.class) return 0L;
        if (type == float.class) return 0f;
        if (type == double.class) return 0d;
        if (type == char.class) return (char) 0;
        return null;
    }
}
