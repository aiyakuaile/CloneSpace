package com.aiyakuaile.clonespace.data

import androidx.lifecycle.MutableLiveData
import com.aiyakuaile.clonespace.engine.CloneSpaceCore
import com.aiyakuaile.clonespace.R
import com.aiyakuaile.clonespace.app.AppManager
import com.aiyakuaile.clonespace.bean.GmsBean
import com.aiyakuaile.clonespace.bean.GmsInstallBean
import com.aiyakuaile.clonespace.util.getString


class GmsRepository {


    fun getGmsInstalledList(mInstalledLiveData: MutableLiveData<List<GmsBean>>) {
        val userList = arrayListOf<GmsBean>()

        CloneSpaceCore.get().users.forEach {
            val userId = it.id
            // Same naming as home: Space N (userId+1), custom remark appended.
            val remark = AppManager.mRemarkSharedPreferences.getString("Remark$userId", null)
            val spaceName = getString(R.string.space_name, userId + 1)
            val userName = if (remark.isNullOrBlank() || remark == "User $userId") {
                spaceName
            } else {
                "$spaceName · $remark"
            }
            val isInstalled = CloneSpaceCore.get().isInstallGms(userId)
            val version = if (isInstalled) CloneSpaceCore.get().getGmsVersion(userId) else null
            val bean = GmsBean(userId, userName, isInstalled, version)
            userList.add(bean)
        }

        mInstalledLiveData.postValue(userList)
    }

    fun installGms(
        userID: Int,
        mUpdateInstalledLiveData: MutableLiveData<GmsInstallBean>
    ) {
        val installResult = CloneSpaceCore.get().installGms(userID)
        if (installResult.success) {
            stopClonesInSpace(userID)
        }

        val result = if (installResult.success) {
            getString(R.string.gms_install_done_restart)
        } else {
            getString(R.string.install_fail, installResult.msg)
        }

        val bean = GmsInstallBean(userID,installResult.success,result)
        mUpdateInstalledLiveData.postValue(bean)
    }

    fun uninstallGms(
        userID: Int,
        mUpdateInstalledLiveData: MutableLiveData<GmsInstallBean>
    ) {
        var isSuccess = false
        if (CloneSpaceCore.get().isInstallGms(userID)) {
            isSuccess = CloneSpaceCore.get().uninstallGms(userID)
            if (isSuccess) {
                stopClonesInSpace(userID)
            }
        }

        val result = if (isSuccess) {
            getString(R.string.uninstall_success)
        } else {
            getString(R.string.uninstall_fail)
        }

        val bean = GmsInstallBean(userID,isSuccess,result)

        mUpdateInstalledLiveData.postValue(bean)
    }

    // Running clones cache "no Play services"; stop them so reopening re-checks.
    private fun stopClonesInSpace(userID: Int) {
        try {
            CloneSpaceCore.get().getInstalledPackages(0, userID).forEach { pi ->
                CloneSpaceCore.get().stopPackage(pi.packageName, userID)
            }
        } catch (ignored: Throwable) {
        }
    }
}