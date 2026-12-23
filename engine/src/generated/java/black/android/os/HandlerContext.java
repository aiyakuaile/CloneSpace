package black.android.os;

import android.os.Handler;
import com.aiyakuaile.clonespace.reflection.annotation.BClassNameNotProcess;
import com.aiyakuaile.clonespace.reflection.annotation.BFieldCheckNotProcess;
import com.aiyakuaile.clonespace.reflection.annotation.BFieldNotProcess;
import com.aiyakuaile.clonespace.reflection.annotation.BFieldSetNotProcess;
import java.lang.Object;
import java.lang.reflect.Field;

@BClassNameNotProcess("android.os.Handler")
public interface HandlerContext {
  @BFieldSetNotProcess
  void _set_mCallback(final Object value);

  @BFieldCheckNotProcess
  Field _check_mCallback();

  @BFieldNotProcess
  Handler.Callback mCallback();
}
