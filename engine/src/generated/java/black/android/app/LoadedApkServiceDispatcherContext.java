package black.android.app;

import android.content.Context;
import android.content.ServiceConnection;
import com.aiyakuaile.clonespace.reflection.annotation.BClassNameNotProcess;
import com.aiyakuaile.clonespace.reflection.annotation.BFieldCheckNotProcess;
import com.aiyakuaile.clonespace.reflection.annotation.BFieldNotProcess;
import com.aiyakuaile.clonespace.reflection.annotation.BFieldSetNotProcess;
import java.lang.Object;
import java.lang.reflect.Field;

@BClassNameNotProcess("android.app.LoadedApk$ServiceDispatcher")
public interface LoadedApkServiceDispatcherContext {
  @BFieldSetNotProcess
  void _set_mConnection(final Object value);

  @BFieldCheckNotProcess
  Field _check_mConnection();

  @BFieldNotProcess
  ServiceConnection mConnection();

  @BFieldSetNotProcess
  void _set_mContext(final Object value);

  @BFieldCheckNotProcess
  Field _check_mContext();

  @BFieldNotProcess
  Context mContext();
}
