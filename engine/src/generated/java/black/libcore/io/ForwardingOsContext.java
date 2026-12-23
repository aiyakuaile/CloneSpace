package black.libcore.io;

import com.aiyakuaile.clonespace.reflection.annotation.BClassNameNotProcess;
import com.aiyakuaile.clonespace.reflection.annotation.BFieldCheckNotProcess;
import com.aiyakuaile.clonespace.reflection.annotation.BFieldNotProcess;
import com.aiyakuaile.clonespace.reflection.annotation.BFieldSetNotProcess;
import java.lang.Object;
import java.lang.reflect.Field;

@BClassNameNotProcess("libcore.io.ForwardingOs")
public interface ForwardingOsContext {
  @BFieldSetNotProcess
  void _set_os(final Object value);

  @BFieldCheckNotProcess
  Field _check_os();

  @BFieldNotProcess
  Object os();
}
