package com.aiyakuaile.clonespace.view.setting

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.preference.Preference
import androidx.preference.SwitchPreferenceCompat
import androidx.preference.PreferenceFragmentCompat
import com.aiyakuaile.clonespace.engine.CloneSpaceCore
import com.aiyakuaile.clonespace.R
import com.aiyakuaile.clonespace.app.AppManager
import com.aiyakuaile.clonespace.util.toast
import com.afollestad.materialdialogs.MaterialDialog
import com.aiyakuaile.clonespace.util.AppLockManager
import com.aiyakuaile.clonespace.util.UpdateChecker
import com.aiyakuaile.clonespace.view.gms.GmsManagerActivity
import com.aiyakuaile.clonespace.view.lock.LockActivity

class SettingFragment : PreferenceFragmentCompat() {

    private var pendingLockAction: String? = null

    private val lockLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            when (pendingLockAction) {
                LockActivity.MODE_VERIFY -> AppLockManager.disable(requireContext())
                // SETUP / CHANGE already stored the new PIN in LockActivity.
            }
        }
        pendingLockAction = null
        refreshAppLock()
    }

    override fun onViewCreated(view: android.view.View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val density = resources.displayMetrics.density
        listView.setPadding((16 * density).toInt(), (4 * density).toInt(), (16 * density).toInt(), (24 * density).toInt())
        listView.clipToPadding = false
    }

    override fun onCreatePreferences(savedInstanceState: Bundle?, rootKey: String?) {
        setPreferencesFromResource(R.xml.setting, rootKey)

        initGms()
        initDeviceProfile()
        initAppLock()
        initAbout()

        invalidHideState {
            val rootHidePreference: Preference = (findPreference("root_hide")!!)
            val hideRoot = AppManager.mCloneSpaceLoader.hideRoot()
            rootHidePreference.setDefaultValue(hideRoot)
            rootHidePreference
        }

        invalidHideState {
            val daemonPreference: Preference = (findPreference("daemon_enable")!!)
            val mDaemonEnable = AppManager.mCloneSpaceLoader.daemonEnable()
            daemonPreference.setDefaultValue(mDaemonEnable)
            daemonPreference
        }

        invalidHideState {
            val disableFlagSecurePreference: Preference = (findPreference("disable_flag_secure")!!)
            val mDisableFlagSecure = AppManager.mCloneSpaceLoader.disableFlagSecure()
            disableFlagSecurePreference.setDefaultValue(mDisableFlagSecure)
            disableFlagSecurePreference
        }

    }

    private fun initAbout() {
        val versionPreference: Preference = findPreference("about_version")!!
        versionPreference.summary = UpdateChecker.currentVersion(requireContext())
        val updatePreference: Preference = findPreference("check_update")!!
        updatePreference.setOnPreferenceClickListener {
            UpdateChecker.check(requireActivity(), manual = true)
            true
        }
    }

    private fun initDeviceProfile() {
        val userId = arguments?.getInt(SettingActivity.EXTRA_USER_ID, 0) ?: 0
        val profilePreference: Preference = findPreference("device_profile")!!
        fun refresh() {
            val profile = CloneSpaceCore.get().getDeviceProfile(userId)
            profilePreference.title = getString(R.string.space_name, userId + 1)
            profilePreference.summary = getString(
                R.string.device_profile_summary,
                profile.displayModel(),
                profile.release,
                profile.androidId.take(8)
            )
        }
        refresh()
        val regeneratePreference: Preference = findPreference("device_profile_regenerate")!!
        regeneratePreference.setOnPreferenceClickListener {
            MaterialDialog(requireContext()).show {
                title(res = R.string.device_profile_regenerate_title)
                message(res = R.string.device_profile_regenerate_message)
                positiveButton(res = R.string.done) {
                    CloneSpaceCore.get().regenerateDeviceProfile(userId)
                    refresh()
                    toast(R.string.restart_module)
                }
                negativeButton(res = R.string.cancel)
            }
            true
        }
    }

    private fun initAppLock() {
        val enablePref: SwitchPreferenceCompat = findPreference("app_lock_enable")!!
        val changePref: Preference = findPreference("app_lock_change")!!
        val biometricPref: SwitchPreferenceCompat = findPreference("app_lock_biometric")!!

        enablePref.setOnPreferenceChangeListener { _, newValue ->
            val mode = if (newValue == true) LockActivity.MODE_SETUP else LockActivity.MODE_VERIFY
            pendingLockAction = mode
            lockLauncher.launch(
                Intent(requireContext(), LockActivity::class.java)
                    .putExtra(LockActivity.EXTRA_MODE, mode)
            )
            // State only changes after LockActivity succeeds; refreshAppLock syncs the switch.
            false
        }
        changePref.setOnPreferenceClickListener {
            pendingLockAction = LockActivity.MODE_CHANGE
            lockLauncher.launch(
                Intent(requireContext(), LockActivity::class.java)
                    .putExtra(LockActivity.EXTRA_MODE, LockActivity.MODE_CHANGE)
            )
            true
        }
        biometricPref.setOnPreferenceChangeListener { _, newValue ->
            AppLockManager.setBiometricEnabled(requireContext(), newValue == true)
            true
        }
        refreshAppLock()
    }

    private fun refreshAppLock() {
        if (!isAdded) return
        val ctx = requireContext()
        val enabled = AppLockManager.isEnabled(ctx)
        val enablePref: SwitchPreferenceCompat = findPreference("app_lock_enable") ?: return
        val changePref: Preference = findPreference("app_lock_change") ?: return
        val biometricPref: SwitchPreferenceCompat =
            findPreference("app_lock_biometric") ?: return
        enablePref.isChecked = enabled
        changePref.isVisible = enabled
        val biometricAvailable = AppLockManager.isBiometricAvailable(ctx)
        biometricPref.isVisible = enabled
        biometricPref.isEnabled = biometricAvailable
        biometricPref.isChecked = enabled && biometricAvailable &&
            AppLockManager.isBiometricEnabled(ctx)
        biometricPref.summary = getString(
            if (biometricAvailable) R.string.app_lock_biometric_summary
            else R.string.app_lock_biometric_unavailable
        )
    }

    private fun initGms() {
        val gmsManagerPreference: Preference = (findPreference("gms_manager")!!)

        if (CloneSpaceCore.get().isSupportGms) {

            gmsManagerPreference.setOnPreferenceClickListener {
                GmsManagerActivity.start(requireContext())
                true
            }
        } else {
            gmsManagerPreference.summary = getString(R.string.no_gms)
            gmsManagerPreference.isEnabled = false
        }
    }

    private fun invalidHideState(block: () -> Preference) {
        val pref = block()
        pref.setOnPreferenceChangeListener { preference, newValue ->
            val tmpHide = (newValue == true)
            when (preference.key) {
                "root_hide" -> {

                    AppManager.mCloneSpaceLoader.invalidHideRoot(tmpHide)
                }
                "daemon_enable" -> {
                    AppManager.mCloneSpaceLoader.invalidDaemonEnable(tmpHide)
                }
                "disable_flag_secure" -> {
                    AppManager.mCloneSpaceLoader.invalidDisableFlagSecure(tmpHide)
                }
            }

            toast(R.string.restart_module)
            return@setOnPreferenceChangeListener true
        }
    }
}
