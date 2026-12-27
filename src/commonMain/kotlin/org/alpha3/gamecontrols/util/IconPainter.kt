package org.alpha3.gamecontrols.util

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.painter.Painter
import org.alpha3.gamecontrols.util.Uri

/** Painter for a user supplied button icon; animated formats (gif/apng) animate where the platform can. */
@Composable
expect fun rememberIconPainter(uri: Uri): Painter
