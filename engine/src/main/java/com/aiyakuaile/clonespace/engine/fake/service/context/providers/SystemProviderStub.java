package com.aiyakuaile.clonespace.engine.fake.service.context.providers;

import android.database.MatrixCursor;
import android.net.Uri;
import android.os.Bundle;
import android.os.IInterface;

import java.lang.reflect.Method;

import black.android.content.BRAttributionSource;
import com.aiyakuaile.clonespace.engine.CloneSpaceCore;
import com.aiyakuaile.clonespace.engine.core.device.DeviceProfileManager;
import com.aiyakuaile.clonespace.engine.fake.hook.ClassInvocationStub;
import com.aiyakuaile.clonespace.engine.utils.compat.ContextCompat;


public class SystemProviderStub extends ClassInvocationStub implements BContentProvider {
    private IInterface mBase;

    @Override
    public IInterface wrapper(IInterface contentProviderProxy, String appPkg) {
        mBase = contentProviderProxy;
        injectHook();
        return (IInterface) getProxyInvocation();
    }

    @Override
    protected Object getWho() {
        return mBase;
    }

    @Override
    protected void inject(Object baseInvocation, Object proxyInvocation) {

    }

    @Override
    protected void onBindMethod() {

    }

    @Override
    public boolean isBadEnv() {
        return false;
    }

    @Override
    public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
        if ("asBinder".equals(method.getName())) {
            return method.invoke(mBase, args);
        }
        
        String methodName = method.getName();
        
        
        
        if ("call".equals(methodName)) {
            // Settings.Secure.ANDROID_ID: provider call "GET_secure" with
            // arg "android_id" (argument positions vary by Android version).
            if (isAndroidIdCall(args)) {
                Bundle bundle = new Bundle();
                bundle.putString("value", DeviceProfileManager.current().androidId);
                return bundle;
            }
            
            if (args != null) {
                Class<?> attributionSourceClass = BRAttributionSource.getRealClass();
                for (int i = 0; i < args.length; i++) {
                    Object arg = args[i];
                    
                    if (arg != null && attributionSourceClass != null && 
                            arg.getClass().getName().equals(attributionSourceClass.getName())) {
                        ContextCompat.fixAttributionSourceState(arg, CloneSpaceCore.getHostUid());
                    }
                }
            }
            return method.invoke(mBase, args);
        }
        
        
        if ("query".equals(methodName) && isAndroidIdQuery(args)) {
            MatrixCursor cursor = new MatrixCursor(new String[]{"name", "value"});
            cursor.addRow(new Object[]{"android_id", DeviceProfileManager.current().androidId});
            return cursor;
        }

        if (args != null && args.length > 0) {
            Object arg = args[0];
            if (arg instanceof String) {
                String authority = (String) arg;
                
                if (!isSystemProviderAuthority(authority)) {
                    args[0] = CloneSpaceCore.getHostPkg();
                }
            } else if (arg != null) {
                Class<?> attrSourceClass = BRAttributionSource.getRealClass();
                
                if (attrSourceClass != null && arg.getClass().getName().equals(attrSourceClass.getName())) {
                    ContextCompat.fixAttributionSourceState(arg, CloneSpaceCore.getHostUid());
                }
            }
        }
        return method.invoke(mBase, args);
    }

    private boolean isAndroidIdCall(Object[] args) {
        if (args == null) return false;
        boolean secureGet = false;
        boolean androidId = false;
        for (Object arg : args) {
            if (arg instanceof String) {
                String value = (String) arg;
                if ("android_id".equals(value)) {
                    androidId = true;
                } else if (value.startsWith("GET_secure") || value.startsWith("GET_ssaid")) {
                    secureGet = true;
                }
            }
        }
        return secureGet && androidId;
    }

    private boolean isAndroidIdQuery(Object[] args) {
        if (args == null) return false;
        for (Object arg : args) {
            if (arg instanceof Uri) {
                String path = ((Uri) arg).getPath();
                if (path != null && path.endsWith("/secure/android_id")) {
                    return true;
                }
            }
        }
        return false;
    }

    private boolean isSystemProviderAuthority(String authority) {
        if (authority == null) return false;
        
        return authority.equals("settings") || 
               authority.equals("media") || 
               authority.equals("downloads") || 
               authority.equals("contacts") || 
               authority.equals("call_log") || 
               authority.equals("telephony") || 
               authority.equals("calendar") || 
               authority.equals("browser") || 
               authority.equals("user_dictionary") || 
               authority.equals("applications") ||
               authority.startsWith("com.android.") ||
               authority.startsWith("android.");
    }
}
