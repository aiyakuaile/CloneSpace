package black.android.telephony;

import com.aiyakuaile.clonespace.reflection.annotation.BClassNameNotProcess;
import com.aiyakuaile.clonespace.reflection.annotation.BFieldCheckNotProcess;
import com.aiyakuaile.clonespace.reflection.annotation.BFieldNotProcess;
import com.aiyakuaile.clonespace.reflection.annotation.BFieldSetNotProcess;
import java.lang.Integer;
import java.lang.Object;
import java.lang.reflect.Field;

@BClassNameNotProcess("android.telephony.CellSignalStrengthGsm")
public interface CellSignalStrengthGsmContext {
  @BFieldSetNotProcess
  void _set_mBitErrorRate(final Object value);

  @BFieldCheckNotProcess
  Field _check_mBitErrorRate();

  @BFieldNotProcess
  Integer mBitErrorRate();

  @BFieldSetNotProcess
  void _set_mSignalStrength(final Object value);

  @BFieldCheckNotProcess
  Field _check_mSignalStrength();

  @BFieldNotProcess
  Integer mSignalStrength();
}
