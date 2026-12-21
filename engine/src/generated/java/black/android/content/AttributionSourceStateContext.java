package black.android.content;

import com.aiyakuaile.clonespace.reflection.annotation.BClassNameNotProcess;
import com.aiyakuaile.clonespace.reflection.annotation.BFieldCheckNotProcess;
import com.aiyakuaile.clonespace.reflection.annotation.BFieldNotProcess;
import com.aiyakuaile.clonespace.reflection.annotation.BFieldSetNotProcess;
import java.lang.Integer;
import java.lang.Object;
import java.lang.String;
import java.lang.reflect.Field;

@BClassNameNotProcess("android.content.AttributionSourceState")
public interface AttributionSourceStateContext {
  @BFieldSetNotProcess
  void _set_packageName(final Object value);

  @BFieldCheckNotProcess
  Field _check_packageName();

  @BFieldNotProcess
  String packageName();

  @BFieldSetNotProcess
  void _set_uid(final Object value);

  @BFieldCheckNotProcess
  Field _check_uid();

  @BFieldNotProcess
  Integer uid();
}
