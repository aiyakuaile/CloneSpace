package black.android.content.pm;

import com.aiyakuaile.clonespace.reflection.CloneReflection;
import java.lang.Class;
import java.lang.Object;

public class BRPackageManager {
  public static PackageManagerStatic getWithException() {
    return CloneReflection.create(PackageManagerStatic.class, null, true);
  }

  public static PackageManagerStatic get() {
    return CloneReflection.create(PackageManagerStatic.class, null, false);
  }

  public static PackageManagerContext getWithException(final Object caller) {
    return CloneReflection.create(PackageManagerContext.class, caller, true);
  }

  public static PackageManagerContext get(final Object caller) {
    return CloneReflection.create(PackageManagerContext.class, caller, false);
  }

  public static Class getRealClass() {
    return com.aiyakuaile.clonespace.reflection.utils.ClassUtil.classReady(PackageManagerContext.class);
  }
}
