package com.aiyakuaile.clonespace.engine.core.system.pm.installer;

import com.aiyakuaile.clonespace.engine.core.system.pm.BPackageSettings;
import com.aiyakuaile.clonespace.engine.entity.pm.InstallOption;


public interface Executor {
    public static final String TAG = "InstallExecutor";

    int exec(BPackageSettings ps, InstallOption option, int userId);
}
