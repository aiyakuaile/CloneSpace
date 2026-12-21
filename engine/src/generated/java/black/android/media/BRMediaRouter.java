package black.android.media;

import com.aiyakuaile.clonespace.reflection.CloneReflection;
import java.lang.Class;
import java.lang.Object;

public class BRMediaRouter {
  public static MediaRouterStatic getWithException() {
    return CloneReflection.create(MediaRouterStatic.class, null, true);
  }

  public static MediaRouterStatic get() {
    return CloneReflection.create(MediaRouterStatic.class, null, false);
  }

  public static MediaRouterContext getWithException(final Object caller) {
    return CloneReflection.create(MediaRouterContext.class, caller, true);
  }

  public static MediaRouterContext get(final Object caller) {
    return CloneReflection.create(MediaRouterContext.class, caller, false);
  }

  public static Class getRealClass() {
    return com.aiyakuaile.clonespace.reflection.utils.ClassUtil.classReady(MediaRouterContext.class);
  }
}
