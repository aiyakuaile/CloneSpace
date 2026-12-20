package top.niunaijun.blackboxa.view.main

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.core.content.edit
import androidx.viewpager2.widget.ViewPager2
import com.afollestad.materialdialogs.MaterialDialog
import com.afollestad.materialdialogs.input.input
import top.niunaijun.blackbox.BlackBoxCore
import top.niunaijun.blackboxa.R
import top.niunaijun.blackboxa.app.AppManager
import top.niunaijun.blackboxa.databinding.ActivityMainBinding
import top.niunaijun.blackboxa.util.inflate
import top.niunaijun.blackboxa.view.apps.AppsFragment
import top.niunaijun.blackboxa.view.base.LoadingActivity
import top.niunaijun.blackboxa.view.fake.FakeManagerActivity
import top.niunaijun.blackboxa.view.list.ListActivity
import top.niunaijun.blackboxa.view.setting.SettingActivity

class MainActivity : LoadingActivity() {

    private val viewBinding: ActivityMainBinding by inflate()

    private lateinit var mViewPagerAdapter: ViewPagerAdapter

    private val fragmentList = mutableListOf<AppsFragment>()

    private var currentUser = 0

    /** Real existing space user ids (trailing empty page is not in here). */
    private var existingUserIds: Set<Int> = emptySet()

    /** Clone count per space user id, refreshed asynchronously. */
    private val cloneCounts = mutableMapOf<Int, Int>()

    private var countRefreshGeneration = 0

