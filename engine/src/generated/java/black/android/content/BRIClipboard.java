package black.android.content;

import com.aiyakuaile.clonespace.reflection.CloneReflection;
import java.lang.Class;
import java.lang.Object;

public class BRIClipboard {
  public static IClipboardStatic getWithException() {
    return CloneReflection.create(IClipboardStatic.class, null, true);
  }

  public static IClipboardStatic get() {
    return CloneReflection.create(IClipboardStatic.class, null, false);
  }

  public static IClipboardContext getWithException(final Object caller) {
    return CloneReflection.create(IClipboardContext.class, caller, true);
  }

  public static IClipboardContext get(final Object caller) {
    return CloneReflection.create(IClipboardContext.class, caller, false);
  }

  public static Class getRealClass() {
    return com.aiyakuaile.clonespace.reflection.utils.ClassUtil.classReady(IClipboardContext.class);
  }
}
