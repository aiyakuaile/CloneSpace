package black.android.os;

import com.aiyakuaile.clonespace.reflection.CloneReflection;
import java.lang.Class;
import java.lang.Object;

public class BRIUserManagerStub {
  public static IUserManagerStubStatic getWithException() {
    return CloneReflection.create(IUserManagerStubStatic.class, null, true);
  }

  public static IUserManagerStubStatic get() {
    return CloneReflection.create(IUserManagerStubStatic.class, null, false);
  }

  public static IUserManagerStubContext getWithException(final Object caller) {
    return CloneReflection.create(IUserManagerStubContext.class, caller, true);
  }

  public static IUserManagerStubContext get(final Object caller) {
    return CloneReflection.create(IUserManagerStubContext.class, caller, false);
  }

  public static Class getRealClass() {
    return com.aiyakuaile.clonespace.reflection.utils.ClassUtil.classReady(IUserManagerStubContext.class);
  }
}
