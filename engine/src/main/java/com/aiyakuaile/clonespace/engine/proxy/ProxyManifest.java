package com.aiyakuaile.clonespace.engine.proxy;

import java.util.Locale;

import com.aiyakuaile.clonespace.engine.CloneSpaceCore;


public class ProxyManifest {
    public static final int FREE_COUNT = 50;

    public static boolean isProxy(String msg) {
        return getBindProvider().equals(msg) || msg.contains("proxy_content_provider_");
    }

    public static String getBindProvider() {
        return CloneSpaceCore.getHostPkg() + ".clonespace.SystemCallProvider";
    }

    public static String getProxyAuthorities(int index) {
        return String.format(Locale.CHINA, "%s.proxy_content_provider_%d", CloneSpaceCore.getHostPkg(), index);
    }

    public static String getProxyPendingActivity(int index) {
        return String.format(Locale.CHINA, "com.aiyakuaile.clonespace.engine.proxy.ProxyPendingActivity$P%d", index);
    }

    public static String getProxyActivity(int index) {
        return String.format(Locale.CHINA, "com.aiyakuaile.clonespace.engine.proxy.ProxyActivity$P%d", index);
    }

    public static String TransparentProxyActivity(int index) {
        return String.format(Locale.CHINA, "com.aiyakuaile.clonespace.engine.proxy.TransparentProxyActivity$P%d", index);
    }

    public static String getProxyService(int index) {
        return String.format(Locale.CHINA, "com.aiyakuaile.clonespace.engine.proxy.ProxyService$P%d", index);
    }

    public static String getProxyJobService(int index) {
        return String.format(Locale.CHINA, "com.aiyakuaile.clonespace.engine.proxy.ProxyJobService$P%d", index);
    }

    public static String getProxyFileProvider() {
        return CloneSpaceCore.getHostPkg() + ".clonespace.FileProvider";
    }

    public static String getProxyReceiver() {
        return CloneSpaceCore.getHostPkg() + ".stub_receiver";
    }

    public static String getProcessName(int bPid) {
        return CloneSpaceCore.getHostPkg() + ":p" + bPid;
    }
}
