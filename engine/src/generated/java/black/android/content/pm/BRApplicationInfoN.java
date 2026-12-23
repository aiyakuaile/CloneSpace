package black.android.content.pm;

import com.aiyakuaile.clonespace.reflection.CloneReflection;
import java.lang.Class;
import java.lang.Object;

public class BRApplicationInfoN {
  public static ApplicationInfoNStatic getWithException() {
    return CloneReflection.create(ApplicationInfoNStatic.class, null, true);
  }

  public static ApplicationInfoNStatic get() {
    return CloneReflection.create(ApplicationInfoNStatic.class, null, false);
  }

  public static ApplicationInfoNContext getWithException(final Object caller) {
    return CloneReflection.create(ApplicationInfoNContext.class, caller, true);
  }

  public static ApplicationInfoNContext get(final Object caller) {
    return CloneReflection.create(ApplicationInfoNContext.class, caller, false);
  }

  public static Class getRealClass() {
    return com.aiyakuaile.clonespace.reflection.utils.ClassUtil.classReady(ApplicationInfoNContext.class);
  }
}
