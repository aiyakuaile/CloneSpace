package black.android.app;

import android.os.IBinder;
import com.aiyakuaile.clonespace.reflection.annotation.BClassNameNotProcess;
import com.aiyakuaile.clonespace.reflection.annotation.BMethodCheckNotProcess;
import java.lang.Void;
import java.lang.reflect.Method;
import java.util.List;

@BClassNameNotProcess("android.app.ActivityThread")
public interface ActivityThreadQContext {
  @BMethodCheckNotProcess
  Method _check_handleNewIntent(IBinder IBinder0, List List1);

  Void handleNewIntent(IBinder IBinder0, List List1);
}
