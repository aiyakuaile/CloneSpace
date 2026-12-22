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
import com.aiyakuaile.clonespace.util.independent.IndependentStore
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
        /** Sentinel for the trailing GMS services group tile. */
        const val GMS_GROUP_PACKAGE = "__gms_group__"
        const val GMS_TAG = "gms_group"

        /**
         * The one small CloneSpace badge at the icon's bottom-right.
         * Hidden for the GMS group tile (not a clone), when there is
         * no app icon to badge, and when the icon already carries a
         * baked-in badge (independent shell icon) so a card never
         * shows two host icons.
         */
        fun showIconBadge(item: AppInfo): Boolean =
            item.packageName != GMS_GROUP_PACKAGE &&
                item.icon != null &&
                !item.iconAlreadyBadged

        /**
         * Binds the mode pill at the icon's top-end corner so every
         * home entry says which kind of clone it is: shell
         * (independent) clones get a solid indigo "shell" pill,
         * virtual clones a pale "virtual" pill. A shell whose
         * engine is behind the host switches to the orange
         * "update available" form instead. The GMS group tile is
         * not a clone and gets no pill. Mode comes from the card's
         * own identity flag, never the store, so a same-space
         * virtual card of the same app cannot inherit the shell
         * pill. Only shell cards pay the extra PackageManager
         * lookups; shared by both holders.
         */
        fun bindModeBadge(
            badge: android.widget.TextView, userId: Int, item: AppInfo
        ) {
            if (item.packageName == GMS_GROUP_PACKAGE) {
                badge.visibility = View.GONE
                return
            }
            badge.visibility = View.VISIBLE
            if (!item.isIndependentInstall) {
                badge.setText(R.string.virtual_badge)
                badge.setBackgroundResource(R.drawable.bg_badge_virtual)
                badge.setTextColor(
                    androidx.core.content.ContextCompat.getColor(
                        badge.context, R.color.brand_indigo
                    )
                )
                return
            }
            val context = badge.context
            val updateAvailable = try {
                IndependentStore.updateInfo(context, userId, item.packageName, item.independentInstance)
                    ?.hasUpdate == true
            } catch (e: Exception) {
                Log.w(TAG, "updateInfo failed for ${item.packageName}: ${e.message}")
                false
            }
            badge.setTextColor(
                androidx.core.content.ContextCompat.getColor(
                    context, R.color.white
                )
            )
            if (updateAvailable) {
                badge.setText(R.string.independent_badge_update)
                badge.setBackgroundResource(R.drawable.bg_badge_update)
            } else {
                badge.setText(R.string.independent_badge)
                badge.setBackgroundResource(R.drawable.bg_badge_shell)
            }
        }
    }

    override fun createViewHolder(parent: ViewGroup?, viewType: Int, item: Any): RVHolder<out Any> {
        return try {
            val view = inflate(R.layout.item_app, parent)
            if (item is AppInfo && item.packageName == GMS_GROUP_PACKAGE) {
                view.tag = GMS_TAG
            }
            AppsVH(view, userId, onMoreClick, onOpenClick)
        } catch (e: Exception) {
            Log.e(TAG, "Error creating ViewHolder: ${e.message}")

            FallbackAppsVH(inflate(R.layout.item_app, parent), userId, onMoreClick, onOpenClick)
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
                
                // Rounded-square desktop tile: fill the square, clip
                // to the bg_clone_icon outline set in the layout.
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
                bindModeBadge(binding.independentBadge, userId, item)

                // Single small CloneSpace badge inside the icon's
                // bottom-right corner; see showIconBadge for the
                // GMS-tile / baked-in-badge exclusions.
                binding.iconBadge.visibility =
                    if (showIconBadge(item)) View.VISIBLE else View.GONE
                if (item.packageName == GMS_GROUP_PACKAGE) {
                    // Group tile: GMS glyph; tapping opens the services
                    // list directly (no action sheet for the group).
                    binding.icon.setImageResource(R.drawable.ic_set_gms)
                    val pad = (15 * itemView.resources.displayMetrics.density).toInt()
                    binding.icon.setPadding(pad, pad, pad, pad)
                    binding.iconFrame.setOnClickListener { onOpenClick?.invoke(item) }
                } else {
                    binding.icon.setPadding(0, 0, 0, 0)
                    // Whole entry tap = bottom action sheet (Open lives
                    // there as the primary action).
                    binding.iconFrame.setOnClickListener { onMoreClick?.invoke(item) }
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
                binding.independentBadge.visibility = View.GONE
                // Recycled holder: never leave a stale host badge
                // showing under the placeholder icon.
                binding.iconBadge.visibility = View.GONE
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
                // Placeholder icon: no host badge floating over it.
                binding.iconBadge.visibility = View.GONE
                binding.name.text = item.name ?: binding.root.context.getString(R.string.unknown_app)
                bindModeBadge(binding.independentBadge, userId, item)
                if (item.packageName == GMS_GROUP_PACKAGE) {
                    binding.iconFrame.setOnClickListener { onOpenClick?.invoke(item) }
                } else {
                    binding.iconFrame.setOnClickListener { onMoreClick?.invoke(item) }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error in fallback ViewHolder: ${e.message}")
            }
        }
    }
}
