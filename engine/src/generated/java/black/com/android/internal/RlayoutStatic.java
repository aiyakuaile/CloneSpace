package black.com.android.internal;

import com.aiyakuaile.clonespace.reflection.annotation.BClassNameNotProcess;
import com.aiyakuaile.clonespace.reflection.annotation.BFieldCheckNotProcess;
import com.aiyakuaile.clonespace.reflection.annotation.BFieldNotProcess;
import com.aiyakuaile.clonespace.reflection.annotation.BFieldSetNotProcess;
import java.lang.Integer;
import java.lang.Object;
import java.lang.reflect.Field;

@BClassNameNotProcess("com.android.internal.R$layout")
public interface RlayoutStatic {
  @BFieldSetNotProcess
  void _set_resolver_list(final Object value);

  @BFieldCheckNotProcess
  Field _check_resolver_list();

  @BFieldNotProcess
  Integer resolver_list();
}
