package black.android.content;

import com.aiyakuaile.clonespace.reflection.CloneReflection;
import java.lang.Class;
import java.lang.Object;

public class BRIContentService {
  public static IContentServiceStatic getWithException() {
    return CloneReflection.create(IContentServiceStatic.class, null, true);
  }

  public static IContentServiceStatic get() {
    return CloneReflection.create(IContentServiceStatic.class, null, false);
  }

  public static IContentServiceContext getWithException(final Object caller) {
    return CloneReflection.create(IContentServiceContext.class, caller, true);
  }

  public static IContentServiceContext get(final Object caller) {
    return CloneReflection.create(IContentServiceContext.class, caller, false);
  }

  public static Class getRealClass() {
    return com.aiyakuaile.clonespace.reflection.utils.ClassUtil.classReady(IContentServiceContext.class);
  }
}
