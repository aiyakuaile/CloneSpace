package black.android.content.pm;

import com.aiyakuaile.clonespace.reflection.CloneReflection;
import java.lang.Class;
import java.lang.Object;

public class BRPackageInstallerSessionInfo {
  public static PackageInstallerSessionInfoStatic getWithException() {
    return CloneReflection.create(PackageInstallerSessionInfoStatic.class, null, true);
  }

  public static PackageInstallerSessionInfoStatic get() {
    return CloneReflection.create(PackageInstallerSessionInfoStatic.class, null, false);
  }

  public static PackageInstallerSessionInfoContext getWithException(final Object caller) {
    return CloneReflection.create(PackageInstallerSessionInfoContext.class, caller, true);
  }

  public static PackageInstallerSessionInfoContext get(final Object caller) {
    return CloneReflection.create(PackageInstallerSessionInfoContext.class, caller, false);
  }

  public static Class getRealClass() {
    return com.aiyakuaile.clonespace.reflection.utils.ClassUtil.classReady(PackageInstallerSessionInfoContext.class);
  }
}
