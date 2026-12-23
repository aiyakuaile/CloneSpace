package black.android.app;

import android.graphics.drawable.Icon;
import com.aiyakuaile.clonespace.reflection.annotation.BClassNameNotProcess;
import com.aiyakuaile.clonespace.reflection.annotation.BFieldCheckNotProcess;
import com.aiyakuaile.clonespace.reflection.annotation.BFieldNotProcess;
import com.aiyakuaile.clonespace.reflection.annotation.BFieldSetNotProcess;
import java.lang.Object;
import java.lang.reflect.Field;

@BClassNameNotProcess("android.app.Notification")
public interface NotificationMContext {
  @BFieldSetNotProcess
  void _set_mLargeIcon(final Object value);

  @BFieldCheckNotProcess
  Field _check_mLargeIcon();

  @BFieldNotProcess
  Icon mLargeIcon();

  @BFieldSetNotProcess
  void _set_mSmallIcon(final Object value);

  @BFieldCheckNotProcess
  Field _check_mSmallIcon();

  @BFieldNotProcess
  Icon mSmallIcon();
}
