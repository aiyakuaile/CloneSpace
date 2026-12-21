package black.android.content.pm;

import com.aiyakuaile.clonespace.reflection.CloneReflection;
import java.lang.Class;
import java.lang.Object;

public class BRPackageParserMarshmallow {
  public static PackageParserMarshmallowStatic getWithException() {
    return CloneReflection.create(PackageParserMarshmallowStatic.class, null, true);
  }

  public static PackageParserMarshmallowStatic get() {
    return CloneReflection.create(PackageParserMarshmallowStatic.class, null, false);
  }

  public static PackageParserMarshmallowContext getWithException(final Object caller) {
    return CloneReflection.create(PackageParserMarshmallowContext.class, caller, true);
  }

  public static PackageParserMarshmallowContext get(final Object caller) {
    return CloneReflection.create(PackageParserMarshmallowContext.class, caller, false);
  }

  public static Class getRealClass() {
    return com.aiyakuaile.clonespace.reflection.utils.ClassUtil.classReady(PackageParserMarshmallowContext.class);
  }
}
