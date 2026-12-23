package black.android.os;

import com.aiyakuaile.clonespace.reflection.CloneReflection;
import java.lang.Class;
import java.lang.Object;

public class BRUserHandle {
  public static UserHandleStatic getWithException() {
    return CloneReflection.create(UserHandleStatic.class, null, true);
  }

  public static UserHandleStatic get() {
    return CloneReflection.create(UserHandleStatic.class, null, false);
  }

  public static UserHandleContext getWithException(final Object caller) {
    return CloneReflection.create(UserHandleContext.class, caller, true);
  }

  public static UserHandleContext get(final Object caller) {
    return CloneReflection.create(UserHandleContext.class, caller, false);
  }

  public static Class getRealClass() {
    return com.aiyakuaile.clonespace.reflection.utils.ClassUtil.classReady(UserHandleContext.class);
  }
}
