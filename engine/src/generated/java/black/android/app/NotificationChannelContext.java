package black.android.app;

import com.aiyakuaile.clonespace.reflection.annotation.BClassNameNotProcess;
import com.aiyakuaile.clonespace.reflection.annotation.BFieldCheckNotProcess;
import com.aiyakuaile.clonespace.reflection.annotation.BFieldNotProcess;
import com.aiyakuaile.clonespace.reflection.annotation.BFieldSetNotProcess;
import java.lang.Object;
import java.lang.String;
import java.lang.reflect.Field;

@BClassNameNotProcess("android.app.NotificationChannel")
public interface NotificationChannelContext {
  @BFieldSetNotProcess
  void _set_mId(final Object value);

  @BFieldCheckNotProcess
  Field _check_mId();

  @BFieldNotProcess
  String mId();
}
