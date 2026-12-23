package black.android.app;

import com.aiyakuaile.clonespace.reflection.annotation.BClassNameNotProcess;
import com.aiyakuaile.clonespace.reflection.annotation.BFieldCheckNotProcess;
import com.aiyakuaile.clonespace.reflection.annotation.BFieldNotProcess;
import com.aiyakuaile.clonespace.reflection.annotation.BFieldSetNotProcess;
import com.aiyakuaile.clonespace.reflection.annotation.BMethodCheckNotProcess;
import java.lang.Object;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

@BClassNameNotProcess("android.app.ActivityTaskManager")
public interface ActivityTaskManagerStatic {
  @BMethodCheckNotProcess
  Method _check_getService();

  Object getService();

  @BFieldSetNotProcess
  void _set_IActivityTaskManagerSingleton(final Object value);

  @BFieldCheckNotProcess
  Field _check_IActivityTaskManagerSingleton();

  @BFieldNotProcess
  Object IActivityTaskManagerSingleton();
}
