package black.android.webkit;

import com.aiyakuaile.clonespace.reflection.annotation.BClassNameNotProcess;
import com.aiyakuaile.clonespace.reflection.annotation.BFieldCheckNotProcess;
import com.aiyakuaile.clonespace.reflection.annotation.BFieldNotProcess;
import com.aiyakuaile.clonespace.reflection.annotation.BFieldSetNotProcess;
import com.aiyakuaile.clonespace.reflection.annotation.BMethodCheckNotProcess;
import java.lang.Boolean;
import java.lang.Object;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

@BClassNameNotProcess("android.webkit.WebViewFactory")
public interface WebViewFactoryStatic {
  @BMethodCheckNotProcess
  Method _check_getUpdateService();

  Object getUpdateService();

  @BFieldSetNotProcess
  void _set_sWebViewSupported(final Object value);

  @BFieldCheckNotProcess
  Field _check_sWebViewSupported();

  @BFieldNotProcess
  Boolean sWebViewSupported();
}
