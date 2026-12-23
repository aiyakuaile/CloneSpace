package black.android.app;

import com.aiyakuaile.clonespace.reflection.annotation.BClassNameNotProcess;
import com.aiyakuaile.clonespace.reflection.annotation.BFieldCheckNotProcess;
import com.aiyakuaile.clonespace.reflection.annotation.BFieldNotProcess;
import com.aiyakuaile.clonespace.reflection.annotation.BFieldSetNotProcess;
import java.io.File;
import java.lang.Object;
import java.lang.reflect.Field;

@BClassNameNotProcess("android.app.ContextImpl")
public interface ContextImplICSContext {
  @BFieldSetNotProcess
  void _set_mExternalCacheDir(final Object value);

  @BFieldCheckNotProcess
  Field _check_mExternalCacheDir();

  @BFieldNotProcess
  File mExternalCacheDir();

  @BFieldSetNotProcess
  void _set_mExternalFilesDir(final Object value);

  @BFieldCheckNotProcess
  Field _check_mExternalFilesDir();

  @BFieldNotProcess
  File mExternalFilesDir();
}
