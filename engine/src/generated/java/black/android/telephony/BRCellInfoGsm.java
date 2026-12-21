package black.android.telephony;

import com.aiyakuaile.clonespace.reflection.CloneReflection;
import java.lang.Class;
import java.lang.Object;

public class BRCellInfoGsm {
  public static CellInfoGsmStatic getWithException() {
    return CloneReflection.create(CellInfoGsmStatic.class, null, true);
  }

  public static CellInfoGsmStatic get() {
    return CloneReflection.create(CellInfoGsmStatic.class, null, false);
  }

  public static CellInfoGsmContext getWithException(final Object caller) {
    return CloneReflection.create(CellInfoGsmContext.class, caller, true);
  }

  public static CellInfoGsmContext get(final Object caller) {
    return CloneReflection.create(CellInfoGsmContext.class, caller, false);
  }

  public static Class getRealClass() {
    return com.aiyakuaile.clonespace.reflection.utils.ClassUtil.classReady(CellInfoGsmContext.class);
  }
}
