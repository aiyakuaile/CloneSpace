package black.android.content;

import android.accounts.Account;
import com.aiyakuaile.clonespace.reflection.annotation.BClassNameNotProcess;
import com.aiyakuaile.clonespace.reflection.annotation.BConstructorNotProcess;
import java.lang.String;

@BClassNameNotProcess("android.content.SyncInfo")
public interface SyncInfoStatic {
  @BConstructorNotProcess
  SyncInfo _new(int int0, Account Account1, String String2, long long3);
}
