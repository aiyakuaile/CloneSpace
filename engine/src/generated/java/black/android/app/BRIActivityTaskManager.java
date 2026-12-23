package black.android.app;

import com.aiyakuaile.clonespace.reflection.CloneReflection;
import java.lang.Class;
import java.lang.Object;

public class BRIActivityTaskManager {
  public static IActivityTaskManagerStatic getWithException() {
    return CloneReflection.create(IActivityTaskManagerStatic.class, null, true);
  }

  public static IActivityTaskManagerStatic get() {
    return CloneReflection.create(IActivityTaskManagerStatic.class, null, false);
  }

  public static IActivityTaskManagerContext getWithException(final Object caller) {
    return CloneReflection.create(IActivityTaskManagerContext.class, caller, true);
  }

  public static IActivityTaskManagerContext get(final Object caller) {
    return CloneReflection.create(IActivityTaskManagerContext.class, caller, false);
  }

  public static Class getRealClass() {
    return com.aiyakuaile.clonespace.reflection.utils.ClassUtil.classReady(IActivityTaskManagerContext.class);
  }
}
