package black.android.service.persistentdata;

import com.aiyakuaile.clonespace.reflection.CloneReflection;
import java.lang.Class;
import java.lang.Object;

public class BRIPersistentDataBlockService {
  public static IPersistentDataBlockServiceStatic getWithException() {
    return CloneReflection.create(IPersistentDataBlockServiceStatic.class, null, true);
  }

  public static IPersistentDataBlockServiceStatic get() {
    return CloneReflection.create(IPersistentDataBlockServiceStatic.class, null, false);
  }

  public static IPersistentDataBlockServiceContext getWithException(final Object caller) {
    return CloneReflection.create(IPersistentDataBlockServiceContext.class, caller, true);
  }

  public static IPersistentDataBlockServiceContext get(final Object caller) {
    return CloneReflection.create(IPersistentDataBlockServiceContext.class, caller, false);
  }

  public static Class getRealClass() {
    return com.aiyakuaile.clonespace.reflection.utils.ClassUtil.classReady(IPersistentDataBlockServiceContext.class);
  }
}
