package com.aiyakuaile.clonespace.bean


data class GmsBean(val userID:Int,val userName:String,var isInstalledGms:Boolean,var gmsVersion:String? = null)

data class GmsInstallBean(val userID: Int,val success:Boolean,val msg:String)