    companion object {
        private const val TAG = "MainActivity"
        private const val STORAGE_PERMISSION_REQUEST_CODE = 1001

        fun start(context: Context) {
            val intent = Intent(context, MainActivity::class.java)
            context.startActivity(intent)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        try {
            super.onCreate(savedInstanceState)

            try {
                BlackBoxCore.get().onBeforeMainActivityOnCreate(this)
            } catch (e: Exception) {
                Log.e(TAG, "Error in onBeforeMainActivityOnCreate: ${e.message}")
            }

            setContentView(viewBinding.root)
            initHeader()
            initViewPager()

            
            checkStoragePermission()

            

            try {
                BlackBoxCore.get().onAfterMainActivityOnCreate(this)
            } catch (e: Exception) {
                Log.e(TAG, "Error in onAfterMainActivityOnCreate: ${e.message}")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Critical error in onCreate: ${e.message}")
            
            showErrorDialog("Failed to initialize app: ${e.message}")
        }
    }

    private fun checkStoragePermission() {
        try {
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.R) {
                
                if (!android.os.Environment.isExternalStorageManager()) {
                    Log.w(TAG, "MANAGE_EXTERNAL_STORAGE permission not granted")
                    showStoragePermissionDialog()
                }
            } else {
                
                if (androidx.core.content.ContextCompat.checkSelfPermission(
                                this,
                                android.Manifest.permission.WRITE_EXTERNAL_STORAGE
                        ) != android.content.pm.PackageManager.PERMISSION_GRANTED ||
                                androidx.core.content.ContextCompat.checkSelfPermission(
                                        this,
                                        android.Manifest.permission.READ_EXTERNAL_STORAGE
                                ) != android.content.pm.PackageManager.PERMISSION_GRANTED
                ) {
                    Log.w(
                            TAG,
                            "Storage permissions not granted on Android ${android.os.Build.VERSION.SDK_INT}"
                    )
                    requestLegacyStoragePermission()
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error checking storage permission: ${e.message}")
        }
    }

    private fun requestLegacyStoragePermission() {
        try {
            androidx.core.app.ActivityCompat.requestPermissions(
                    this,
                    arrayOf(
                            android.Manifest.permission.READ_EXTERNAL_STORAGE,
                            android.Manifest.permission.WRITE_EXTERNAL_STORAGE
                    ),
                    STORAGE_PERMISSION_REQUEST_CODE
            )
        } catch (e: Exception) {
            Log.e(TAG, "Error requesting storage permission: ${e.message}")
        }
    }

    override fun onRequestPermissionsResult(
            requestCode: Int,
            permissions: Array<out String>,
            grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == STORAGE_PERMISSION_REQUEST_CODE) {
            if (grantResults.isNotEmpty() &&
                            grantResults.all {
                                it == android.content.pm.PackageManager.PERMISSION_GRANTED
                            }
            ) {
                Log.d(TAG, "Storage permissions granted")
            } else {
                Log.w(TAG, "Storage permissions denied")
            }
        }
    }

    private fun showStoragePermissionDialog() {
        try {
            MaterialDialog(this).show {
                title(text = "Storage Permission Required")
                message(
                        text =
                                "This app needs 'All Files Access' permission to properly run sandboxed apps. Without this permission, some apps may not work correctly.\n\nPlease grant permission in the next screen."
                )
                positiveButton(text = "Grant Permission") { openAllFilesAccessSettings() }
                negativeButton(text = "Later") { Log.w(TAG, "User postponed storage permission") }
                cancelable(false)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error showing storage permission dialog: ${e.message}")
        }
    }

    private fun openAllFilesAccessSettings() {
        try {
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.R) {
                val intent =
                        Intent(
                                android.provider.Settings
                                        .ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION
                        )
                intent.data = Uri.parse("package:$packageName")
                storagePermissionResult.launch(intent)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error opening storage settings: ${e.message}")
            
            try {
                val intent =
                        Intent(android.provider.Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION)
                storagePermissionResult.launch(intent)
            } catch (e2: Exception) {
                Log.e(TAG, "Error opening fallback storage settings: ${e2.message}")
            }
        }
    }

    private val storagePermissionResult =
            registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
                try {
                    if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.R) {
                        if (android.os.Environment.isExternalStorageManager()) {
                            Log.d(TAG, "Storage permission granted!")
                        } else {
                            Log.w(TAG, "Storage permission still not granted")
                        }
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "Error handling storage permission result: ${e.message}")
                }
            }

    
    private fun showErrorDialog(message: String) {
        try {
            MaterialDialog(this).show {
                title(text = "Error")
                message(text = message)
                positiveButton(text = "OK") { finish() }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error showing error dialog: ${e.message}")
            finish()
        }
    }

    private fun initHeader() {
        try {
            viewBinding.btnSettings.setOnClickListener { SettingActivity.start(this) }
            viewBinding.btnFakeLocation.setOnClickListener {
                val intent = Intent(this, FakeManagerActivity::class.java)
                intent.putExtra("userID", currentUser)
                startActivity(intent)
            }
            // Space remark editing (was toolbar subtitle) now lives on the
            // header subtitle.
            viewBinding.headerSubtitle.setOnClickListener {
                try {
                    val saved = AppManager.mRemarkSharedPreferences
                        .getString("Remark$currentUser", "")
                    MaterialDialog(this).show {
                        title(res = R.string.userRemark)
                        input(
                            hintRes = R.string.userRemark,
                            prefill = saved ?: ""
                        ) { _, input ->
                            try {
                                AppManager.mRemarkSharedPreferences.edit {
                                    putString("Remark$currentUser", input.toString())
                                }
                                updateUserRemark(currentUser)
                            } catch (e: Exception) {
                                Log.e(TAG, "Error saving user remark: ${e.message}")
                            }
                        }
                        positiveButton(res = R.string.done)
                        negativeButton(res = R.string.cancel)
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "Error showing remark dialog: ${e.message}")
                }
            }
            updateHeaderCounts()
        } catch (e: Exception) {
            Log.e(TAG, "Error in initHeader: ${e.message}")
        }
    }

    override fun onResume() {
        super.onResume()
        refreshCloneCounts()
    }

    /** Called by AppsFragment when its clone list loads. */
    fun onSpaceCloneCount(userId: Int, count: Int) {
        if (cloneCounts[userId] == count) return
        cloneCounts[userId] = count
        updateHeaderCounts()
        buildSpaceTabs()
    }

    private fun refreshCloneCounts() {
        val generation = ++countRefreshGeneration
        Thread {
            try {
                val users = BlackBoxCore.get().users
                val counts = mutableMapOf<Int, Int>()
                users.forEach { user ->
                    counts[user.id] = try {
                        BlackBoxCore.get()
                            .getInstalledApplications(0, user.id)?.size ?: 0
                    } catch (e: Exception) {
                        0
                    }
                }
                runOnUiThread {
                    if (isFinishing || isDestroyed) return@runOnUiThread
                    if (generation != countRefreshGeneration) return@runOnUiThread
                    existingUserIds = counts.keys.toSet()
                    cloneCounts.clear()
                    cloneCounts.putAll(counts)
                    buildSpaceTabs()
                    updateHeaderCounts()
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error refreshing clone counts: ${e.message}")
            }
        }.start()
    }

    private fun updateHeaderCounts() {
        try {
            viewBinding.headerCount.text =
                getString(R.string.created_clones, cloneCounts.values.sum())
            viewBinding.cloneCountText.text =
                getString(R.string.total_clones, cloneCounts[currentUser] ?: 0)
        } catch (e: Exception) {
            Log.e(TAG, "Error updating header counts: ${e.message}")
        }
    }

    private fun initViewPager() {
        try {
            val userList = BlackBoxCore.get().users
            existingUserIds = userList.map { it.id }.toSet()
            userList.forEach { fragmentList.add(AppsFragment.newInstance(it.id)) }

            currentUser = userList.firstOrNull()?.id ?: 0
            // Trailing empty page: next user id, created on first clone add.
            val nextUserId = (userList.maxOfOrNull { it.id } ?: -1) + 1
            fragmentList.add(AppsFragment.newInstance(nextUserId))

            mViewPagerAdapter = ViewPagerAdapter(this)
            mViewPagerAdapter.replaceData(fragmentList)
            viewBinding.viewPager.adapter = mViewPagerAdapter
            buildSpaceTabs()
            updateUserRemark(currentUser)
            viewBinding.viewPager.registerOnPageChangeCallback(
                    object : ViewPager2.OnPageChangeCallback() {
                        override fun onPageSelected(position: Int) {
                            try {
                                super.onPageSelected(position)
                                currentUser = fragmentList[position].spaceId
                                selectSpaceTab(position)
                                updateUserRemark(currentUser)
                                updateHeaderCounts()
                            } catch (e: Exception) {
                                Log.e(TAG, "Error in onPageSelected: ${e.message}")
                            }
                        }
                    }
            )
        } catch (e: Exception) {
            Log.e(TAG, "Error in initViewPager: ${e.message}")
        }
    }

    private fun buildSpaceTabs() {
        try {
            val container = viewBinding.spaceTabs
            val savedScrollX = viewBinding.spaceTabsScroll.scrollX
            container.removeAllViews()
            val density = resources.displayMetrics.density
            val selectedIndex = viewBinding.viewPager.currentItem
            fragmentList.forEachIndexed { index, fragment ->
                val userId = fragment.spaceId
                val isNewSpace = userId !in existingUserIds
                val selected = index == selectedIndex
                val card = LayoutInflater.from(this)
                    .inflate(R.layout.item_space_card, container, false)
                val title = card.findViewById<TextView>(R.id.spaceTitle)
                val sub = card.findViewById<TextView>(R.id.spaceSub)
                val icon = card.findViewById<ImageView>(R.id.spaceIcon)
                val check = card.findViewById<ImageView>(R.id.spaceCheck)
                val newContent = card.findViewById<View>(R.id.spaceNewContent)
                val normalContent = card.findViewById<View>(R.id.spaceTitle)
                    .parent as View

                if (isNewSpace && !selected) {
                    card.setBackgroundResource(R.drawable.bg_dashed_card)
                    normalContent.visibility = View.GONE
                    newContent.visibility = View.VISIBLE
                    check.visibility = View.GONE
                } else {
                    newContent.visibility = View.GONE
                    normalContent.visibility = View.VISIBLE
                    title.text = getString(R.string.space_name, userId + 1)
                    val count = cloneCounts[userId] ?: 0
                    sub.text = if (selected) {
                        getString(R.string.space_current_count, count)
                    } else {
                        getString(R.string.space_clone_count, count)
                    }
                    if (selected) {
                        card.setBackgroundResource(R.drawable.bg_space_selected)
                        title.setTextColor(
                            ContextCompat.getColor(this, R.color.white)
                        )
                        sub.setTextColor(
                            ContextCompat.getColor(this, R.color.brand_cream)
                        )
                        icon.setColorFilter(
                            ContextCompat.getColor(this, R.color.white)
                        )
                        check.visibility = View.VISIBLE
                    } else {
                        card.setBackgroundResource(R.drawable.bg_space_card)
                        title.setTextColor(
                            ContextCompat.getColor(this, R.color.primary)
                        )
                        sub.setTextColor(
                            ContextCompat.getColor(this, R.color.secondary_text)
                        )
                        icon.clearColorFilter()
                        check.visibility = View.GONE
                    }
                }
                val screenWidthDp = resources.displayMetrics.widthPixels / density
                val cardWidthDp = ((screenWidthDp - 32 - 24) / 3)
                    .coerceIn(104f, 124f)
                val lp = LinearLayout.LayoutParams(
                    (cardWidthDp * density).toInt(), (96 * density).toInt()
                )
                if (index > 0) lp.marginStart = (12 * density).toInt()
                card.layoutParams = lp
                card.setOnClickListener {
                    viewBinding.viewPager.setCurrentItem(index, true)
                }
                container.addView(card)
            }
            if (savedScrollX > 0) {
                viewBinding.spaceTabsScroll.post {
                    viewBinding.spaceTabsScroll.scrollTo(savedScrollX, 0)
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error in buildSpaceTabs: ${e.message}")
        }
    }

    private fun selectSpaceTab(position: Int) {
        try {
            buildSpaceTabs()
            val container = viewBinding.spaceTabs
            container.getChildAt(position)?.let { tab ->
                viewBinding.spaceTabsScroll.post {
                    viewBinding.spaceTabsScroll.smoothScrollTo(
                        tab.left - (viewBinding.spaceTabsScroll.width - tab.width) / 2, 0
                    )
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error in selectSpaceTab: ${e.message}")
        }
    }


    /** Add-app flow for a real space user id (not pager position). */
    fun openAddApp(userId: Int) {
        try {
            val intent = Intent(this, ListActivity::class.java)
            intent.putExtra("userID", userId)
            apkPathResult.launch(intent)
        } catch (e: Exception) {
            Log.e(TAG, "Error launching ListActivity: ${e.message}")
        }
    }


    fun scanUser() {
        try {
            val userList = BlackBoxCore.get().users
            existingUserIds = userList.map { it.id }.toSet()

            // Keep exactly one trailing empty page after the real spaces.
            while (fragmentList.size < userList.size + 1) {
                val usedIds = fragmentList.map { it.spaceId }.toSet()
                var nextUserId = (userList.maxOfOrNull { it.id } ?: -1) + 1
                while (nextUserId in usedIds) nextUserId++
                fragmentList.add(AppsFragment.newInstance(nextUserId))
            }
            while (fragmentList.size > userList.size + 1) {
                fragmentList.removeLast()
            }

            mViewPagerAdapter.notifyDataSetChanged()
            val current = viewBinding.viewPager.currentItem
                .coerceIn(0, fragmentList.lastIndex)
            currentUser = fragmentList[current].spaceId
            updateUserRemark(currentUser)
            updateHeaderCounts()
            buildSpaceTabs()
            refreshCloneCounts()
        } catch (e: Exception) {
            Log.e(TAG, "Error scanning user: ${e.message}")
        }
    }

    private fun updateUserRemark(userId: Int) {
        try {
            val remark =
                AppManager.mRemarkSharedPreferences.getString("Remark$userId", "")
            viewBinding.headerSubtitle.text =
                if (remark.isNullOrEmpty() || remark == "User $userId") {
                    getString(R.string.home_slogan)
                } else {
                    remark
                }
        } catch (e: Exception) {
            Log.e(TAG, "Error updating user remark: ${e.message}")
        }
    }

    private val apkPathResult =
            registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
                try {
                    if (it.resultCode == RESULT_OK) {
                        it.data?.let { data ->
                            val userId = data.getIntExtra("userID", 0)
                            val source = data.getStringExtra("source")
                            if (source != null) {
                                val target = fragmentList
                                    .firstOrNull { it.spaceId == userId }
                                    ?: fragmentList.getOrNull(
                                        viewBinding.viewPager.currentItem
                                    )
                                target?.installApk(source)
                            }
                        }
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "Error handling APK path result: ${e.message}")
                }
            }

}
