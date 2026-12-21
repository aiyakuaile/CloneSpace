package black.java.io;

import com.aiyakuaile.clonespace.reflection.annotation.BClassNameNotProcess;
import com.aiyakuaile.clonespace.reflection.annotation.BFieldCheckNotProcess;
import com.aiyakuaile.clonespace.reflection.annotation.BFieldNotProcess;
import com.aiyakuaile.clonespace.reflection.annotation.BFieldSetNotProcess;
import java.lang.Object;
import java.lang.reflect.Field;

@BClassNameNotProcess("java.io.File")
public interface FileStatic {
  @BFieldSetNotProcess
  void _set_fs(final Object value);

  @BFieldCheckNotProcess
  Field _check_fs();

  @BFieldNotProcess
  Object fs();
}
