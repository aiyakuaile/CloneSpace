package black.android.content;

import android.content.BroadcastReceiver;
import com.aiyakuaile.clonespace.reflection.annotation.BClassNameNotProcess;
import com.aiyakuaile.clonespace.reflection.annotation.BMethodCheckNotProcess;
import com.aiyakuaile.clonespace.reflection.annotation.BParamClassName;
import java.lang.Object;
import java.lang.Void;
import java.lang.reflect.Method;

@BClassNameNotProcess("android.content.BroadcastReceiver")
public interface BroadcastReceiverContext {
  @BMethodCheckNotProcess
  Method _check_getPendingResult();

  BroadcastReceiver.PendingResult getPendingResult();

  @BMethodCheckNotProcess
  Method _check_setPendingResult(
      @BParamClassName("android.content.BroadcastReceiver$PendingResult") Object pendingResult);

  Void setPendingResult(
      @BParamClassName("android.content.BroadcastReceiver$PendingResult") Object pendingResult);
}
