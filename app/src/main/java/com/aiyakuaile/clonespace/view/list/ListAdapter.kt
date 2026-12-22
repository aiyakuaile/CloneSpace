package com.aiyakuaile.clonespace.view.list

import android.view.View
import android.view.ViewGroup
import cbfg.rvadapter.RVHolder
import cbfg.rvadapter.RVHolderFactory
import com.aiyakuaile.clonespace.R
import com.aiyakuaile.clonespace.bean.InstalledAppBean
import com.aiyakuaile.clonespace.databinding.ItemPackageBinding
import com.aiyakuaile.clonespace.view.apps.AppsAdapter



class ListAdapter : RVHolderFactory() {

    override fun createViewHolder(parent: ViewGroup?, viewType: Int, item: Any): RVHolder<out Any> {
        return ListVH(inflate(R.layout.item_package,parent))
    }

    class ListVH(itemView:View) :RVHolder<InstalledAppBean>(itemView){

        val binding = ItemPackageBinding.bind(itemView)

        init {
            AppsAdapter.clipIconToRoundedSquare(binding.icon, 14f)
        }
        override fun setContent(item: InstalledAppBean, isSelected: Boolean, payload: Any?) {
            AppsAdapter.bindUniformIcon(binding.icon, item.icon, 14f)
            binding.name.text = item.name
            binding.packageName.text = item.packageName
            binding.cornerLabel.visibility = if (item.isInstall) {
                View.VISIBLE
            } else {
                View.GONE
            }
            if (item.isInstall) {
                binding.addState.setText(R.string.added)
                binding.addState.setBackgroundResource(R.drawable.bg_chip_added)
                binding.addState.setTextColor(
                    androidx.core.content.ContextCompat.getColor(itemView.context, R.color.secondary_text)
                )
            } else {
                binding.addState.setText(R.string.add)
                binding.addState.setBackgroundResource(R.drawable.bg_chip_add)
                binding.addState.setTextColor(
                    androidx.core.content.ContextCompat.getColor(itemView.context, R.color.white)
                )
            }
        }
    }
}