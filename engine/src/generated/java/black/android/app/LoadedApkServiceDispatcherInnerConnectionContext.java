package black.android.app;

import com.aiyakuaile.clonespace.reflection.annotation.BClassNameNotProcess;
import com.aiyakuaile.clonespace.reflection.annotation.BFieldCheckNotProcess;
import com.aiyakuaile.clonespace.reflection.annotation.BFieldNotProcess;
import com.aiyakuaile.clonespace.reflection.annotation.BFieldSetNotProcess;
import java.lang.Object;
import java.lang.ref.WeakReference;
import java.lang.reflect.Field;

@BClassNameNotProcess("android.app.LoadedApk$ServiceDispatcher$InnerConnection")
public interface LoadedApkServiceDispatcherInnerConnectionContext {
  @BFieldSetNotProcess
  void _set_mDispatcher(final Object value);

  @BFieldCheckNotProcess
  Field _check_mDispatcher();

  @BFieldNotProcess
  WeakReference<?> mDispatcher();
}
