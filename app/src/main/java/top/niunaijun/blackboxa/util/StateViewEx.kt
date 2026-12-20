package top.niunaijun.blackboxa.util

import android.view.View
import top.niunaijun.blackboxa.R

/** Empty/loading overlay (layout_state.xml) replacing the old StateView AAR. */
fun View.showEmpty() {
    visibility = View.VISIBLE
    findViewById<View>(R.id.stateEmpty)?.visibility = View.VISIBLE
    findViewById<View>(R.id.stateLoading)?.visibility = View.GONE
}

fun View.showLoading() {
    visibility = View.VISIBLE
    findViewById<View>(R.id.stateEmpty)?.visibility = View.GONE
    findViewById<View>(R.id.stateLoading)?.visibility = View.VISIBLE
}

fun View.showContent() {
    visibility = View.GONE
}
