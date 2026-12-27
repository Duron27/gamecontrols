package org.alpha3.gamecontrols.overlay

import org.alpha3.gamecontrols.GameControls
import org.alpha3.gamecontrols.GameControlsConfig
import org.alpha3.gamecontrols.GameControlsFeatures
import org.alpha3.gamecontrols.GameControlsPlugin
import org.alpha3.gamecontrols.StickVisibility
import org.alpha3.gamecontrols.controls.CursorMagnifier
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandIn
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.isPrimaryPressed
import androidx.compose.ui.input.pointer.isSecondaryPressed
import androidx.compose.ui.input.pointer.isTertiaryPressed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntSize
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.map
import org.alpha3.gamecontrols.engine.Engine
import org.alpha3.gamecontrols.engine.MouseActions
import org.alpha3.gamecontrols.controls.MouseIcon
import org.alpha3.gamecontrols.controls.ResizableDraggableButton
import org.alpha3.gamecontrols.controls.ResizableDraggableRightThumbstick
import org.alpha3.gamecontrols.controls.TouchLookArea
import org.alpha3.gamecontrols.controls.TouchMoveArea
import org.alpha3.gamecontrols.controls.rememberLeftThumbEnabled
import org.alpha3.gamecontrols.controls.touchAreaActive
import org.alpha3.gamecontrols.controls.ResizableDraggableThumbstick
import org.alpha3.gamecontrols.controls.ScrollWheelIndicator
import org.alpha3.gamecontrols.controls.UIKeyboard
import org.alpha3.gamecontrols.controls.UIStateManager
import org.alpha3.gamecontrols.controls.VirtualKeyboard
import org.alpha3.gamecontrols.ControlPreferences
import kotlin.math.roundToInt

/** Button ids that are drawn by dedicated composables (thumbsticks, scroll wheel, ...) rather than as plain buttons. */
private val SpecialButtonIds = listOf(99, 98, 101, 201)

/**
 * The in-game controls, for a host that shows them above the game's view: measures itself, loads the saved layout and
 * shows [GameControlsOverlay]. The root is transparent.
 *
 * @param config installed first (see [GameControls.install]); leave it out where that has been done.
 * @param features where no plugin has its own.
 * @param plugins next to those of the config, for ones that belong to this screen.
 * @param forwardTouches sends touches that no control took to the engine as mouse input, for hosts where this view
 *   sits above the game's surface instead of next to it.
 * @param landscapeOnly shows nothing until the screen is wider than high.
 * @param pointCoordinates the engine counts in points, not pixels (SDL on iOS).
 * @param prepare runs before the saved layout is loaded (e.g. to install a default layout on first run).
 */
@Composable
fun GameplayScreen(
    config: GameControlsConfig? = null,
    features: GameControlsFeatures = GameControlsFeatures(),
    plugins: List<GameControlsPlugin> = emptyList(),
    forwardTouches: Boolean = false,
    landscapeOnly: Boolean = false,
    pointCoordinates: Boolean = false,
    prepare: suspend () -> Unit = {},
    onKeyEvent: (Int) -> Unit = { keyCode ->
        Engine.onNativeKeyDown(keyCode)
        Engine.onNativeKeyUp(keyCode)
    },
) {
    remember(config) { config?.let { GameControls.install(it) } }
    val scale = if (pointCoordinates) LocalDensity.current.density else 1f
    var size by remember { mutableStateOf(IntSize.Zero) }
    val containerWidth = size.width.toFloat()
    val containerHeight = size.height.toFloat()
    val ready = containerWidth > 1f && (!landscapeOnly || size.width > size.height)

    Box(Modifier.fillMaxSize().onSizeChanged { size = it }) {
        if (!ready) return@Box

        LaunchedEffect(size) {
            // A host that rotates into landscape (iOS) reports several sizes while the rotation animates, and each
            // control remembers the position of its first load: wait until the size settles (a newer size cancels this).
            if (landscapeOnly) delay(300)
            UIStateManager.containerGlobalWidth.floatValue = containerWidth
            UIStateManager.containerGlobalHeight.floatValue = containerHeight
            Engine.resolutionX = (containerWidth / scale).roundToInt()
            Engine.resolutionY = (containerHeight / scale).roundToInt()
            UIStateManager.launchedActivity = true
            prepare()
            UIStateManager.loadButtonState(containerWidth, containerHeight)
        }

        if (forwardTouches) TouchToMouse(scale)
        GameControlsOverlay(containerWidth, containerHeight, onKeyEvent, features, plugins)
    }
}

