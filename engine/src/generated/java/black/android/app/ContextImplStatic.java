package black.android.app;

import com.aiyakuaile.clonespace.reflection.annotation.BClassNameNotProcess;
import com.aiyakuaile.clonespace.reflection.annotation.BMethodCheckNotProcess;
import java.lang.Object;
import java.lang.reflect.Method;

@BClassNameNotProcess("android.app.ContextImpl")
public interface ContextImplStatic {
  @BMethodCheckNotProcess
  Method _check_createAppContext();

  Object createAppContext();
}
