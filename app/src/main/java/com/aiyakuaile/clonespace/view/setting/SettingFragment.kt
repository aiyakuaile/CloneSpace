package com.aiyakuaile.clonespace.view.setting

import android.os.Bundle
import androidx.preference.Preference
import androidx.preference.PreferenceFragmentCompat
import com.aiyakuaile.clonespace.engine.CloneSpaceCore
import com.aiyakuaile.clonespace.R
import com.aiyakuaile.clonespace.app.AppManager
import com.aiyakuaile.clonespace.util.toast
import com.afollestad.materialdialogs.MaterialDialog
import com.aiyakuaile.clonespace.view.gms.GmsManagerActivity

class SettingFragment : PreferenceFragmentCompat() {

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
