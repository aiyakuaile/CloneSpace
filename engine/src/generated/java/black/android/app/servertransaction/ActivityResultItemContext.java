package black.android.app.servertransaction;

import com.aiyakuaile.clonespace.reflection.annotation.BClassNameNotProcess;
import com.aiyakuaile.clonespace.reflection.annotation.BFieldCheckNotProcess;
import com.aiyakuaile.clonespace.reflection.annotation.BFieldNotProcess;
import com.aiyakuaile.clonespace.reflection.annotation.BFieldSetNotProcess;
import java.lang.Object;
import java.lang.reflect.Field;
import java.util.List;

@BClassNameNotProcess("android.app.servertransaction.ActivityResultItem")
public interface ActivityResultItemContext {
  @BFieldSetNotProcess
  void _set_mResultInfoList(final Object value);

  @BFieldCheckNotProcess
  Field _check_mResultInfoList();

  @BFieldNotProcess
  List mResultInfoList();
}
