package vn.duykhai.coverlauncher

import android.view.Display
import android.view.Surface

object DisplayDiagnostics {
    fun describe(display: Display): String {
        val size = android.graphics.Point()
        display.getRealSize(size)
        val mode = display.mode
        val modes = display.supportedModes
            .map { "${it.physicalWidth}×${it.physicalHeight} @ ${it.refreshRate.toInt()}Hz" }
            .distinct()
            .sorted()
            .joinToString(", ")
        val rotation = when (display.rotation) {
            Surface.ROTATION_0 -> "0°"
            Surface.ROTATION_90 -> "90°"
            Surface.ROTATION_180 -> "180°"
            Surface.ROTATION_270 -> "270°"
            else -> "không rõ"
        }
        return buildString {
            append("Kích thước: ${size.x}×${size.y}\n")
            append("Mode hiện tại: ${mode.physicalWidth}×${mode.physicalHeight} @ ${mode.refreshRate}Hz\n")
            append("Rotation: $rotation\n")
            append("Các mode Android báo cáo: $modes")
        }
    }
}