/**
 * The controls themselves (buttons, thumbsticks, overlay bar, keyboard, ...) in a container of the given size in pixels,
 * for a host that has loaded the layout ([UIStateManager.loadButtonState]) and set [Engine.resolutionX] and
 * [Engine.resolutionY] itself. Others use [GameplayScreen].
 */
@Composable
fun GameControlsOverlay(
    containerWidth: Float,
    containerHeight: Float,
    onKeyEvent: (Int) -> Unit,
    features: GameControlsFeatures = GameControlsFeatures(),
    plugins: List<GameControlsPlugin> = emptyList(),
) {
    @Suppress("NAME_SHADOWING")
    val plugins = (plugins + GameControls.config.plugins).filter { it.active }
    @Suppress("NAME_SHADOWING")
    val features = plugins.firstNotNullOfOrNull { it.features } ?: features
    remember(features) { GameControls.features = features }
    remember(plugins) { GameControls.plugins = plugins }

    val isUIHidden by remember {
        ControlPreferences.getPreference(ControlPreferences.UI_HIDDEN_STATE_KEY, "false").map { it.toBoolean() }
    }.collectAsState(initial = false)
    val autoMouseMode by ControlPreferences.getPreference(ControlPreferences.AUTO_MOUSE_MODE_KEY, "Hybrid")
        .collectAsState(initial = "Hybrid")
    val virtualKeyboard by ControlPreferences.getPreference(ControlPreferences.USE_VIRTUAL_KB, true)
        .collectAsState(initial = true)
    val cursorShown = UIStateManager.isCursorVisible == 1

    // follow the engine's cursor state every frame
    if (features.cursor) LaunchedEffect(Unit) {
        while (true) {
            withFrameNanos { }
            val shown = if (Engine.isMouseShown()) 1 else 0
            if (UIStateManager.isCursorVisible != shown) UIStateManager.isCursorVisible = shown
        }
    }

    Box(Modifier.fillMaxSize()) {
        if (features.blockTouches) {
            Box(
                Modifier.fillMaxSize().pointerInput(Unit) {
                    awaitPointerEventScope {
                        while (true) awaitPointerEvent().changes.forEach { it.consume() }
                    }
                }
            )
        }

        Reveal(UIStateManager.configureControls) { GameControls.host.LayoutBackground() }

        Reveal(UIStateManager.editMode && UIStateManager.gridVisible.value) {
            GridOverlay(
                gridSize = UIStateManager.gridSize.intValue,
                snapX = null,
                snapY = null,
                alpha = UIStateManager.gridAlpha.floatValue
            )
        }

        plugins.forEach { it.UnderControls(containerWidth, containerHeight) }

        Reveal(features.cursor && cursorShown && !isUIHidden) {
            if (autoMouseMode != "None" || Engine.isControllerConnected()) {
                MouseIcon(containerWidth = containerWidth, containerHeight = containerHeight)
            }
        }

        CursorMagnifier(containerWidth, containerHeight)

        // under the menus and buttons, which keep their touches
        val leftThumbEnabled = rememberLeftThumbEnabled()
        if (touchAreaActive()) {
            if (!UIStateManager.enableRightThumb) TouchLookArea(containerWidth)
            if (!leftThumbEnabled) TouchMoveArea()
        }

        if (!isUIHidden) OverlayUI(virtualKeyboard = virtualKeyboard, onKeyEvent = onKeyEvent, plugins = plugins)

        GameplayButtons(containerWidth, containerHeight)

        fun shown(stick: StickVisibility, inLayout: Boolean) = when (stick) {
            StickVisibility.LAYOUT -> inLayout
            StickVisibility.ALWAYS -> true
            StickVisibility.WITH_CURSOR -> cursorShown && !isUIHidden
            StickVisibility.NEVER -> false
        }
        Reveal(shown(features.rightStick, UIStateManager.enableRightThumb)) {
            ResizableDraggableRightThumbstick(containerWidth, containerHeight)
        }
        if (shown(features.leftStick, leftThumbEnabled)) ResizableDraggableThumbstick(containerWidth, containerHeight)

        Reveal(UIKeyboard.showVKB) {
            Box(Modifier.wrapContentSize()) { VirtualKeyboard() }
        }

        Reveal(UIStateManager.isCursorVisible == 0 && UIStateManager.enableQuickSlot) {
            HiddenMenu(containerWidth = containerWidth, containerHeight = containerHeight)
        }

        Reveal(UIStateManager.isRadialMenuExpanded) {
            Box(Modifier.wrapContentSize()) { ExpandableCircleButton() }
        }

        ScrollWheelIndicator(containerWidth = containerWidth, containerHeight = containerHeight)

        plugins.forEach { it.OverControls() }
    }
}

