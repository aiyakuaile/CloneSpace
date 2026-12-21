package black.dalvik.system;

import com.aiyakuaile.clonespace.reflection.annotation.BClassNameNotProcess;
import com.aiyakuaile.clonespace.reflection.annotation.BMethodCheckNotProcess;
import java.lang.Boolean;
import java.lang.Void;
import java.lang.reflect.Method;

@BClassNameNotProcess("dalvik.system.VMRuntime")
public interface VMRuntimeContext {
  @BMethodCheckNotProcess
  Method _check_is64Bit();

  Boolean is64Bit();

  @BMethodCheckNotProcess
  Method _check_isJavaDebuggable();

  Boolean isJavaDebuggable();

  @BMethodCheckNotProcess
  Method _check_setTargetSdkVersion(int int0);

  Void setTargetSdkVersion(int int0);
}
