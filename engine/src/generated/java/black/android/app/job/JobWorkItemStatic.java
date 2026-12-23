package black.android.app.job;

import android.content.Intent;
import com.aiyakuaile.clonespace.reflection.annotation.BClassNameNotProcess;
import com.aiyakuaile.clonespace.reflection.annotation.BConstructorNotProcess;

@BClassNameNotProcess("android.app.job.JobWorkItem")
public interface JobWorkItemStatic {
  @BConstructorNotProcess
  JobWorkItem _new(Intent Intent0);
}