@Composable
private fun Reveal(visible: Boolean, content: @Composable () -> Unit) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn() + expandIn(),
        exit = fadeOut() + shrinkOut()
    ) { content() }
}

@Composable
private fun GameplayButtons(containerWidth: Float, containerHeight: Float) {
    val buttonStates by UIStateManager.buttonStates.collectAsState()
    buttonStates.values
        .filter { it.id !in SpecialButtonIds }
        .forEach { button ->
            ResizableDraggableButton(
                id = button.id,
                keyCode = button.keyCode,
                containerWidth = containerWidth,
                containerHeight = containerHeight,
                onDelete = { UIStateManager.removeButtonState(button.id, containerWidth, containerHeight) }
            )
        }
}

/**
 * Bottom layer: pointer input nothing above consumed becomes mouse input for the engine (touch to cursor,
 * mouse hover, the mouse buttons) while the engine shows its cursor, plus the scroll wheel. SDL does this itself
 * for input that reaches its own view, which this layer sits on top of.
 */
@Composable
private fun TouchToMouse(density: Float) {
    Box(
        Modifier.fillMaxSize().pointerInput(density) {
            awaitPointerEventScope {
                // Mask of the mouse buttons sent as pressed so far: 1 primary, 2 secondary, 4 tertiary.
                var sent = 0
                while (true) {
                    val event = awaitPointerEvent()
                    val change = event.changes.firstOrNull() ?: continue
                    val x = change.position.x / density
                    val y = change.position.y / density

                    if (event.type == PointerEventType.Scroll) {
                        // Compose: positive = scrolled down; SDL wheel: positive = up.
                        Engine.onNativeMouse(0, MouseActions.ACTION_SCROLL, 0f, -change.scrollDelta.y, false)
                        continue
                    }

                    // Only a shown engine cursor (menus) takes pointer input. In gameplay touches on empty screen
                    // do nothing, as on Android. A press already sent is still released if the cursor goes away.
                    val cursorShown = UIStateManager.isCursorVisible == 1
                    if (!cursorShown && sent == 0) continue

                    // A finger or pen has no button state; treat it as the primary button.
                    val wanted = if (!change.pressed || !cursorShown) 0 else {
                        val b = event.buttons
                        val mask = (if (b.isPrimaryPressed) 1 else 0) or
                            (if (b.isSecondaryPressed) 2 else 0) or
                            (if (b.isTertiaryPressed) 4 else 0)
                        if (mask == 0) 1 else mask
                    }

                    if (cursorShown) Engine.onNativeMouse(0, MOVE, x, y, false)
                    if (wanted != sent) {
                        for (bit in intArrayOf(1, 2, 4)) {
                            val isDown = wanted and bit != 0
                            val wasDown = sent and bit != 0
                            if (isDown != wasDown) {
                                Engine.onNativeMouse(
                                    bit,
                                    if (isDown) MouseActions.ACTION_DOWN else MouseActions.ACTION_UP,
                                    x, y, false
                                )
                            }
                        }
                        sent = wanted
                    }
                }
            }
        }
    )
}

private const val MOVE = 2
