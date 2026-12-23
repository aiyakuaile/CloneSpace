package black.android.content.pm;

import com.aiyakuaile.clonespace.reflection.CloneReflection;
import java.lang.Class;
import java.lang.Object;

public class BRApplicationInfoL {
  public static ApplicationInfoLStatic getWithException() {
    return CloneReflection.create(ApplicationInfoLStatic.class, null, true);
  }

  public static ApplicationInfoLStatic get() {
    return CloneReflection.create(ApplicationInfoLStatic.class, null, false);
  }

  public static ApplicationInfoLContext getWithException(final Object caller) {
    return CloneReflection.create(ApplicationInfoLContext.class, caller, true);
  }

  public static ApplicationInfoLContext get(final Object caller) {
    return CloneReflection.create(ApplicationInfoLContext.class, caller, false);
  }

  public static Class getRealClass() {
    return com.aiyakuaile.clonespace.reflection.utils.ClassUtil.classReady(ApplicationInfoLContext.class);
  }
}
