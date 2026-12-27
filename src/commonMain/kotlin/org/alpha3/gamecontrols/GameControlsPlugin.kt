package org.alpha3.gamecontrols

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.RowScope
import androidx.compose.runtime.Composable

/**
 * What one game (or the app) adds to the controls. The module itself knows no game: a game's own buttons, boxes and
 * panels come in this way. Register them in [GameControlsConfig.plugins], or hand ones that belong to a running game to
 * the screen that shows the controls. Everything is optional.
 */
open class GameControlsPlugin {
    /** Whether the plugin has a part now, e.g. whether its game is the chosen one. Read during composition. */
    open val active: Boolean get() = true

    /** What the game has a use for; null leaves it to the other plugins. The first active plugin with an answer decides. */
    open val features: GameControlsFeatures? get() = null

    /** Buttons in the overlay's bar, before and after its own. Use [org.alpha3.gamecontrols.overlay.OverlayMenuButton]. */
    @Composable open fun RowScope.MenuStart() {}
    @Composable open fun RowScope.MenuEnd() {}

    /** Boxes over the game (logs, statistics, ...). Use [org.alpha3.gamecontrols.overlay.DraggableBox]. */
    @Composable open fun ColumnScope.InfoBoxes() {}

    /** Under the controls, which keep their touches; the container's size is in pixels. */
    @Composable open fun UnderControls(containerWidth: Float, containerHeight: Float) {}

    /** Over everything. */
    @Composable open fun OverControls() {}

    /** The settings of the lens that follows the cursor ([GameControlsHost.showMagnifier] draws it); null: no lens. */
    open suspend fun magnifier(): MagnifierSettings? = null
}
