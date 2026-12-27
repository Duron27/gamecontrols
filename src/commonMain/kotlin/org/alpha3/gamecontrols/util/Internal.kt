package org.alpha3.gamecontrols.util

import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.ui.graphics.Color
import okio.FileSystem
import okio.Path.Companion.toPath
import org.alpha3.gamecontrols.GameControls
import kotlin.math.abs
import kotlin.math.pow
import kotlin.math.roundToLong
import kotlin.time.Clock

internal expect val systemFileSystem: FileSystem

/** The few file operations the controls need. */
internal class File(val absolutePath: String) {
    constructor(parent: String, child: String) : this("$parent/$child")

    private val path get() = absolutePath.toPath()

    fun exists(): Boolean = systemFileSystem.exists(path)
    fun readText(): String = systemFileSystem.read(path) { readUtf8() }
    fun writeText(text: String) {
        path.parent?.let { systemFileSystem.createDirectories(it) }
        systemFileSystem.write(path) { writeUtf8(text) }
    }
    fun delete(): Boolean = runCatching { systemFileSystem.delete(path, mustExist = true) }.isSuccess
}

internal object Log {
    fun d(tag: String, msg: String) = GameControls.host.debugLog(tag, msg, null)
    fun e(tag: String, msg: String, tr: Throwable? = null) = GameControls.host.debugLog(tag, msg, tr)
}

@Suppress("UNUSED_PARAMETER")
internal fun addCustomLog(message: String, textSize: Int = 12, textColor: Color = Color.White) =
    GameControls.host.log(message, textColor)

internal fun vibrate(amplitude: Int = -1, duration: Long = 100L) = GameControls.host.vibrate(amplitude, duration)

internal fun currentTimeMillis(): Long = Clock.System.now().toEpochMilliseconds()

/** Fixed number of decimals, like String.format("%.Nf", value) (which is not available in common code). */
internal fun formatDecimals(value: Float, digits: Int): String {
    if (value.isNaN() || value.isInfinite()) return value.toString()
    val factor = 10.0.pow(digits)
    val scaled = (abs(value.toDouble()) * factor).roundToLong()
    val integer = scaled / factor.toLong()
    val fraction = (scaled % factor.toLong()).toString().padStart(digits, '0')
    val sign = if (value < 0 && scaled != 0L) "-" else ""
    return if (digits == 0) "$sign$integer" else "$sign$integer.$fraction"
}

@Composable
internal fun CustomIconPickerButton(
    buttonId: Int, buttonUri: MutableState<Uri?>, containerWidth: Float, containerHeight: Float
) = GameControls.host.IconPicker(buttonId, buttonUri, containerWidth, containerHeight)

@Composable
internal fun TranslateText(inputText: String, onTranslationResult: (String) -> Unit) =
    GameControls.host.TranslateLabel(inputText, onTranslationResult)
