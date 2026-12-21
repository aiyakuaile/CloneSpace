package black.android.webkit;


import com.aiyakuaile.clonespace.reflection.annotation.BClassName;
import com.aiyakuaile.clonespace.reflection.annotation.BMethod;

@BClassName("android.webkit.IWebViewUpdateService")
public interface IWebViewUpdateService {
    @BMethod
    String getCurrentWebViewPackageName();

    @BMethod
    Object waitForAndGetProvider();
}
