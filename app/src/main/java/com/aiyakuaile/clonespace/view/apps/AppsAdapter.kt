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
    private val onMoreClick: ((AppInfo) -> Unit)? = null,
    private val onOpenClick: ((AppInfo) -> Unit)? = null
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

    }

    override fun createViewHolder(parent: ViewGroup?, viewType: Int, item: Any): RVHolder<out Any> {
        if (item is AppInfo && item.packageName == ADD_PACKAGE) {
            val view = inflate(R.layout.item_add_clone, parent)
            view.tag = ADD_TAG
            return AddCloneVH(view)
        }
        return try {
            AppsVH(inflate(R.layout.item_app, parent), userId, onMoreClick, onOpenClick)
        } catch (e: Exception) {
            Log.e(TAG, "Error creating ViewHolder: ${e.message}")

            FallbackAppsVH(inflate(R.layout.item_app, parent), userId, onMoreClick, onOpenClick)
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
        private val onMoreClick: ((AppInfo) -> Unit)?,
        private val onOpenClick: ((AppInfo) -> Unit)?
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

                if (item.packageName == GMS_GROUP_PACKAGE) {
                    // Group tile: GMS glyph; icon and button both open the
                    // services list (no more menu for the group).
                    binding.icon.setImageResource(R.drawable.ic_set_gms)
                    val pad = (10 * itemView.resources.displayMetrics.density).toInt()
                    binding.icon.setPadding(pad, pad, pad, pad)
                    binding.openBtn.setText(R.string.clone_view)
                    binding.iconFrame.setOnClickListener { onOpenClick?.invoke(item) }
                } else {
                    binding.icon.setPadding(0, 0, 0, 0)
                    binding.openBtn.setText(R.string.clone_open)
                    // Icon tap = more menu; Open button / card body = launch.
                    binding.iconFrame.setOnClickListener { onMoreClick?.invoke(item) }
                }
                binding.openBtn.setOnClickListener { onOpenClick?.invoke(item) }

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
            } catch (e: Exception) {
                Log.e(TAG, "Error setting safe defaults: ${e.message}")
            }
        }
    }

    
    class FallbackAppsVH(
        itemView: View,
        private val userId: Int,
        private val onMoreClick: ((AppInfo) -> Unit)?,
        private val onOpenClick: ((AppInfo) -> Unit)?
    ) : RVHolder<AppInfo>(itemView) {
        val binding = ItemAppBinding.bind(itemView)

        override fun setContent(item: AppInfo, isSelected: Boolean, payload: Any?) {
            try {

                binding.icon.setImageDrawable(ColorDrawable(DEFAULT_ICON_COLOR))
                binding.name.text = item.name ?: binding.root.context.getString(R.string.unknown_app)
                if (item.packageName == GMS_GROUP_PACKAGE) {
                    binding.openBtn.setText(R.string.clone_view)
                    binding.iconFrame.setOnClickListener { onOpenClick?.invoke(item) }
                } else {
                    binding.openBtn.setText(R.string.clone_open)
                    binding.iconFrame.setOnClickListener { onMoreClick?.invoke(item) }
                }
                binding.openBtn.setOnClickListener { onOpenClick?.invoke(item) }
            } catch (e: Exception) {
                Log.e(TAG, "Error in fallback ViewHolder: ${e.message}")
            }
        }
    }
}
