package black.android.os.health;

import android.os.IInterface;
import com.aiyakuaile.clonespace.reflection.annotation.BClassNameNotProcess;
import com.aiyakuaile.clonespace.reflection.annotation.BFieldCheckNotProcess;
import com.aiyakuaile.clonespace.reflection.annotation.BFieldNotProcess;
import com.aiyakuaile.clonespace.reflection.annotation.BFieldSetNotProcess;
import java.lang.Object;
import java.lang.reflect.Field;

@BClassNameNotProcess("android.os.health.SystemHealthManager")
public interface SystemHealthManagerContext {
  @BFieldSetNotProcess
  void _set_mBatteryStats(final Object value);

  @BFieldCheckNotProcess
  Field _check_mBatteryStats();

  @BFieldNotProcess
  IInterface mBatteryStats();
}
