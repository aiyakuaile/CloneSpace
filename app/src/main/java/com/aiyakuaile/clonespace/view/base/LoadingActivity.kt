package com.aiyakuaile.clonespace.view.base

import android.app.Dialog
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.KeyEvent
import android.view.Window
import com.aiyakuaile.clonespace.R

abstract class LoadingActivity : BaseActivity() {

    private var loadingDialog: Dialog? = null

    fun showLoading() {
        if (isFinishing || isDestroyed) return
        val dialog = loadingDialog ?: Dialog(this).apply {
            requestWindowFeature(Window.FEATURE_NO_TITLE)
            setContentView(R.layout.layout_loading)
            window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            setCancelable(false)
            setCanceledOnTouchOutside(false)
            setOnKeyListener { _, keyCode, _ ->
                keyCode == KeyEvent.KEYCODE_BACK || keyCode == KeyEvent.KEYCODE_ESCAPE
            }
            loadingDialog = this
        }
        if (!dialog.isShowing) dialog.show()
    }

    fun hideLoading() {
        loadingDialog?.takeIf { it.isShowing }?.dismiss()
    }

    override fun onDestroy() {
        hideLoading()
        loadingDialog = null
        super.onDestroy()
    }
}
