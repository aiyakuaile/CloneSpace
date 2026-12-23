package black.android.app;

import com.aiyakuaile.clonespace.reflection.annotation.BClassNameNotProcess;
import com.aiyakuaile.clonespace.reflection.annotation.BConstructorNotProcess;
import java.io.File;

@BClassNameNotProcess("android.app.SharedPreferencesImpl")
public interface SharedPreferencesImplStatic {
  @BConstructorNotProcess
  SharedPreferencesImpl _new(File File0, int int1);
}
