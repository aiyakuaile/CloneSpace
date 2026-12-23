package black.android.os;

import com.aiyakuaile.clonespace.reflection.annotation.BClassNameNotProcess;
import com.aiyakuaile.clonespace.reflection.annotation.BMethodCheckNotProcess;
import java.lang.Void;
import java.lang.reflect.Method;

@BClassNameNotProcess("android.os.Message")
public interface MessageStatic {
  @BMethodCheckNotProcess
  Method _check_updateCheckRecycle(int int0);

  Void updateCheckRecycle(int int0);
}
