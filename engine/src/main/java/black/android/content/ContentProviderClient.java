package black.android.content;

import android.os.IInterface;

import com.aiyakuaile.clonespace.reflection.annotation.BClassName;
import com.aiyakuaile.clonespace.reflection.annotation.BField;

@BClassName("android.content.ContentProviderClient")
public interface ContentProviderClient {
    @BField
    IInterface mContentProvider();
}
