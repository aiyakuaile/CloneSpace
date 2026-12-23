package black.android.os;

import com.aiyakuaile.clonespace.reflection.CloneReflection;
import java.lang.Class;
import java.lang.Object;

public class BRParcel {
  public static ParcelStatic getWithException() {
    return CloneReflection.create(ParcelStatic.class, null, true);
  }

  public static ParcelStatic get() {
    return CloneReflection.create(ParcelStatic.class, null, false);
  }

  public static ParcelContext getWithException(final Object caller) {
    return CloneReflection.create(ParcelContext.class, caller, true);
  }

  public static ParcelContext get(final Object caller) {
    return CloneReflection.create(ParcelContext.class, caller, false);
  }

  public static Class getRealClass() {
    return com.aiyakuaile.clonespace.reflection.utils.ClassUtil.classReady(ParcelContext.class);
  }
}
