package black.android.media;

import com.aiyakuaile.clonespace.reflection.annotation.BClassNameNotProcess;
import com.aiyakuaile.clonespace.reflection.annotation.BFieldCheckNotProcess;
import com.aiyakuaile.clonespace.reflection.annotation.BFieldNotProcess;
import com.aiyakuaile.clonespace.reflection.annotation.BFieldSetNotProcess;
import java.lang.Object;
import java.lang.reflect.Field;

@BClassNameNotProcess("android.media.MediaRouter")
public interface MediaRouterStatic {
  @BFieldSetNotProcess
  void _set_sStatic(final Object value);

  @BFieldCheckNotProcess
  Field _check_sStatic();

  @BFieldNotProcess
  Object sStatic();
}
