package black.android.app;

import com.aiyakuaile.clonespace.reflection.annotation.BClassNameNotProcess;
import com.aiyakuaile.clonespace.reflection.annotation.BFieldCheckNotProcess;
import com.aiyakuaile.clonespace.reflection.annotation.BFieldNotProcess;
import com.aiyakuaile.clonespace.reflection.annotation.BFieldSetNotProcess;
import java.lang.Object;
import java.lang.reflect.Field;

@BClassNameNotProcess("android.app.WallpaperManager")
public interface WallpaperManagerStatic {
  @BFieldSetNotProcess
  void _set_sGlobals(final Object value);

  @BFieldCheckNotProcess
  Field _check_sGlobals();

  @BFieldNotProcess
  Object sGlobals();
}
