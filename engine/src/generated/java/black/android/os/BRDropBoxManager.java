package black.android.os;

import com.aiyakuaile.clonespace.reflection.CloneReflection;
import java.lang.Class;
import java.lang.Object;

public class BRDropBoxManager {
  public static DropBoxManagerStatic getWithException() {
    return CloneReflection.create(DropBoxManagerStatic.class, null, true);
  }

  public static DropBoxManagerStatic get() {
    return CloneReflection.create(DropBoxManagerStatic.class, null, false);
  }

  public static DropBoxManagerContext getWithException(final Object caller) {
    return CloneReflection.create(DropBoxManagerContext.class, caller, true);
  }

  public static DropBoxManagerContext get(final Object caller) {
    return CloneReflection.create(DropBoxManagerContext.class, caller, false);
  }

  public static Class getRealClass() {
    return com.aiyakuaile.clonespace.reflection.utils.ClassUtil.classReady(DropBoxManagerContext.class);
  }
}
