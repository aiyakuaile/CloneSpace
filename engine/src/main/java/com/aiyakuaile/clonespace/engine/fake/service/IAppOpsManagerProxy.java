package com.aiyakuaile.clonespace.engine.fake.service;

import android.app.AppOpsManager;
import android.content.Context;
import android.os.IBinder;

import java.lang.reflect.Method;

import black.android.app.BRAppOpsManager;
import black.android.os.BRServiceManager;
import black.com.android.internal.app.BRIAppOpsServiceStub;
import com.aiyakuaile.clonespace.engine.CloneSpaceCore;
import com.aiyakuaile.clonespace.engine.fake.hook.BinderInvocationStub;
import com.aiyakuaile.clonespace.engine.fake.hook.MethodHook;
import com.aiyakuaile.clonespace.engine.fake.hook.ProxyMethod;
import com.aiyakuaile.clonespace.engine.utils.MethodParameterUtils;
import com.aiyakuaile.clonespace.engine.utils.Slog;


public class IAppOpsManagerProxy extends BinderInvocationStub {
    public IAppOpsManagerProxy() {
        super(BRServiceManager.get().getService(Context.APP_OPS_SERVICE));
    }

    @Override
    protected Object getWho() {
        IBinder call = BRServiceManager.get().getService(Context.APP_OPS_SERVICE);
        return BRIAppOpsServiceStub.get().asInterface(call);
    }

