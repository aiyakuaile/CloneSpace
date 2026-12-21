package black.android.content;

import com.aiyakuaile.clonespace.reflection.annotation.BClassNameNotProcess;
import com.aiyakuaile.clonespace.reflection.annotation.BFieldCheckNotProcess;
import com.aiyakuaile.clonespace.reflection.annotation.BFieldNotProcess;
import com.aiyakuaile.clonespace.reflection.annotation.BFieldSetNotProcess;
import java.lang.Object;
import java.lang.String;
import java.lang.reflect.Field;

@BClassNameNotProcess("android.content.ContentResolver")
public interface ContentResolverContext {
  @BFieldSetNotProcess
  void _set_mPackageName(final Object value);

  @BFieldCheckNotProcess
  Field _check_mPackageName();

  @BFieldNotProcess
  String mPackageName();
}
