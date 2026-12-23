package black.android.os.storage;

import com.aiyakuaile.clonespace.reflection.CloneReflection;
import java.lang.Class;
import java.lang.Object;

public class BRStorageManager {
  public static StorageManagerStatic getWithException() {
    return CloneReflection.create(StorageManagerStatic.class, null, true);
  }

  public static StorageManagerStatic get() {
    return CloneReflection.create(StorageManagerStatic.class, null, false);
  }

  public static StorageManagerContext getWithException(final Object caller) {
    return CloneReflection.create(StorageManagerContext.class, caller, true);
  }

  public static StorageManagerContext get(final Object caller) {
    return CloneReflection.create(StorageManagerContext.class, caller, false);
  }

  public static Class getRealClass() {
    return com.aiyakuaile.clonespace.reflection.utils.ClassUtil.classReady(StorageManagerContext.class);
  }
}
