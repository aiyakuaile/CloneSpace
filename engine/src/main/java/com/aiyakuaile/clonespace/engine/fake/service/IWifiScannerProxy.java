package com.aiyakuaile.clonespace.engine.fake.service;

import android.content.Context;
import android.os.IBinder;

import java.lang.reflect.Method;

import black.android.os.BRServiceManager;
import com.aiyakuaile.clonespace.engine.fake.hook.BinderInvocationStub;
import com.aiyakuaile.clonespace.engine.utils.Slog;


public class IWifiScannerProxy extends BinderInvocationStub {
    public static final String TAG = "IWifiScannerProxy";

    public IWifiScannerProxy() {
        super(BRServiceManager.get().getService("wifiscanner"));
    }

    @Override
    protected Object getWho() {
        // Was BRIWifiManagerStub (upstream copy-paste): the proxy
        // implemented IWifiManager, so guests fell back to raw
        // transact and no hook/rewrite ever fired. Resolve the real
        // IWifiScanner stub reflectively; on failure return null so
        // the service is left untouched.
        try {
            IBinder binder = BRServiceManager.get().getService("wifiscanner");
            if (binder == null) {
                return null;
            }
            Class<?> stub = Class.forName("android.net.wifi.IWifiScanner$Stub");
            Method asInterface = stub.getMethod("asInterface", IBinder.class);
            return asInterface.invoke(null, binder);
        } catch (Throwable t) {
            Slog.e(TAG, "wifiscanner service unavailable, proxy disabled", t);
            return null;
        }
    }

    @Override
    protected void inject(Object baseInvocation, Object proxyInvocation) {
        replaceSystemService("wifiscanner");
    }

    @Override
    public boolean isBadEnv() {
        return false;
    }
}
