package black.android.app;

import com.aiyakuaile.clonespace.reflection.annotation.BClassNameNotProcess;
import com.aiyakuaile.clonespace.reflection.annotation.BFieldCheckNotProcess;
import com.aiyakuaile.clonespace.reflection.annotation.BFieldNotProcess;
import com.aiyakuaile.clonespace.reflection.annotation.BFieldSetNotProcess;
import java.lang.Object;
import java.lang.reflect.Field;

@BClassNameNotProcess("android.app.LoadedApk")
public interface LoadedApkICSContext {
  @BFieldSetNotProcess
  void _set_mCompatibilityInfo(final Object value);

  @BFieldCheckNotProcess
  Field _check_mCompatibilityInfo();

  @BFieldNotProcess
  Object mCompatibilityInfo();
}
