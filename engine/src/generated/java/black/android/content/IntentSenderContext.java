package black.android.content;

import android.os.IInterface;
import com.aiyakuaile.clonespace.reflection.annotation.BClassNameNotProcess;
import com.aiyakuaile.clonespace.reflection.annotation.BFieldCheckNotProcess;
import com.aiyakuaile.clonespace.reflection.annotation.BFieldNotProcess;
import com.aiyakuaile.clonespace.reflection.annotation.BFieldSetNotProcess;
import java.lang.Object;
import java.lang.reflect.Field;

@BClassNameNotProcess("android.content.IntentSender")
public interface IntentSenderContext {
  @BFieldSetNotProcess
  void _set_mTarget(final Object value);

  @BFieldCheckNotProcess
  Field _check_mTarget();

  @BFieldNotProcess
  IInterface mTarget();
}
