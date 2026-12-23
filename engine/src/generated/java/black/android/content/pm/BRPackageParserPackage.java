package black.android.content.pm;

import com.aiyakuaile.clonespace.reflection.CloneReflection;
import java.lang.Class;
import java.lang.Object;

public class BRPackageParserPackage {
  public static PackageParserPackageStatic getWithException() {
    return CloneReflection.create(PackageParserPackageStatic.class, null, true);
  }

  public static PackageParserPackageStatic get() {
    return CloneReflection.create(PackageParserPackageStatic.class, null, false);
  }

  public static PackageParserPackageContext getWithException(final Object caller) {
    return CloneReflection.create(PackageParserPackageContext.class, caller, true);
  }

  public static PackageParserPackageContext get(final Object caller) {
    return CloneReflection.create(PackageParserPackageContext.class, caller, false);
  }

  public static Class getRealClass() {
    return com.aiyakuaile.clonespace.reflection.utils.ClassUtil.classReady(PackageParserPackageContext.class);
  }
}
