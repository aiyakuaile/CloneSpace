package black.android.rms.resource;

import com.aiyakuaile.clonespace.reflection.annotation.BClassNameNotProcess;
import com.aiyakuaile.clonespace.reflection.annotation.BFieldCheckNotProcess;
import com.aiyakuaile.clonespace.reflection.annotation.BFieldNotProcess;
import com.aiyakuaile.clonespace.reflection.annotation.BFieldSetNotProcess;
import java.lang.Object;
import java.lang.String;
import java.lang.reflect.Field;
import java.util.List;

@BClassNameNotProcess("android.rms.resource.ReceiverResource")
public interface ReceiverResourceNContext {
  @BFieldSetNotProcess
  void _set_mWhiteList(final Object value);

  @BFieldCheckNotProcess
  Field _check_mWhiteList();

  @BFieldNotProcess
  List<String> mWhiteList();
}
