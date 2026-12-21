package com.aiyakuaile.clonespace.view.setting

import android.content.Context
import android.content.Intent
import android.os.Bundle
import com.aiyakuaile.clonespace.R
import com.aiyakuaile.clonespace.databinding.ActivitySettingBinding
import com.aiyakuaile.clonespace.util.inflate
import com.aiyakuaile.clonespace.view.base.BaseActivity

class SettingActivity : BaseActivity() {

    private val viewBinding: ActivitySettingBinding by inflate()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(viewBinding.root)
        initToolbar(viewBinding.toolbarLayout.toolbar, R.string.setting, true)
        val fragment = SettingFragment().apply {
            arguments = Bundle().apply {
                putInt(EXTRA_USER_ID, intent.getIntExtra(EXTRA_USER_ID, 0))
            }
        }
        supportFragmentManager.beginTransaction()
                .replace(R.id.fragment, fragment)
                .commit()
    }

    companion object{
        const val EXTRA_USER_ID = "userID"

        fun start(context: Context, userId: Int = 0){
            val intent = Intent(context,SettingActivity::class.java)
            intent.action = Intent.ACTION_OPEN_DOCUMENT
            intent.putExtra(EXTRA_USER_ID, userId)
            context.startActivity(intent)
        }
    }

}
