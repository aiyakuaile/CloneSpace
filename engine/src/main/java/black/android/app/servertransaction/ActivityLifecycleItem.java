package black.android.app.servertransaction;


import com.aiyakuaile.clonespace.reflection.annotation.BClassName;
import com.aiyakuaile.clonespace.reflection.annotation.BMethod;

@BClassName("android.app.servertransaction.ActivityLifecycleItem")
public interface ActivityLifecycleItem {
    @BMethod
    Integer getTargetState();
}
