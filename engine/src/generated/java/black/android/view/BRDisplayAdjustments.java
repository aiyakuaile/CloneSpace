package black.android.view;

import com.aiyakuaile.clonespace.reflection.CloneReflection;
import java.lang.Class;
import java.lang.Object;

public class BRDisplayAdjustments {
  public static DisplayAdjustmentsStatic getWithException() {
    return CloneReflection.create(DisplayAdjustmentsStatic.class, null, true);
  }

  public static DisplayAdjustmentsStatic get() {
    return CloneReflection.create(DisplayAdjustmentsStatic.class, null, false);
  }

  public static DisplayAdjustmentsContext getWithException(final Object caller) {
    return CloneReflection.create(DisplayAdjustmentsContext.class, caller, true);
  }

  public static DisplayAdjustmentsContext get(final Object caller) {
    return CloneReflection.create(DisplayAdjustmentsContext.class, caller, false);
  }

  public static Class getRealClass() {
    return com.aiyakuaile.clonespace.reflection.utils.ClassUtil.classReady(DisplayAdjustmentsContext.class);
  }
}
