package black.android.net.wifi;

import com.aiyakuaile.clonespace.reflection.CloneReflection;
import java.lang.Class;
import java.lang.Object;

public class BRWifiManager {
  public static WifiManagerStatic getWithException() {
    return CloneReflection.create(WifiManagerStatic.class, null, true);
  }

  public static WifiManagerStatic get() {
    return CloneReflection.create(WifiManagerStatic.class, null, false);
  }

  public static WifiManagerContext getWithException(final Object caller) {
    return CloneReflection.create(WifiManagerContext.class, caller, true);
  }

  public static WifiManagerContext get(final Object caller) {
    return CloneReflection.create(WifiManagerContext.class, caller, false);
  }

  public static Class getRealClass() {
    return com.aiyakuaile.clonespace.reflection.utils.ClassUtil.classReady(WifiManagerContext.class);
  }
}
