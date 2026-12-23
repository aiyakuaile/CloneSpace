package black.android.hardware.display;

import com.aiyakuaile.clonespace.reflection.CloneReflection;
import java.lang.Class;
import java.lang.Object;

public class BRIDisplayManager {
  public static IDisplayManagerStatic getWithException() {
    return CloneReflection.create(IDisplayManagerStatic.class, null, true);
  }

  public static IDisplayManagerStatic get() {
    return CloneReflection.create(IDisplayManagerStatic.class, null, false);
  }

  public static IDisplayManagerContext getWithException(final Object caller) {
    return CloneReflection.create(IDisplayManagerContext.class, caller, true);
  }

  public static IDisplayManagerContext get(final Object caller) {
    return CloneReflection.create(IDisplayManagerContext.class, caller, false);
  }

  public static Class getRealClass() {
    return com.aiyakuaile.clonespace.reflection.utils.ClassUtil.classReady(IDisplayManagerContext.class);
  }
}
