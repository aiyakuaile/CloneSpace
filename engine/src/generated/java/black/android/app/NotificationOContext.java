package black.android.app;

import com.aiyakuaile.clonespace.reflection.annotation.BClassNameNotProcess;
import com.aiyakuaile.clonespace.reflection.annotation.BFieldCheckNotProcess;
import com.aiyakuaile.clonespace.reflection.annotation.BFieldNotProcess;
import com.aiyakuaile.clonespace.reflection.annotation.BFieldSetNotProcess;
import java.lang.Object;
import java.lang.String;
import java.lang.reflect.Field;

@BClassNameNotProcess("android.app.Notification")
public interface NotificationOContext {
  @BFieldSetNotProcess
  void _set_mChannelId(final Object value);

  @BFieldCheckNotProcess
  Field _check_mChannelId();

  @BFieldNotProcess
  String mChannelId();

  @BFieldSetNotProcess
  void _set_mGroupKey(final Object value);

  @BFieldCheckNotProcess
  Field _check_mGroupKey();

  @BFieldNotProcess
  String mGroupKey();
}
