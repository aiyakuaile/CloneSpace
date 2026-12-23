package black.android.telephony;

import com.aiyakuaile.clonespace.reflection.annotation.BClassNameNotProcess;
import com.aiyakuaile.clonespace.reflection.annotation.BMethodCheckNotProcess;
import java.lang.Boolean;
import java.lang.Void;
import java.lang.reflect.Method;

@BClassNameNotProcess("android.telephony.SmsManager")
public interface SmsManagerContext {
  @BMethodCheckNotProcess
  Method _check_getAutoPersisting();

  Boolean getAutoPersisting();

  @BMethodCheckNotProcess
  Method _check_setAutoPersisting(boolean boolean0);

  Void setAutoPersisting(boolean boolean0);
}
