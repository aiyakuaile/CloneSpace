package black.android.app;

import com.aiyakuaile.clonespace.reflection.CloneReflection;
import java.lang.Class;
import java.lang.Object;

public class BRActivityThreadCreateServiceData {
  public static ActivityThreadCreateServiceDataStatic getWithException() {
    return CloneReflection.create(ActivityThreadCreateServiceDataStatic.class, null, true);
  }

  public static ActivityThreadCreateServiceDataStatic get() {
    return CloneReflection.create(ActivityThreadCreateServiceDataStatic.class, null, false);
  }

  public static ActivityThreadCreateServiceDataContext getWithException(final Object caller) {
    return CloneReflection.create(ActivityThreadCreateServiceDataContext.class, caller, true);
  }

  public static ActivityThreadCreateServiceDataContext get(final Object caller) {
    return CloneReflection.create(ActivityThreadCreateServiceDataContext.class, caller, false);
  }

  public static Class getRealClass() {
    return com.aiyakuaile.clonespace.reflection.utils.ClassUtil.classReady(ActivityThreadCreateServiceDataContext.class);
  }
}
