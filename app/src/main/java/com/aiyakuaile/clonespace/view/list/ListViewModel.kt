package com.aiyakuaile.clonespace.view.list

import androidx.lifecycle.MutableLiveData
import com.aiyakuaile.clonespace.bean.InstalledAppBean
import com.aiyakuaile.clonespace.data.AppsRepository
import com.aiyakuaile.clonespace.view.base.BaseViewModel


class ListViewModel(private val repo: AppsRepository) : BaseViewModel() {

    val appsLiveData = MutableLiveData<List<InstalledAppBean>>()

    val loadingLiveData = MutableLiveData<Boolean>()

    fun previewInstalledList() {
        launchOnUI { repo.previewInstallList() }
    }

    fun getInstallAppList(userID: Int) {
        launchOnUI { repo.getInstalledAppList(userID, loadingLiveData, appsLiveData) }
    }
}
