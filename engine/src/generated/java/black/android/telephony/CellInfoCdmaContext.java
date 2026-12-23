package black.android.telephony;

import android.telephony.CellIdentityCdma;
import android.telephony.CellSignalStrengthCdma;
import com.aiyakuaile.clonespace.reflection.annotation.BClassNameNotProcess;
import com.aiyakuaile.clonespace.reflection.annotation.BFieldCheckNotProcess;
import com.aiyakuaile.clonespace.reflection.annotation.BFieldNotProcess;
import com.aiyakuaile.clonespace.reflection.annotation.BFieldSetNotProcess;
import java.lang.Object;
import java.lang.reflect.Field;

@BClassNameNotProcess("android.telephony.CellInfoCdma")
public interface CellInfoCdmaContext {
  @BFieldSetNotProcess
  void _set_mCellIdentityCdma(final Object value);

  @BFieldCheckNotProcess
  Field _check_mCellIdentityCdma();

  @BFieldNotProcess
  CellIdentityCdma mCellIdentityCdma();

  @BFieldSetNotProcess
  void _set_mCellSignalStrengthCdma(final Object value);

  @BFieldCheckNotProcess
  Field _check_mCellSignalStrengthCdma();

  @BFieldNotProcess
  CellSignalStrengthCdma mCellSignalStrengthCdma();
}
