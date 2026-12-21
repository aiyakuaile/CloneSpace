package black.android.media;

import android.os.IInterface;
import com.aiyakuaile.clonespace.reflection.annotation.BClassNameNotProcess;
import com.aiyakuaile.clonespace.reflection.annotation.BFieldCheckNotProcess;
import com.aiyakuaile.clonespace.reflection.annotation.BFieldNotProcess;
import com.aiyakuaile.clonespace.reflection.annotation.BFieldSetNotProcess;
import java.lang.Object;
import java.lang.reflect.Field;

@BClassNameNotProcess("android.media.MediaRouter$Static")
public interface MediaRouterStaticKitkatContext {
  @BFieldSetNotProcess
  void _set_mMediaRouterService(final Object value);

  @BFieldCheckNotProcess
  Field _check_mMediaRouterService();

  @BFieldNotProcess
  IInterface mMediaRouterService();
}
