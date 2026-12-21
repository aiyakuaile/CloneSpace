package black.android.content.pm;

import com.aiyakuaile.clonespace.reflection.CloneReflection;
import java.lang.Class;
import java.lang.Object;

public class BRPackageParserPermissionGroup {
  public static PackageParserPermissionGroupStatic getWithException() {
    return CloneReflection.create(PackageParserPermissionGroupStatic.class, null, true);
  }

  public static PackageParserPermissionGroupStatic get() {
    return CloneReflection.create(PackageParserPermissionGroupStatic.class, null, false);
  }

  public static PackageParserPermissionGroupContext getWithException(final Object caller) {
    return CloneReflection.create(PackageParserPermissionGroupContext.class, caller, true);
  }

  public static PackageParserPermissionGroupContext get(final Object caller) {
    return CloneReflection.create(PackageParserPermissionGroupContext.class, caller, false);
  }

  public static Class getRealClass() {
    return com.aiyakuaile.clonespace.reflection.utils.ClassUtil.classReady(PackageParserPermissionGroupContext.class);
  }
}
