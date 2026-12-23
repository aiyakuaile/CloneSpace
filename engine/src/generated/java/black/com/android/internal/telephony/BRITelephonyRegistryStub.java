package black.com.android.internal.telephony;

import com.aiyakuaile.clonespace.reflection.CloneReflection;
import java.lang.Class;
import java.lang.Object;

public class BRITelephonyRegistryStub {
  public static ITelephonyRegistryStubStatic getWithException() {
    return CloneReflection.create(ITelephonyRegistryStubStatic.class, null, true);
  }

  public static ITelephonyRegistryStubStatic get() {
    return CloneReflection.create(ITelephonyRegistryStubStatic.class, null, false);
  }

  public static ITelephonyRegistryStubContext getWithException(final Object caller) {
    return CloneReflection.create(ITelephonyRegistryStubContext.class, caller, true);
  }

  public static ITelephonyRegistryStubContext get(final Object caller) {
    return CloneReflection.create(ITelephonyRegistryStubContext.class, caller, false);
  }

  public static Class getRealClass() {
    return com.aiyakuaile.clonespace.reflection.utils.ClassUtil.classReady(ITelephonyRegistryStubContext.class);
  }
}
