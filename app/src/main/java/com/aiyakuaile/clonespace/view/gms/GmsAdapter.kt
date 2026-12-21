package com.aiyakuaile.clonespace.view.gms

import android.view.View
import android.view.ViewGroup
import cbfg.rvadapter.RVHolder
import cbfg.rvadapter.RVHolderFactory
import com.aiyakuaile.clonespace.R
import com.aiyakuaile.clonespace.bean.GmsBean
import com.aiyakuaile.clonespace.databinding.ItemGmsBinding


class GmsAdapter : RVHolderFactory() {

    override fun createViewHolder(parent: ViewGroup?, viewType: Int, item: Any): RVHolder<out Any> {
        return GmsVH(inflate(R.layout.item_gms,parent))
    }


    class GmsVH(itemView:View):RVHolder<GmsBean>(itemView){

        private val binding = ItemGmsBinding.bind(itemView)
        override fun setContent(item: GmsBean, isSelected: Boolean, payload: Any?) {
            binding.tvTitle.text = item.userName
            binding.tvSubtitle.text = if (item.isInstalledGms) {
                itemView.context.getString(R.string.gms_status_installed, item.gmsVersion ?: "")
            } else {
                itemView.context.getString(R.string.gms_status_not_installed)
            }
            binding.checkbox.isChecked = item.isInstalledGms
            binding.checkbox.setOnCheckedChangeListener  { buttonView, _ ->
                if(buttonView.isPressed){
                    binding.root.performClick()
                }
            }
        }
    }
}