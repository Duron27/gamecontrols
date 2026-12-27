package org.alpha3.gamecontrols

import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import okio.Path.Companion.toPath
import org.alpha3.gamecontrols.engine.Engine
import org.alpha3.gamecontrols.engine.EngineBridge
import org.alpha3.gamecontrols.util.Uri

/**
 * Everything the controls need from the app that shows them. Nothing is assumed: every path comes from here.
 *
 * @param layoutDir the folder with the button layout ([layoutFileName]) and the buttons' icons. Asked for on every use,
 *   so an app with several games can answer with the current game's folder.
 * @param preferences where the controls keep their settings (see [ControlPreferences]). An app may pass its own store.
 *   There must be only one store per file.
 * @param engine where input goes. Null leaves [Engine.bridge] as it is, for an app that sets it later.
 * @param host the platform's services: vibration, the system keyboard, the icon picker, ...
 * @param cursorImage the image file drawn as the mouse cursor.
 * @param plugins what the app and its games add (see [GameControlsPlugin]).
 */
class GameControlsConfig(
    val layoutDir: () -> String,
    val preferences: DataStore<Preferences>,
    val engine: EngineBridge? = null,
    val host: GameControlsHost = GameControlsHost(),
    val layoutFileName: String = "button_configs.json",
    val cursorImage: () -> String = { "${layoutDir()}/pointer_arrow.png" },
    val plugins: List<GameControlsPlugin> = emptyList(),
) {
    /**
     * For fixed paths. [preferencesFile] must end in ".preferences_pb". Make one config and keep it: a second one
     * would open the same file twice, which DataStore refuses.
     */
    constructor(
        layoutDir: String,
        preferencesFile: String,
        engine: EngineBridge? = null,
        host: GameControlsHost = GameControlsHost(),
        layoutFileName: String = "button_configs.json",
        cursorImage: String = "$layoutDir/pointer_arrow.png",
        plugins: List<GameControlsPlugin> = emptyList(),
    ) : this(
        layoutDir = { layoutDir },
        preferences = PreferenceDataStoreFactory.createWithPath(produceFile = { preferencesFile.toPath() }),
        engine = engine,
        host = host,
        layoutFileName = layoutFileName,
        cursorImage = { cursorImage },
        plugins = plugins,
    )

    val layoutFile: String get() = "${layoutDir()}/$layoutFileName"
}

/** When a thumbstick is on screen. */
enum class StickVisibility {
    /** As the player set it up in the layout. */
    LAYOUT,
    ALWAYS,
    /** Only while the engine shows its mouse cursor. */
    WITH_CURSOR,
    NEVER,
}

/** What the game being played has a use for. */
data class GameControlsFeatures(
    /** Follow [EngineBridge.isMouseShown] and draw the cursor while it is shown. */
    val cursor: Boolean = true,
    val leftStick: StickVisibility = StickVisibility.LAYOUT,
    val rightStick: StickVisibility = StickVisibility.LAYOUT,
    /** The screen halves that stand in for a thumbstick that is off, for looking and walking. */
    val touchAreas: Boolean = true,
    /** Dragging a finger that holds a button turns the camera. */
    val buttonsMoveMouse: Boolean = true,
    /** Something of the app's own lies over the left thumbstick: it makes way, as for the built-in keyboard. */
    val leftStickCovered: Boolean = false,
    /** Keep touches that hit no control from reaching the view below. */
    val blockTouches: Boolean = false,
)

/** The lens' [zoom] and its width in dp. */
data class MagnifierSettings(val zoom: Float = 2f, val sizeDp: Float = 140f)

/** The cursor arrow drawn over the magnifier: its image file, the size it is shown at, and the arrow's display offset. */
data class MagnifierCursor(val imagePath: String, val sizePx: Int, val offsetXPx: Float, val offsetYPx: Float)

/** Services of the platform. The defaults do nothing, so an app overrides only what it has. */
open class GameControlsHost {
    /** [amplitude] is 1 to 255, or -1 for the device's default. */
    open fun vibrate(amplitude: Int, duration: Long) {}

    /** The display's size in pixels; 0 when unknown, the controls' own size is used then. */
    open fun displaySize(): Pair<Int, Int> = 0 to 0

    /** Whether [EngineBridge.nativeAddJoystick] works. Without it the thumbsticks send W A S D and mouse motion. */
    open val supportsVirtualGamepad: Boolean get() = false

    /** Opens the system's keyboard, for players who turned the built-in one off. */
    open fun showSoftKeyboard() {}

    /** Lets the player choose a picture for a button: copy it into the layout folder and store it in [buttonUri]. */
    @Composable
    open fun IconPicker(buttonId: Int, buttonUri: MutableState<Uri?>, containerWidth: Float, containerHeight: Float) {}

    /** Translates a label of the built-in keyboard; not calling [onResult] leaves it alone. */
    @Composable
    open fun TranslateLabel(text: String, onResult: (String) -> Unit) {}

    /**
     * Shows (or moves) a round lens [sizePx] across, centred on ([x], [y]) (fractions of the game surface), with the game
     * picture there [zoom] times larger. A [cursor] is drawn on top at its normal size, the tip on the centre.
     */
    open fun showMagnifier(x: Float, y: Float, sizePx: Int, zoom: Float, cursor: MagnifierCursor?) {}
    open fun hideMagnifier() {}

    /** The player finished (or closed) the tutorial of the layout editor. */
    open suspend fun onTutorialFinished() {}

    /** The window behind the overlay's gear; without [hasSettings] there is no gear. */
    open val hasSettings: Boolean get() = false
    @Composable
    open fun Settings() {}

    /** Behind the controls while they are laid out without a game running. */
    @Composable
    open fun LayoutBackground() {}

    /** The tutorial is over and its screen should close. */
    open fun closeScreen() {}

    /** What the controls did, for the player's eyes (an in-app log). */
    open fun log(message: String, color: Color) {}

    /** For the developer's eyes. */
    open fun debugLog(tag: String, message: String, error: Throwable?) {
        if (error != null) println("$tag: $message: $error")
    }
}

/**
 * The controls' connection to the app. There is one set of controls in a process, so there is one of these: call
 * [install] before showing any of them, or pass the config to [org.alpha3.gamecontrols.overlay.GameplayScreen].
 */
object GameControls {
    private var installed: GameControlsConfig? = null

    val config: GameControlsConfig
        get() = installed ?: error("GameControls.install(GameControlsConfig(...)) has to come first")

    val isInstalled: Boolean get() = installed != null

    val host: GameControlsHost get() = installed?.host ?: fallbackHost
    private val fallbackHost = GameControlsHost()

    /** Set by the screen that shows the controls: what the running game has a use for. */
    var features by mutableStateOf(GameControlsFeatures())
        internal set

    /** Set by the screen that shows the controls: the config's plugins and the screen's own. */
    internal var plugins by mutableStateOf(emptyList<GameControlsPlugin>())

    fun install(config: GameControlsConfig) {
        installed = config
        config.engine?.let { Engine.bridge = it }
    }
}
