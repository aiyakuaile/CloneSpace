package black.android.content.pm;

import com.aiyakuaile.clonespace.reflection.CloneReflection;
import java.lang.Class;
import java.lang.Object;

public class BRIShortcutService {
  public static IShortcutServiceStatic getWithException() {
    return CloneReflection.create(IShortcutServiceStatic.class, null, true);
  }

  public static IShortcutServiceStatic get() {
    return CloneReflection.create(IShortcutServiceStatic.class, null, false);
  }

  public static IShortcutServiceContext getWithException(final Object caller) {
    return CloneReflection.create(IShortcutServiceContext.class, caller, true);
  }

  public static IShortcutServiceContext get(final Object caller) {
    return CloneReflection.create(IShortcutServiceContext.class, caller, false);
  }

  public static Class getRealClass() {
    return com.aiyakuaile.clonespace.reflection.utils.ClassUtil.classReady(IShortcutServiceContext.class);
  }
}
