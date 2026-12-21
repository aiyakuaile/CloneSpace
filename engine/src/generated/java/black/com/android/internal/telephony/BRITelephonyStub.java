package black.com.android.internal.telephony;

import com.aiyakuaile.clonespace.reflection.CloneReflection;
import java.lang.Class;
import java.lang.Object;

public class BRITelephonyStub {
  public static ITelephonyStubStatic getWithException() {
    return CloneReflection.create(ITelephonyStubStatic.class, null, true);
  }

  public static ITelephonyStubStatic get() {
    return CloneReflection.create(ITelephonyStubStatic.class, null, false);
  }

  public static ITelephonyStubContext getWithException(final Object caller) {
    return CloneReflection.create(ITelephonyStubContext.class, caller, true);
  }

  public static ITelephonyStubContext get(final Object caller) {
    return CloneReflection.create(ITelephonyStubContext.class, caller, false);
  }

  public static Class getRealClass() {
    return com.aiyakuaile.clonespace.reflection.utils.ClassUtil.classReady(ITelephonyStubContext.class);
  }
}
