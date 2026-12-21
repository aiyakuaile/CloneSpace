package black.android.view;

import android.os.IBinder;
import android.os.IInterface;

import com.aiyakuaile.clonespace.reflection.annotation.BClassName;
import com.aiyakuaile.clonespace.reflection.annotation.BStaticMethod;

@BClassName("android.view.IWindowManager")
public interface IWindowManager {
    @BClassName("android.view.IWindowManager$Stub")
    interface Stub {
        @BStaticMethod
        IInterface asInterface(IBinder IBinder0);
    }
}
