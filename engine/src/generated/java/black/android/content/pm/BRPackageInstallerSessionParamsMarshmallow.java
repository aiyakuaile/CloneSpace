package black.android.content.pm;

import com.aiyakuaile.clonespace.reflection.CloneReflection;
import java.lang.Class;
import java.lang.Object;

public class BRPackageInstallerSessionParamsMarshmallow {
  public static PackageInstallerSessionParamsMarshmallowStatic getWithException() {
    return CloneReflection.create(PackageInstallerSessionParamsMarshmallowStatic.class, null, true);
  }

  public static PackageInstallerSessionParamsMarshmallowStatic get() {
    return CloneReflection.create(PackageInstallerSessionParamsMarshmallowStatic.class, null, false);
  }

  public static PackageInstallerSessionParamsMarshmallowContext getWithException(
      final Object caller) {
    return CloneReflection.create(PackageInstallerSessionParamsMarshmallowContext.class, caller, true);
  }

  public static PackageInstallerSessionParamsMarshmallowContext get(final Object caller) {
    return CloneReflection.create(PackageInstallerSessionParamsMarshmallowContext.class, caller, false);
  }

  public static Class getRealClass() {
    return com.aiyakuaile.clonespace.reflection.utils.ClassUtil.classReady(PackageInstallerSessionParamsMarshmallowContext.class);
  }
}
