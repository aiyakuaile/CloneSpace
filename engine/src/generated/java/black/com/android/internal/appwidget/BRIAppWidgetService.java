package black.com.android.internal.appwidget;

import com.aiyakuaile.clonespace.reflection.CloneReflection;
import java.lang.Class;
import java.lang.Object;

public class BRIAppWidgetService {
  public static IAppWidgetServiceStatic getWithException() {
    return CloneReflection.create(IAppWidgetServiceStatic.class, null, true);
  }

  public static IAppWidgetServiceStatic get() {
    return CloneReflection.create(IAppWidgetServiceStatic.class, null, false);
  }

  public static IAppWidgetServiceContext getWithException(final Object caller) {
    return CloneReflection.create(IAppWidgetServiceContext.class, caller, true);
  }

  public static IAppWidgetServiceContext get(final Object caller) {
    return CloneReflection.create(IAppWidgetServiceContext.class, caller, false);
  }

  public static Class getRealClass() {
    return com.aiyakuaile.clonespace.reflection.utils.ClassUtil.classReady(IAppWidgetServiceContext.class);
  }
}
