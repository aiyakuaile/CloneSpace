package black.android.content.pm;

import android.content.pm.PackageParser;
import com.aiyakuaile.clonespace.reflection.annotation.BClassNameNotProcess;
import com.aiyakuaile.clonespace.reflection.annotation.BFieldCheckNotProcess;
import com.aiyakuaile.clonespace.reflection.annotation.BFieldNotProcess;
import com.aiyakuaile.clonespace.reflection.annotation.BFieldSetNotProcess;
import java.lang.Object;
import java.lang.reflect.Field;

@BClassNameNotProcess("android.content.pm.SigningInfo")
public interface SigningInfoContext {
  @BFieldSetNotProcess
  void _set_mSigningDetails(final Object value);

  @BFieldCheckNotProcess
  Field _check_mSigningDetails();

  @BFieldNotProcess
  PackageParser.SigningDetails mSigningDetails();
}
