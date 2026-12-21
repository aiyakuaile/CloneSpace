package com.aiyakuaile.clonespace.view.slot

import android.app.ActivityManager
import android.content.Intent
import android.graphics.BitmapFactory
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.aiyakuaile.clonespace.R
import com.aiyakuaile.clonespace.view.main.MainActivity

/**
 * Recents-card slot test, modeled on WeChat AppBrandUI slots: each slot is
 * a predeclared activity with its own process, taskAffinity and label,
 * launched with FLAG_ACTIVITY_NEW_TASK only. No clone engine involved, so
 * if these two slots do not get separate recents cards on a device, the
 * launcher folds same-package tasks regardless of task identity.
 */
abstract class SlotTestActivity : AppCompatActivity() {

    protected abstract val slotIndex: Int
    protected abstract val otherSlot: Class<out SlotTestActivity>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_slot_test)

        val title = getString(R.string.slot_test_slot, slotIndex)
        findViewById<TextView>(R.id.slot_title).text = title
        findViewById<TextView>(R.id.slot_hint).text =
            getString(R.string.slot_test_hint, slotIndex)

        // Distinct recents label/icon, like a mini program slot.
        val icon = BitmapFactory.decodeResource(resources, R.mipmap.ic_launcher)
        setTaskDescription(ActivityManager.TaskDescription(title, icon))

        findViewById<Button>(R.id.slot_open_other).apply {
            text = getString(R.string.slot_test_open_other, if (slotIndex == 1) 2 else 1)
            setOnClickListener {
                startActivity(
                    Intent(this@SlotTestActivity, otherSlot)
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                )
            }
        }
        findViewById<Button>(R.id.slot_back_host).setOnClickListener {
            startActivity(
                Intent(this, MainActivity::class.java)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
        }
    }
}

class SlotTestActivity1 : SlotTestActivity() {
    override val slotIndex: Int = 1
    override val otherSlot: Class<out SlotTestActivity> = SlotTestActivity2::class.java
}

class SlotTestActivity2 : SlotTestActivity() {
    override val slotIndex: Int = 2
    override val otherSlot: Class<out SlotTestActivity> = SlotTestActivity1::class.java
}
