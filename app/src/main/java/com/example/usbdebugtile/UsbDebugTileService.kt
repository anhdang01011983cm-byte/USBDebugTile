package com.example.usbdebugtile

import android.provider.Settings
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import android.widget.Toast

class UsbDebugTileService : TileService() {

    private fun isUsbDebuggingEnabled(): Boolean {
        return try {
            Settings.Global.getInt(contentResolver, Settings.Global.ADB_ENABLED, 0) == 1
        } catch (e: Exception) {
            false
        }
    }

    private fun updateTileState() {
        val tile = qsTile ?: return
        val enabled = isUsbDebuggingEnabled()
        tile.state = if (enabled) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
        tile.label = if (enabled) "Gỡ lỗi USB: Bật" else "Gỡ lỗi USB: Tắt"
        tile.updateTile()
    }

    override fun onStartListening() {
        super.onStartListening()
        updateTileState()
    }

    override fun onClick() {
        super.onClick()
        val newState = if (isUsbDebuggingEnabled()) 0 else 1
        try {
            Settings.Global.putInt(contentResolver, Settings.Global.ADB_ENABLED, newState)
            updateTileState()
        } catch (e: SecurityException) {
            Toast.makeText(
                this,
                "Chưa cấp quyền WRITE_SECURE_SETTINGS qua ADB!",
                Toast.LENGTH_LONG
            ).show()
        }
    }
}
