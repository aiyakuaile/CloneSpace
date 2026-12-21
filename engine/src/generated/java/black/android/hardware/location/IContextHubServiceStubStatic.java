package black.android.hardware.location;

import android.os.IBinder;
import android.os.IInterface;
import com.aiyakuaile.clonespace.reflection.annotation.BClassNameNotProcess;
import com.aiyakuaile.clonespace.reflection.annotation.BMethodCheckNotProcess;
import java.lang.reflect.Method;

@BClassNameNotProcess("android.hardware.location.IContextHubService$Stub")
public interface IContextHubServiceStubStatic {
  @BMethodCheckNotProcess
  Method _check_asInterface(IBinder iBinder);

  IInterface asInterface(IBinder iBinder);
}
