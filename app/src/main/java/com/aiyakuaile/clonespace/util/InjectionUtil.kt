package com.aiyakuaile.clonespace.util

import com.aiyakuaile.clonespace.data.AppsRepository

import com.aiyakuaile.clonespace.view.apps.AppsFactory
import com.aiyakuaile.clonespace.view.list.ListFactory



object InjectionUtil {

    private val appsRepository = AppsRepository()



    fun getAppsFactory() : AppsFactory {
        return AppsFactory(appsRepository)
    }

    fun getListFactory(): ListFactory {
        return ListFactory(appsRepository)
    }

}