package black.android.app.backup;

import com.aiyakuaile.clonespace.reflection.CloneReflection;
import java.lang.Class;
import java.lang.Object;

public class BRIBackupManagerStub {
  public static IBackupManagerStubStatic getWithException() {
    return CloneReflection.create(IBackupManagerStubStatic.class, null, true);
  }

  public static IBackupManagerStubStatic get() {
    return CloneReflection.create(IBackupManagerStubStatic.class, null, false);
  }

  public static IBackupManagerStubContext getWithException(final Object caller) {
    return CloneReflection.create(IBackupManagerStubContext.class, caller, true);
  }

  public static IBackupManagerStubContext get(final Object caller) {
    return CloneReflection.create(IBackupManagerStubContext.class, caller, false);
  }

  public static Class getRealClass() {
    return com.aiyakuaile.clonespace.reflection.utils.ClassUtil.classReady(IBackupManagerStubContext.class);
  }
}
