package black.com.android.internal.telephony;

import com.aiyakuaile.clonespace.reflection.CloneReflection;
import java.lang.Class;
import java.lang.Object;

public class BRITelephonyRegistry {
  public static ITelephonyRegistryStatic getWithException() {
    return CloneReflection.create(ITelephonyRegistryStatic.class, null, true);
  }

  public static ITelephonyRegistryStatic get() {
    return CloneReflection.create(ITelephonyRegistryStatic.class, null, false);
  }

  public static ITelephonyRegistryContext getWithException(final Object caller) {
    return CloneReflection.create(ITelephonyRegistryContext.class, caller, true);
  }

  public static ITelephonyRegistryContext get(final Object caller) {
    return CloneReflection.create(ITelephonyRegistryContext.class, caller, false);
  }

  public static Class getRealClass() {
    return com.aiyakuaile.clonespace.reflection.utils.ClassUtil.classReady(ITelephonyRegistryContext.class);
  }
}
