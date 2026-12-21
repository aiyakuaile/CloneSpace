package com.aiyakuaile.clonespace.view.gms

import androidx.lifecycle.MutableLiveData
import com.aiyakuaile.clonespace.bean.GmsBean
import com.aiyakuaile.clonespace.bean.GmsInstallBean
import com.aiyakuaile.clonespace.data.GmsRepository
import com.aiyakuaile.clonespace.view.base.BaseViewModel


class GmsViewModel(private val mRepo: GmsRepository) : BaseViewModel() {

    val mInstalledLiveData = MutableLiveData<List<GmsBean>>()

    val mUpdateInstalledLiveData = MutableLiveData<GmsInstallBean>()

    fun getInstalledUser() {
        launchOnUI {
            mRepo.getGmsInstalledList(mInstalledLiveData)
        }
    }

    fun installGms(userID: Int) {
        launchOnUI {
            mRepo.installGms(userID,mUpdateInstalledLiveData)
        }
    }

    fun uninstallGms(userID: Int) {
        launchOnUI {
            mRepo.uninstallGms(userID,mUpdateInstalledLiveData)
        }
    }
}