package black.android.app;

import com.aiyakuaile.clonespace.reflection.CloneReflection;
import java.lang.Class;
import java.lang.Object;

public class BRLoadedApkKitkat {
  public static LoadedApkKitkatStatic getWithException() {
    return CloneReflection.create(LoadedApkKitkatStatic.class, null, true);
  }

  public static LoadedApkKitkatStatic get() {
    return CloneReflection.create(LoadedApkKitkatStatic.class, null, false);
  }

  public static LoadedApkKitkatContext getWithException(final Object caller) {
    return CloneReflection.create(LoadedApkKitkatContext.class, caller, true);
  }

  public static LoadedApkKitkatContext get(final Object caller) {
    return CloneReflection.create(LoadedApkKitkatContext.class, caller, false);
  }

  public static Class getRealClass() {
    return com.aiyakuaile.clonespace.reflection.utils.ClassUtil.classReady(LoadedApkKitkatContext.class);
  }
}
