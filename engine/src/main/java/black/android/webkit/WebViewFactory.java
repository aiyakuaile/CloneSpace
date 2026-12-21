package black.android.webkit;


import com.aiyakuaile.clonespace.reflection.annotation.BClassName;
import com.aiyakuaile.clonespace.reflection.annotation.BStaticField;
import com.aiyakuaile.clonespace.reflection.annotation.BStaticMethod;

@BClassName("android.webkit.WebViewFactory")
public interface WebViewFactory {
    @BStaticField
    Boolean sWebViewSupported();

    @BStaticMethod
    Object getUpdateService();
}
