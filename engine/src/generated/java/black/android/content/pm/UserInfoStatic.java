package black.android.content.pm;

import com.aiyakuaile.clonespace.reflection.annotation.BClassNameNotProcess;
import com.aiyakuaile.clonespace.reflection.annotation.BConstructorNotProcess;
import com.aiyakuaile.clonespace.reflection.annotation.BFieldCheckNotProcess;
import com.aiyakuaile.clonespace.reflection.annotation.BFieldNotProcess;
import com.aiyakuaile.clonespace.reflection.annotation.BFieldSetNotProcess;
import java.lang.Integer;
import java.lang.Object;
import java.lang.String;
import java.lang.reflect.Field;

@BClassNameNotProcess("android.content.pm.UserInfo")
public interface UserInfoStatic {
  @BFieldSetNotProcess
  void _set_FLAG_PRIMARY(final Object value);

  @BFieldCheckNotProcess
  Field _check_FLAG_PRIMARY();

  @BFieldNotProcess
  Integer FLAG_PRIMARY();

  @BConstructorNotProcess
  Object _new(int id, String name, int flags);
}
