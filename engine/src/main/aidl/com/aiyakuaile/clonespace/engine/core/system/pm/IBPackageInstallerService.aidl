// IBPackageInstallerService.aidl
package com.aiyakuaile.clonespace.engine.core.system.pm;

import com.aiyakuaile.clonespace.engine.core.system.pm.BPackageSettings;
import com.aiyakuaile.clonespace.engine.entity.pm.InstallOption;

// Declare any non-default types here with import statements

interface IBPackageInstallerService {
    int installPackageAsUser(in BPackageSettings ps, int userId);
    int uninstallPackageAsUser(in BPackageSettings ps, boolean removeApp, int userId);
    int clearPackage(in BPackageSettings ps, int userId);
    int updatePackage(in BPackageSettings ps);
}
