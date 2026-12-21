package com.aiyakuaile.clonespace.view.apps

import android.graphics.drawable.Drawable
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import cbfg.rvadapter.RVHolder
import cbfg.rvadapter.RVHolderFactory
import com.aiyakuaile.clonespace.R
import com.aiyakuaile.clonespace.bean.AppInfo
import com.aiyakuaile.clonespace.databinding.ItemAppBinding
import android.util.Log
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.ColorDrawable
import android.graphics.Color
import android.view.ViewTreeObserver
import androidx.recyclerview.widget.RecyclerView



class AppsAdapter(
    private val userId: Int = 0,
    private val onMoreClick: ((AppInfo) -> Unit)? = null
) : RVHolderFactory() {
    
    companion object {
        private const val TAG = "AppsAdapter"
        private const val MAX_ICON_SIZE = 96 
        private val DEFAULT_ICON_COLOR = Color.parseColor("#CCCCCC")
        /** Sentinel package name for the trailing "add clone" card. */
        const val ADD_PACKAGE = "__add_clone__"
        const val ADD_TAG = "add_clone"
        /** Sentinel for the trailing GMS services group tile. */
        const val GMS_GROUP_PACKAGE = "__gms_group__"

        /**
         * Real running state from the engine when available; otherwise the
         * pill just names the owning space. Never fakes "running".
         */
        fun bindStatusPill(binding: ItemAppBinding, item: AppInfo, userId: Int) {
            val ctx = binding.root.context
            val running = try {
                com.aiyakuaile.clonespace.engine.CloneSpaceCore.isRunningApplication(
                    item.packageName, userId
                )
            } catch (e: Exception) {
                false
            }
            if (running) {
                binding.statusPill.setBackgroundResource(R.drawable.bg_status_running)
                binding.statusPill.setTextColor(
                    androidx.core.content.ContextCompat.getColor(ctx, R.color.status_running_text)
                )
                binding.statusPill.text = "● " + ctx.getString(R.string.running)
            } else {
                binding.statusPill.setBackgroundResource(R.drawable.bg_status_space)
                binding.statusPill.setTextColor(
                    androidx.core.content.ContextCompat.getColor(ctx, R.color.primary)
                )
                binding.statusPill.text = ctx.getString(R.string.space_name, userId + 1)
            }
        }
    }

    override fun createViewHolder(parent: ViewGroup?, viewType: Int, item: Any): RVHolder<out Any> {
        if (item is AppInfo && item.packageName == ADD_PACKAGE) {
            val view = inflate(R.layout.item_add_clone, parent)
            view.tag = ADD_TAG
            return AddCloneVH(view)
        }
        return try {
            AppsVH(inflate(R.layout.item_app, parent), userId, onMoreClick)
        } catch (e: Exception) {
            Log.e(TAG, "Error creating ViewHolder: ${e.message}")

            FallbackAppsVH(inflate(R.layout.item_app, parent), userId, onMoreClick)
        }
    }

    class AddCloneVH(itemView: View) : RVHolder<AppInfo>(itemView) {
        override fun setContent(item: AppInfo, isSelected: Boolean, payload: Any?) {
            // Static dashed "add clone" card; click handled by fragment.
        }
    }

    class AppsVH(
        itemView: View,
        private val userId: Int,
        private val onMoreClick: ((AppInfo) -> Unit)?
    ) : RVHolder<AppInfo>(itemView) {
        val binding = ItemAppBinding.bind(itemView)
        private var currentIcon: Drawable? = null
        private var isAttached = false

        init {
            try {
                
                binding.icon.scaleType = ImageView.ScaleType.CENTER_CROP
                
                
                itemView.viewTreeObserver.addOnPreDrawListener(object : ViewTreeObserver.OnPreDrawListener {
                    override fun onPreDraw(): Boolean {
                        if (isAttached) {
                            itemView.viewTreeObserver.removeOnPreDrawListener(this)
                        }
                        return true
                    }
                })
            } catch (e: Exception) {
                Log.e(TAG, "Error initializing ViewHolder: ${e.message}")
            }
        }

        override fun setContent(item: AppInfo, isSelected: Boolean, payload: Any?) {
            try {
                
                setIconSafely(item.icon, item.packageName)
                
                
                binding.name.text = item.name ?: binding.root.context.getString(R.string.unknown_app)
                
                
                if (item.isXpModule) {
                    binding.cornerLabel.visibility = View.VISIBLE
                } else {
                    binding.cornerLabel.visibility = View.INVISIBLE
                }

                if (item.packageName == GMS_GROUP_PACKAGE) {
                    // Group tile: GMS glyph, service count pill, no menu.
                    binding.icon.setImageResource(R.drawable.ic_set_gms)
                    val pad = (10 * itemView.resources.displayMetrics.density).toInt()
                    binding.icon.setPadding(pad, pad, pad, pad)
                    binding.moreBtn.visibility = View.GONE
                    binding.statusPill.setBackgroundResource(R.drawable.bg_status_space)
                    binding.statusPill.setTextColor(
                        androidx.core.content.ContextCompat.getColor(
                            binding.root.context, R.color.primary
                        )
                    )
                    binding.statusPill.text = item.sourceDir
                } else {
                    binding.icon.setPadding(0, 0, 0, 0)
                    binding.moreBtn.visibility = View.VISIBLE
                    bindStatusPill(binding, item, userId)
                    binding.moreBtn.setOnClickListener { onMoreClick?.invoke(item) }
                }

                isAttached = true
                
            } catch (e: Exception) {
                Log.e(TAG, "Error setting content for ${item.packageName}: ${e.message}")
                setSafeDefaults()
            }
        }

        private fun setIconSafely(icon: Drawable?, packageName: String) {
            try {
                if (icon != null) {
                    
                    val optimizedIcon = optimizeIcon(icon)
                    binding.icon.setImageDrawable(optimizedIcon)
                    currentIcon = optimizedIcon
                } else {
                    
                    binding.icon.setImageDrawable(createDefaultIcon())
                    currentIcon = null
                }
            } catch (e: Exception) {
                Log.w(TAG, "Failed to set icon for $packageName: ${e.message}")
                binding.icon.setImageDrawable(createDefaultIcon())
                currentIcon = null
            }
        }

        private fun optimizeIcon(icon: Drawable): Drawable {
            return try {
                
                if (icon is BitmapDrawable) {
                    val bitmap = icon.bitmap
                    if (bitmap.width > MAX_ICON_SIZE || bitmap.height > MAX_ICON_SIZE) {
                        
                        val scaledBitmap = Bitmap.createScaledBitmap(
                            bitmap, MAX_ICON_SIZE, MAX_ICON_SIZE, true
                        )
                        BitmapDrawable(itemView.resources, scaledBitmap)
                    } else {
                        icon
                    }
                } else {
                    icon
                }
            } catch (e: Exception) {
                Log.w(TAG, "Error optimizing icon: ${e.message}")
                icon
            }
        }

        private fun createDefaultIcon(): Drawable {
            return try {
                ColorDrawable(DEFAULT_ICON_COLOR)
            } catch (e: Exception) {
                Log.w(TAG, "Error creating default icon: ${e.message}")
                ColorDrawable(Color.GRAY)
            }
        }

        private fun setSafeDefaults() {
            try {
                binding.icon.setImageDrawable(createDefaultIcon())
                binding.name.text = binding.root.context.getString(R.string.unknown_app)
                binding.cornerLabel.visibility = View.INVISIBLE
            } catch (e: Exception) {
                Log.e(TAG, "Error setting safe defaults: ${e.message}")
            }
        }
    }

    
    class FallbackAppsVH(
        itemView: View,
        private val userId: Int,
        private val onMoreClick: ((AppInfo) -> Unit)?
    ) : RVHolder<AppInfo>(itemView) {
        val binding = ItemAppBinding.bind(itemView)

        override fun setContent(item: AppInfo, isSelected: Boolean, payload: Any?) {
            try {

                binding.icon.setImageDrawable(ColorDrawable(DEFAULT_ICON_COLOR))
                binding.name.text = item.name ?: binding.root.context.getString(R.string.unknown_app)
                binding.cornerLabel.visibility = View.INVISIBLE
                bindStatusPill(binding, item, userId)
                binding.moreBtn.setOnClickListener { onMoreClick?.invoke(item) }
            } catch (e: Exception) {
                Log.e(TAG, "Error in fallback ViewHolder: ${e.message}")
            }
        }
    }
}
