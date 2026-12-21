package black.android.app.servertransaction;

import com.aiyakuaile.clonespace.reflection.annotation.BClassNameNotProcess;
import com.aiyakuaile.clonespace.reflection.annotation.BMethodCheckNotProcess;
import java.lang.Integer;
import java.lang.reflect.Method;

@BClassNameNotProcess("android.app.servertransaction.ActivityLifecycleItem")
public interface ActivityLifecycleItemContext {
  @BMethodCheckNotProcess
  Method _check_getTargetState();

  Integer getTargetState();
}
