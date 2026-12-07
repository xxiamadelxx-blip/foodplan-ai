package com.foodplan.ai

import android.graphics.Bitmap
import androidx.test.platform.app.InstrumentationRegistry
import java.io.File
import java.io.FileOutputStream

/** Saves an actual emulator display capture from an instrumented app screen. */
internal object ScreenshotEvidence {
    fun capture(fileName: String) {
        require(fileName.matches(Regex("foodplan-[a-z-]+\\.png")))
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val image = instrumentation.uiAutomation.takeScreenshot()
        val folder = requireNotNull(instrumentation.targetContext.getExternalFilesDir(null))
        val output = File(folder, fileName)
        FileOutputStream(output).use { stream ->
            check(image.compress(Bitmap.CompressFormat.PNG, 100, stream)) {
                "Could not encode Android UI screenshot"
            }
        }
        check(output.length() > 0L) { "Android UI screenshot is empty" }
    }
}
