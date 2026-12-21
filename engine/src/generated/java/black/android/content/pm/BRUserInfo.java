package black.android.content.pm;

import com.aiyakuaile.clonespace.reflection.CloneReflection;
import java.lang.Class;
import java.lang.Object;

public class BRUserInfo {
  public static UserInfoStatic getWithException() {
    return CloneReflection.create(UserInfoStatic.class, null, true);
  }

  public static UserInfoStatic get() {
    return CloneReflection.create(UserInfoStatic.class, null, false);
  }

  public static UserInfoContext getWithException(final Object caller) {
    return CloneReflection.create(UserInfoContext.class, caller, true);
  }

  public static UserInfoContext get(final Object caller) {
    return CloneReflection.create(UserInfoContext.class, caller, false);
  }

  public static Class getRealClass() {
    return com.aiyakuaile.clonespace.reflection.utils.ClassUtil.classReady(UserInfoContext.class);
  }
}
