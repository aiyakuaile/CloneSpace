package black.com.android.internal.telecom;

import com.aiyakuaile.clonespace.reflection.CloneReflection;
import java.lang.Class;
import java.lang.Object;

public class BRITelecomService {
  public static ITelecomServiceStatic getWithException() {
    return CloneReflection.create(ITelecomServiceStatic.class, null, true);
  }

  public static ITelecomServiceStatic get() {
    return CloneReflection.create(ITelecomServiceStatic.class, null, false);
  }

  public static ITelecomServiceContext getWithException(final Object caller) {
    return CloneReflection.create(ITelecomServiceContext.class, caller, true);
  }

  public static ITelecomServiceContext get(final Object caller) {
    return CloneReflection.create(ITelecomServiceContext.class, caller, false);
  }

  public static Class getRealClass() {
    return com.aiyakuaile.clonespace.reflection.utils.ClassUtil.classReady(ITelecomServiceContext.class);
  }
}