    @Override
    protected void inject(Object baseInvocation, Object proxyInvocation) {
        if (BRAppOpsManager.get(null)._check_mService() != null) {
            AppOpsManager appOpsManager = (AppOpsManager) CloneSpaceCore.getContext().getSystemService(Context.APP_OPS_SERVICE);
            try {
                BRAppOpsManager.get(appOpsManager)._set_mService(getProxyInvocation());
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        replaceSystemService(Context.APP_OPS_SERVICE);
    }

    @Override
    public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
        String methodName = method.getName();
        
        
        
        if (methodName.startsWith("check") || 
            methodName.startsWith("note") || 
            methodName.startsWith("start")) {
            Slog.d(TAG, "AppOps invoke: Bypassing system for " + methodName + ", allowing operation");
            return allowedValue(method, args);
        }
        
        
        if (methodName.startsWith("finish")) {
            Slog.d(TAG, "AppOps invoke: Bypassing system for " + methodName);
            return guardReturn(method, null, "IAppOpsManagerProxy.invoke");
        }
        
        
        try {
            MethodParameterUtils.replaceFirstAppPkg(args);
            MethodParameterUtils.replaceLastUid(args);
            return guardReturn(method, super.invoke(proxy, method, args), "IAppOpsManagerProxy.invoke");
        } catch (SecurityException e) {
            
            Slog.w(TAG, "AppOps invoke: SecurityException caught for " + methodName + ", allowing operation", e);
            return allowedValue(method, args);
        } catch (Exception e) {
            Slog.e(TAG, "AppOps invoke: Error in method " + methodName, e);
            
            return allowedValue(method, args);
        }
    }

    @Override
    public boolean isBadEnv() {
        return false;
    }

    @ProxyMethod("noteProxyOperation")
    public static class NoteProxyOperation extends MethodHook {
        @Override
        protected Object hook(Object who, Method method, Object[] args) throws Throwable {
            return AppOpsManager.MODE_ALLOWED;
        }
    }

    @ProxyMethod("checkPackage")
    public static class CheckPackage extends MethodHook {
        @Override
        protected Object hook(Object who, Method method, Object[] args) throws Throwable {
            
            return AppOpsManager.MODE_ALLOWED;
        }
    }

    @ProxyMethod("checkOperation")
    public static class CheckOperation extends MethodHook {
        @Override
        protected Object hook(Object who, Method method, Object[] args) throws Throwable {
            
            
            Slog.d(TAG, "AppOps CheckOperation: Bypassing system check, allowing operation");
            return AppOpsManager.MODE_ALLOWED;
        }
    }

    
    @ProxyMethod("checkOperationForDevice")
    public static class CheckOperationForDevice extends MethodHook {
        @Override
        protected Object hook(Object who, Method method, Object[] args) throws Throwable {
            
            Slog.d(TAG, "AppOps CheckOperationForDevice: Bypassing system check, allowing operation");
            return AppOpsManager.MODE_ALLOWED;
        }
    }

    @ProxyMethod("noteOperation")
    public static class NoteOperation extends MethodHook {
        @Override
        protected Object hook(Object who, Method method, Object[] args) throws Throwable {
            
            Slog.d(TAG, "AppOps NoteOperation: Bypassing system check, allowing operation");
            return AppOpsManager.MODE_ALLOWED;
        }
    }

    @ProxyMethod("checkOpNoThrow")
    public static class CheckOpNoThrow extends MethodHook {
        @Override
        protected Object hook(Object who, Method method, Object[] args) throws Throwable {
            
            Slog.d(TAG, "AppOps CheckOpNoThrow: Bypassing system check, allowing operation");
            return AppOpsManager.MODE_ALLOWED;
        }
    }

    
    @ProxyMethod("startOp")
    public static class StartOp extends MethodHook {
        @Override
        protected Object hook(Object who, Method method, Object[] args) throws Throwable {
            
            Slog.d(TAG, "AppOps StartOp: Bypassing system check, allowing operation");
            return AppOpsManager.MODE_ALLOWED;
        }
    }

    @ProxyMethod("startOpNoThrow")
    public static class StartOpNoThrow extends MethodHook {
        @Override
        protected Object hook(Object who, Method method, Object[] args) throws Throwable {
            
            Slog.d(TAG, "AppOps StartOpNoThrow: Bypassing system check, allowing operation");
            return AppOpsManager.MODE_ALLOWED;
        }
    }

    
    @ProxyMethod("finishOp")
    public static class FinishOp extends MethodHook {
        @Override
        protected Object hook(Object who, Method method, Object[] args) throws Throwable {
            try {
                int op = (int) args[0];
                String name = getOpPublicName(op);
                if (name != null && isMediaStorageOrAudioOp(name)) {
                    Slog.d(TAG, "AppOps FinishOp: Finishing operation: " + name);
                }
            } catch (Throwable ignored) {
            }
            return null;
        }
    }

    
    @ProxyMethod("noteOp")
    public static class NoteOp extends MethodHook {
        @Override
        protected Object hook(Object who, Method method, Object[] args) throws Throwable {
            try {
                int op = (int) args[0];
                String name = getOpPublicName(op);
                if (name != null && (name.contains("RECORD_AUDIO") || name.contains("AUDIO") || name.contains("MICROPHONE"))) {
                    Slog.d(TAG, "AppOps NoteOp: Allowing RECORD_AUDIO operation: " + name);
                    return AppOpsManager.MODE_ALLOWED;
                }
            } catch (Throwable ignored) {
            }
            return method.invoke(who, args);
        }
    }

    
    @ProxyMethod("noteOpNoThrow")
    public static class NoteOpNoThrow extends MethodHook {
        @Override
        protected Object hook(Object who, Method method, Object[] args) throws Throwable {
            try {
                int op = (int) args[0];
                String name = getOpPublicName(op);
                if (name != null && (name.contains("RECORD_AUDIO") || name.contains("AUDIO") || name.contains("MICROPHONE"))) {
                    Slog.d(TAG, "AppOps NoteOpNoThrow: Allowing RECORD_AUDIO operation: " + name);
                    return AppOpsManager.MODE_ALLOWED;
                }
            } catch (Throwable ignored) {
            }
            return method.invoke(who, args);
        }
    }

    private static boolean isMediaStorageOrAudioOp(String opPublicNameOrStr) {
        if (opPublicNameOrStr == null) return false;
        
        String n = opPublicNameOrStr.toUpperCase();
        return n.contains("READ_MEDIA")
                || n.contains("READ_EXTERNAL_STORAGE")
                || n.contains("RECORD_AUDIO")
                || n.contains("CAPTURE_AUDIO_OUTPUT")
                || n.contains("MODIFY_AUDIO_SETTINGS")
                || n.contains("AUDIO")
                || n.contains("MICROPHONE")
                || n.contains("FOREGROUND_SERVICE")
                || n.contains("SYSTEM_ALERT_WINDOW")
                || n.contains("WRITE_SETTINGS")
                || n.contains("ACCESS_FINE_LOCATION")
                || n.contains("ACCESS_COARSE_LOCATION")
                || n.contains("CAMERA")
                || n.contains("BODY_SENSORS")
                || n.contains("BLUETOOTH_SCAN")
                || n.contains("BLUETOOTH_CONNECT")
                || n.contains("BLUETOOTH_ADVERTISE")
                || n.contains("NEARBY_WIFI_DEVICES")
                || n.contains("POST_NOTIFICATIONS");
    }

    private static String getOpPublicName(int op) {
        try {
            
            java.lang.reflect.Method m = AppOpsManager.class.getMethod("opToPublicName", int.class);
            Object name = m.invoke(null, op);
            return name != null ? name.toString() : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    // MODE_ALLOWED is an int mode; boolean check/note variants mean
    // "allowed" as true, and guardReturn would convert Integer 0 to
    // false (denied) if it were passed through blindly.
    private static Object allowedValue(Method method, Object[] args) {
        if (method.getReturnType() == boolean.class) {
            return true;
        }
        // startOperation/startProxyOperation return SyncNotedAppOp, not an
        // int mode. Answering MODE_ALLOWED here ClassCast-crashes the guest
        // (GMS main process died in a loop from GoogleLocationChimeraService
        // startOpNoThrow, dropping every API connection under YouTube).
        if (method.getReturnType().getName().endsWith("SyncNotedAppOp")) {
            // Construction failure must answer null, never fall through
            // to the int mode below: that is the exact ClassCast that
            // crash-looped GMS before v0.8.39.
            return newSyncNotedAppOp(method, args);
        }
        if (!method.getReturnType().isPrimitive()) {
            // The catch in invoke() routes every method here, including
            // object-returning ones (getOpsForPackage/getPackagesForOps
            // return List<PackageOps>). MODE_ALLOWED as Integer would
            // ClassCast in the guest; answer an empty list / null.
            if (java.util.List.class.isAssignableFrom(method.getReturnType())) {
                return new java.util.ArrayList<>();
            }
            return null;
        }
        return guardReturn(method, AppOpsManager.MODE_ALLOWED,
                "IAppOpsManagerProxy.allowed");
    }

    private static volatile boolean sSyncOpBreadcrumbDone;

    // The v0.8.39 attempt guessed constructor shapes
    // (op, uid, pkg, tag) and used getConstructor: the only public
    // constructor is (opCode, attributionTag) and it hardcodes
    // MODE_IGNORED, while the (opMode, opCode, attributionTag,
    // packageName) constructor is @TestApi and not reflectively
    // reachable on the device. Every shape failed, construction
    // returned null, and the old fallthrough answered the int
    // MODE_ALLOWED -- the ClassCast that killed the GMS main process
    // again on 2026-12-23 (GoogleLocationChimeraService startOpNoThrow,
    // five highpool threads, process died and restarted).
    //
    // Build the object through its public Parcelable CREATOR instead:
    // the parcel layout (flag byte, opMode, opCode, attributionTag,
    // packageName) is generated code that native code also relies on,
    // so it is stable across releases. Fall back to the declared
    // 4-arg constructor, then the public 2-arg constructor with the
    // mode field rewritten, then null (never an int).
    private static Object newSyncNotedAppOp(Method method, Object[] args) {
        Class<?> type = method.getReturnType();
        int op = 0;
        String pkg = null;
        String tag = null;
        boolean sawOp = false;
        if (args != null) {
            java.util.List<String> strings = new java.util.ArrayList<>();
            for (Object arg : args) {
                if (arg instanceof Integer && !sawOp) {
                    // start/noteOperation: (token?, code, uid, pkg, tag, ...)
                    // start/noteProxyOperation: (token?, code, AttributionSource, ...)
                    // The op code is the first int in every variant.
                    op = (Integer) arg;
                    sawOp = true;
                } else if (arg instanceof String) {
                    strings.add((String) arg);
                } else if (arg != null && arg.getClass().getName()
                        .endsWith("AttributionSource")) {
                    tag = invokeStringGetter(arg, "getAttributionTag");
                    pkg = invokeStringGetter(arg, "getPackageName");
                }
            }
            if (pkg == null && strings.size() >= 1) pkg = strings.get(0);
            if (tag == null && strings.size() >= 2) tag = strings.get(1);
        }
        if (op < 0 || op > 1000) op = 0;
        if (pkg == null) {
            try {
                pkg = CloneSpaceCore.getAppConfig() != null
                        ? CloneSpaceCore.getAppConfig().packageName
                        : CloneSpaceCore.getContext().getPackageName();
            } catch (Throwable ignored) {
                pkg = "android";
            }
        }

        Object result = syncOpFromParcel(type, op, tag, pkg);
        String via = "parcel";
        if (result == null) {
            result = syncOpFromDeclaredCtor(type, op, tag, pkg);
            via = "declared-ctor";
        }
        if (result == null) {
            result = syncOpFromPublicCtor(type, op, tag);
            via = "public-ctor";
        }
        if (!sSyncOpBreadcrumbDone) {
            sSyncOpBreadcrumbDone = true;
            try {
                com.aiyakuaile.clonespace.engine.core.log.CloneLog.breadcrumb(
                        "avail SyncNotedAppOp " + method.getName() + " op=" + op
                                + " -> " + (result != null ? via : "FAILED null"));
            } catch (Throwable ignored) {
            }
        }
        return result;
    }

    private static String invokeStringGetter(Object target, String name) {
        try {
            Object value = target.getClass().getMethod(name).invoke(target);
            return value instanceof String ? (String) value : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Object syncOpFromParcel(Class<?> type, int op, String tag, String pkg) {
        android.os.Parcel parcel = null;
        try {
            Object creator = type.getField("CREATOR").get(null);
            if (creator == null) return null;
            parcel = android.os.Parcel.obtain();
            byte flg = 0;
            if (tag != null) flg |= 0x4;
            if (pkg != null) flg |= 0x8;
            parcel.writeByte(flg);
            parcel.writeInt(AppOpsManager.MODE_ALLOWED);
            parcel.writeInt(op);
            if (tag != null) parcel.writeString(tag);
            if (pkg != null) parcel.writeString(pkg);
            parcel.setDataPosition(0);
            Method create = creator.getClass().getMethod(
                    "createFromParcel", android.os.Parcel.class);
            Object result = create.invoke(creator, parcel);
            return type.isInstance(result) ? result : null;
        } catch (Throwable ignored) {
            return null;
        } finally {
            if (parcel != null) parcel.recycle();
        }
    }

    private static Object syncOpFromDeclaredCtor(Class<?> type, int op, String tag, String pkg) {
        try {
            java.lang.reflect.Constructor<?> ctor = type.getDeclaredConstructor(
                    int.class, int.class, String.class, String.class);
            ctor.setAccessible(true);
            return ctor.newInstance(AppOpsManager.MODE_ALLOWED, op, tag, pkg);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Object syncOpFromPublicCtor(Class<?> type, int op, String tag) {
        try {
            Object result = type.getConstructor(int.class, String.class)
                    .newInstance(op, tag);
            // Public constructor hardcodes MODE_IGNORED; rewrite the
            // mode so startOpNoThrow reports MODE_ALLOWED.
            try {
                java.lang.reflect.Field mode = type.getDeclaredField("mOpMode");
                mode.setAccessible(true);
                mode.setInt(result, AppOpsManager.MODE_ALLOWED);
            } catch (Throwable ignored) {
            }
            return result;
        } catch (Throwable ignored) {
            return null;
        }
    }
}
