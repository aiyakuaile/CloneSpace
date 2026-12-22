package com.aiyakuaile.clonespace.view.list

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.text.Editable
import android.text.TextWatcher
import android.view.inputmethod.InputMethodManager
import androidx.activity.result.contract.ActivityResultContracts
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import cbfg.rvadapter.RVAdapter
import com.afollestad.materialdialogs.MaterialDialog
import com.afollestad.materialdialogs.input.input
import com.aiyakuaile.clonespace.R
import com.aiyakuaile.clonespace.bean.InstalledAppBean
import com.aiyakuaile.clonespace.databinding.ActivityListBinding
import com.aiyakuaile.clonespace.util.InjectionUtil
import com.aiyakuaile.clonespace.util.inflate
import com.aiyakuaile.clonespace.util.showContent
import com.aiyakuaile.clonespace.util.showEmpty
import com.aiyakuaile.clonespace.util.showLoading
import com.aiyakuaile.clonespace.view.base.BaseActivity

class ListActivity : BaseActivity() {

    private val viewBinding: ActivityListBinding by inflate()

    private lateinit var mAdapter: RVAdapter<InstalledAppBean>

    private lateinit var viewModel: ListViewModel

    private var appList: List<InstalledAppBean> = ArrayList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(viewBinding.root)

        initToolbar(viewBinding.toolbarLayout.toolbar, R.string.installed_app, true)

        mAdapter =
                RVAdapter<InstalledAppBean>(this, ListAdapter())
                        .bind(viewBinding.recyclerView)
                        .setItemClickListener { _, item, _ -> showModeDialog(item) }

        viewBinding.recyclerView.layoutManager = LinearLayoutManager(this)

        initSearchView()
        initViewModel()
    }

    private fun initSearchView() {
        viewBinding.searchView.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                filterApp(s?.toString().orEmpty())
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun initViewModel() {
        viewModel =
                ViewModelProvider(this, InjectionUtil.getListFactory())
                        .get(ListViewModel::class.java)
        val userID = intent.getIntExtra("userID", 0)
        viewBinding.toolbarLayout.toolbar.setTitle(R.string.installed_app)
        viewBinding.stateView.showLoading()

        viewModel.loadingLiveData.observe(this) {
            // Only the apps observer decides the final state; hiding the
            // overlay here would also hide the empty state on empty results.
            if (it) {
                viewBinding.stateView.showLoading()
            }
        }

        viewModel.appsLiveData.observe(this) {
            if (it != null) {
                this.appList = it
                // The repository posts the cache first, then the refreshed
                // list; keep the current query instead of clearing it.
                filterApp(viewBinding.searchView.text?.toString().orEmpty())
                if (it.isNotEmpty()) {
                    viewBinding.stateView.showContent()
                } else {
                    viewBinding.stateView.showEmpty()
                }
            }
        }
        viewModel.getInstallAppList(userID)
    }

    private fun filterApp(newText: String) {
        // No early return on empty: a refreshed empty list must clear
        // stale rows instead of leaving them on screen.
        val newList =
                this.appList.filter {
                    it.name.contains(newText, true) or it.packageName.contains(newText, true)
                }
        mAdapter.setItems(newList)
    }

    private val openDocumentedResult =
            registerForActivityResult(ActivityResultContracts.GetContent()) {
                // Picking an APK file has no original package to repackage,
                // so it always stays on the virtualized path. Its label is
                // unknown here, so the name field starts empty (optional).
                it?.run { showNameDialog(it.toString(), MODE_VIRTUAL, "") }
            }

    /**
     * Clone mode choice: virtualized is the default (positive button),
     * independent install is the fallback for apps that fail virtualized.
     * Both modes are explained in the message before the user commits.
     */
    private fun showModeDialog(item: InstalledAppBean) {
        MaterialDialog(this).show {
            title(text = getString(R.string.clone_mode_title, item.name))
            message(
                text = getString(R.string.clone_mode_virtual_desc) +
                    "\n\n" + getString(R.string.clone_mode_independent_desc)
            )
            positiveButton(res = R.string.clone_mode_virtual) {
                showNameDialog(item.packageName, MODE_VIRTUAL, item.name)
            }
            neutralButton(res = R.string.clone_mode_independent) {
                showNameDialog(item.packageName, MODE_INDEPENDENT, item.name)
            }
            negativeButton(res = R.string.cancel)
        }
    }

    /**
     * Clone name: prefilled with the original app name, editable.
     * Uniqueness inside the space is enforced by the caller (same name
     * gets an automatic number suffix), so the field never blocks.
     */
    private fun showNameDialog(source: String, mode: String, defaultName: String) {
        MaterialDialog(this).show {
            title(res = R.string.clone_name_title)
            message(res = R.string.clone_name_message)
            input(
                hintRes = R.string.clone_name_hint,
                prefill = defaultName
            ) { _, input ->
                val name = input.toString().trim().ifEmpty { defaultName }
                finishWithResult(source, mode, name)
            }
            positiveButton(res = R.string.done)
            negativeButton(res = R.string.cancel)
        }
    }

    private fun finishWithResult(source: String, mode: String, cloneName: String) {
        intent.putExtra("source", source)
        intent.putExtra(EXTRA_MODE, mode)
        intent.putExtra(EXTRA_NAME, cloneName)
        setResult(Activity.RESULT_OK, intent)
        val imm: InputMethodManager = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
        window.peekDecorView()?.run { imm.hideSoftInputFromWindow(windowToken, 0) }
        finish()
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == R.id.list_choose) {
            openDocumentedResult.launch("application/vnd.android.package-archive")
        }
        return true
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_list, menu)

        return true
    }


    companion object {
        /** Result extra: which clone mode the user picked. */
        const val EXTRA_MODE = "mode"
        /** Result extra: user-chosen clone name (may be blank for APK files). */
        const val EXTRA_NAME = "cloneName"
        const val MODE_VIRTUAL = "virtual"
        const val MODE_INDEPENDENT = "independent"

        fun start(context: Context) {
            val intent = Intent(context, ListActivity::class.java)
            context.startActivity(intent)
        }
    }
}
