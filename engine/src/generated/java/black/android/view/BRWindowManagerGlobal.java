package black.android.view;

import com.aiyakuaile.clonespace.reflection.CloneReflection;
import java.lang.Class;
import java.lang.Object;

public class BRWindowManagerGlobal {
  public static WindowManagerGlobalStatic getWithException() {
    return CloneReflection.create(WindowManagerGlobalStatic.class, null, true);
  }

  public static WindowManagerGlobalStatic get() {
    return CloneReflection.create(WindowManagerGlobalStatic.class, null, false);
  }

  public static WindowManagerGlobalContext getWithException(final Object caller) {
    return CloneReflection.create(WindowManagerGlobalContext.class, caller, true);
  }

  public static WindowManagerGlobalContext get(final Object caller) {
    return CloneReflection.create(WindowManagerGlobalContext.class, caller, false);
  }

  public static Class getRealClass() {
    return com.aiyakuaile.clonespace.reflection.utils.ClassUtil.classReady(WindowManagerGlobalContext.class);
  }
}
