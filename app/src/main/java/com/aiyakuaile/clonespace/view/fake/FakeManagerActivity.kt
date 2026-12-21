package com.aiyakuaile.clonespace.view.fake

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.preference.PreferenceManager
import com.aiyakuaile.clonespace.R
import com.aiyakuaile.clonespace.databinding.ActivityFakeLocationBinding
import com.aiyakuaile.clonespace.engine.entity.location.BLocation
import com.aiyakuaile.clonespace.engine.fake.frameworks.BLocationManager
import com.aiyakuaile.clonespace.util.inflate
import com.aiyakuaile.clonespace.util.toast
import com.aiyakuaile.clonespace.view.base.BaseActivity
import org.osmdroid.config.Configuration
import org.osmdroid.events.MapEventsReceiver
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.overlay.MapEventsOverlay
import org.osmdroid.views.overlay.Marker
import java.util.Locale

/**
 * Per-space virtual location: one toggle + one map point for the whole
 * space, applied to every clone inside it.
 */
class FakeManagerActivity : BaseActivity() {

    private val viewBinding: ActivityFakeLocationBinding by inflate()

    private lateinit var point: GeoPoint
    private lateinit var marker: Marker

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Configuration.getInstance().load(this, PreferenceManager.getDefaultSharedPreferences(this))
        setContentView(viewBinding.root)
        initToolbar(viewBinding.toolbarLayout.toolbar, R.string.fake_location, true)

        val userId = currentUserID()
        val saved = BLocationManager.getSpaceLocation(userId)
        point = if (saved != null && !saved.isEmpty) {
            GeoPoint(saved.latitude, saved.longitude)
        } else {
            GeoPoint(30.2736, 120.1563)
        }

        viewBinding.spaceTitle.text = getString(
            R.string.fake_location_space_title, getString(R.string.space_name, userId + 1)
        )
        viewBinding.enableSwitch.isChecked = BLocationManager.isSpaceFakeLocationEnabled(userId)
        viewBinding.enableSwitch.setOnCheckedChangeListener { _, checked ->
            BLocationManager.setSpaceLocation(userId, checked, BLocation(point.latitude, point.longitude))
            toast(
                getString(
                    if (checked) R.string.fake_location_enabled else R.string.fake_location_disabled,
                    getString(R.string.space_name, userId + 1)
                )
            )
        }

        setupMap()
        updateCoords()

        viewBinding.saveButton.setOnClickListener {
            BLocationManager.setSpaceLocation(
                userId, viewBinding.enableSwitch.isChecked,
                BLocation(point.latitude, point.longitude)
            )
            toast(getString(R.string.fake_location_saved))
        }
        viewBinding.clearButton.setOnClickListener {
            viewBinding.enableSwitch.isChecked = false
            BLocationManager.setSpaceLocation(userId, false, null)
            toast(getString(R.string.fake_location_cleared))
        }
    }

    private fun setupMap() {
        val map = viewBinding.map
        map.setTileSource(TileSourceFactory.MAPNIK)
        map.setMultiTouchControls(true)
        marker = Marker(map).apply {
            position = point
            setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
            isDraggable = true
            setOnMarkerDragListener(object : Marker.OnMarkerDragListener {
                override fun onMarkerDragStart(marker: Marker) {}
                override fun onMarkerDrag(marker: Marker) {
                    point = marker.position
                    updateCoords()
                }
                override fun onMarkerDragEnd(marker: Marker) {
                    point = marker.position
                    updateCoords()
                }
            })
        }
        map.overlays.add(marker)
        map.overlays.add(MapEventsOverlay(object : MapEventsReceiver {
            override fun singleTapConfirmedHelper(p: GeoPoint): Boolean {
                point = p
                marker.position = p
                map.invalidate()
                updateCoords()
                return true
            }

            override fun longPressHelper(p: GeoPoint): Boolean = false
        }))
        map.controller.setZoom(12.5)
        map.controller.setCenter(point)
    }

    private fun updateCoords() {
        viewBinding.coordsText.text = String.format(
            Locale.US, "%.6f, %.6f", point.latitude, point.longitude
        )
    }

    override fun onResume() {
        super.onResume()
        viewBinding.map.onResume()
    }

    override fun onPause() {
        super.onPause()
        viewBinding.map.onPause()
    }

    companion object {
        fun start(context: Context) {
            context.startActivity(Intent(context, FakeManagerActivity::class.java))
        }
    }
}
