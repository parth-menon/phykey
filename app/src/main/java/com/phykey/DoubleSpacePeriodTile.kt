package com.phykey

import android.accessibilityservice.AccessibilityServiceInfo
import android.annotation.SuppressLint
import android.app.PendingIntent
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import android.view.accessibility.AccessibilityManager
import androidx.core.content.edit

private const val PREFS = "settings"
private const val KEY_ON = "on"
private const val SETTINGS_HIGHLIGHT_KEY = ":settings:fragment_args_key"
private const val SETTINGS_FRAGMENT_ARGS = ":settings:show_fragment_args"

internal fun Context.isFeatureOn() =
    getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean(KEY_ON, true)

class DoubleSpacePeriodTile : TileService() {

    override fun onStartListening() = updateTile()

    override fun onClick() {
        when {
            isServiceRunning() -> {
                getSharedPreferences(PREFS, MODE_PRIVATE).edit {
                    putBoolean(
                        KEY_ON,
                        !isFeatureOn()
                    )
                }
                updateTile()
            }
            isLocked -> unlockAndRun { openServiceSettings() }
            else -> openServiceSettings()
        }
    }

    private fun updateTile() {
        val tile = qsTile ?: return
        val running = isServiceRunning()
        val on = running && isFeatureOn()
        tile.state = if (on) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            tile.subtitle =
                when {
                    !running -> "Tap to set up"
                    on -> "On"
                    else -> "Off"
                }
        }
        tile.updateTile()
    }

    private fun isServiceRunning() =
        getSystemService(AccessibilityManager::class.java)
            .getEnabledAccessibilityServiceList(AccessibilityServiceInfo.FEEDBACK_ALL_MASK)
            .any { it.resolveInfo.serviceInfo.packageName == packageName }

    @SuppressLint("StartActivityAndCollapseDeprecated")
    private fun openServiceSettings() {
        val service = ComponentName(this, DoubleSpacePeriodService::class.java).flattenToString()
        val intent =
            Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
                .putExtra(SETTINGS_HIGHLIGHT_KEY, service)
                .putExtra(
                    SETTINGS_FRAGMENT_ARGS,
                    Bundle().apply { putString(SETTINGS_HIGHLIGHT_KEY, service) },
                )
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startActivityAndCollapse(
                PendingIntent.getActivity(this, 0, intent, PendingIntent.FLAG_IMMUTABLE),
            )
        } else {
            startActivityAndCollapse(intent)
        }
    }
}