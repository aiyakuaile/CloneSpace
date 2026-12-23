package com.aiyakuaile.clonespace.engine.fake;

import com.aiyakuaile.clonespace.engine.jnihook.ReflectCore;


public class FakeCore {
    public static void init() {
        ReflectCore.set(android.app.ActivityThread.class);
    }
}
