package black.android.providers;

import com.aiyakuaile.clonespace.reflection.annotation.BClassNameNotProcess;
import com.aiyakuaile.clonespace.reflection.annotation.BFieldCheckNotProcess;
import com.aiyakuaile.clonespace.reflection.annotation.BFieldNotProcess;
import com.aiyakuaile.clonespace.reflection.annotation.BFieldSetNotProcess;
import java.lang.Object;
import java.lang.reflect.Field;

@BClassNameNotProcess("android.provider.Settings$System")
public interface SettingsSystemStatic {
  @BFieldSetNotProcess
  void _set_sNameValueCache(final Object value);

  @BFieldCheckNotProcess
  Field _check_sNameValueCache();

  @BFieldNotProcess
  Object sNameValueCache();
}
