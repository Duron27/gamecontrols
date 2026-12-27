@file:Suppress("DEPRECATION")

package org.alpha3.gamecontrols.overlay

import org.alpha3.gamecontrols.GameControlsPlugin
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import org.alpha3.gamecontrols.GameControls
import org.jetbrains.compose.resources.painterResource
import org.alpha3.gamecontrols.resources.add_delete_and_modify_all_buttons_tip
import org.alpha3.gamecontrols.resources.click_the_spinning_yellow_dots_tip
import org.alpha3.gamecontrols.resources.click_this_icon_to_enter_and_exit_editmode
import org.alpha3.gamecontrols.resources.editmode_tip
import org.alpha3.gamecontrols.resources.editmode_tip_drag_tip
import org.alpha3.gamecontrols.resources.grid_3x3_24dp_e8eaed_fill0_wght400_grad0_opsz24
import org.alpha3.gamecontrols.resources.grid_4x4_24dp_e8eaed_fill0_wght400_grad0_opsz24
import org.alpha3.gamecontrols.resources.keyboard_24dp_e8eaed_fill0_wght400_grad0_opsz24
import org.alpha3.gamecontrols.resources.light_mode_24dp_e8eaed_fill0_wght400_grad0_opsz24
import org.alpha3.gamecontrols.resources.mouse_24dp_e8eaed_fill0_wght400_grad0_opsz24
import org.alpha3.gamecontrols.resources.now_you_try
import org.alpha3.gamecontrols.resources.set_offset_x
import org.alpha3.gamecontrols.resources.set_offset_y
import org.alpha3.gamecontrols.resources.size_transform
import org.alpha3.gamecontrols.resources.ui_toturial_finish_tip
import org.alpha3.gamecontrols.resources.Res
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.ArrowDropUp
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.OpenInFull
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.foundation.clickable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import org.jetbrains.compose.resources.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.alpha3.gamecontrols.controls.DynamicButtonManager
import org.alpha3.gamecontrols.controls.UIKeyboard
import org.alpha3.gamecontrols.controls.UIStateManager
import org.alpha3.gamecontrols.controls.UIStateManager.configureControls
import org.alpha3.gamecontrols.controls.UIStateManager.customColor
import org.alpha3.gamecontrols.controls.UIStateManager.editMode
import org.alpha3.gamecontrols.controls.UIStateManager.gridAlpha
import org.alpha3.gamecontrols.controls.UIStateManager.gridSize
import org.alpha3.gamecontrols.controls.UIStateManager.gridVisible
import org.alpha3.gamecontrols.controls.UIStateManager.highlightStep
import org.alpha3.gamecontrols.controls.UIStateManager.isCursorVisible
import org.alpha3.gamecontrols.controls.UIStateManager.launchedActivity
import org.alpha3.gamecontrols.controls.UIStateManager.menuAlpha
import org.alpha3.gamecontrols.controls.UIStateManager.menuColor
import org.alpha3.gamecontrols.ControlPreferences
import kotlinx.coroutines.flow.map
import org.alpha3.gamecontrols.engine.Engine.sendKeyEvent
import kotlin.math.roundToInt
import kotlin.time.Duration.Companion.milliseconds

/** The bar of buttons in a corner of the screen, the tutorial, and the app's boxes. */
@Composable
fun OverlayUI(
    virtualKeyboard: Boolean,
    onKeyEvent: (Int) -> Unit,
    plugins: List<GameControlsPlugin> = emptyList(),
    blurRadius: Dp = 6.dp,
    shadowColor: Color = Color.White.copy(alpha = 0.6f),
    scaleFactor:Float = 1.2f,
) {
    var expanded by remember { mutableStateOf(false) }
    var expanded2 by remember { mutableStateOf(false) }
    val iconGlowChecked by ControlPreferences.getPreference(ControlPreferences.ICON_GLOW_KEY, true).collectAsState(initial = true)
    val matchIconColorCheckedFlow = remember { ControlPreferences.getPreference(ControlPreferences.MATCH_ICON_COLOR_KEY, "false").map { it.toBoolean() } }
    val matchIconColorChecked by matchIconColorCheckedFlow.collectAsState(initial = false)
    var showMouseMenu by remember { mutableStateOf(false) }
    val sensitivityMouseFlow = ControlPreferences.getNullablePreference(ControlPreferences.SENSITIVITY_MOUSE).collectAsState(initial = 900f)
    var sensitivityMouse by remember { mutableFloatStateOf(sensitivityMouseFlow.value ?: 900f) }
    val tutorial by ControlPreferences.getPreference(ControlPreferences.TUTORIAL_KEY, true).collectAsState(initial = false)
    val offsetXMouseFlow = ControlPreferences.getNullablePreference(ControlPreferences.OFFSET_X_MOUSE).collectAsState(initial = 0f)
    var offsetXMouse by remember { mutableFloatStateOf(offsetXMouseFlow.value ?: 0f) }
    val offsetYMouseFlow = ControlPreferences.getNullablePreference(ControlPreferences.OFFSET_Y_MOUSE).collectAsState(initial = 0f)
    var offsetYMouse by remember { mutableFloatStateOf(offsetYMouseFlow.value ?: 0f) }
    val menuCorner by ControlPreferences.getPreference(ControlPreferences.MENU_CORNER_KEY, 1).collectAsState(initial = 1)

    val rotationAngle by animateFloatAsState(
        targetValue = if (expanded2) 360f else -360f, animationSpec = tween(1000),
        label = ""
    )

    val infiniteTransition = rememberInfiniteTransition()

    // Animate alpha for flashing effect
    val alpha = infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        )
    )

    sendKeyEvent = onKeyEvent

    LaunchedEffect(offsetYMouseFlow.value) {
        offsetYMouse = offsetYMouseFlow.value ?: 0f
    }
    LaunchedEffect(offsetXMouseFlow.value) {
        offsetXMouse = offsetXMouseFlow.value ?: 0f
    }
    LaunchedEffect(sensitivityMouseFlow.value) {
        sensitivityMouse = sensitivityMouseFlow.value ?: 900f
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
    ) {
        if (configureControls && tutorial) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0f, 0f, 0f, 0.6f)),
                contentAlignment = Alignment.Center
            ) {
                if (highlightStep == 1) {
                    Text(
                        text = stringResource(Res.string.add_delete_and_modify_all_buttons_tip),
                        style = TextStyle(
                            color = Color.White,
                            fontSize = 20.sp
                        )
                    )
                }
                if (highlightStep == 2) {
                    Text(
                        text = stringResource(Res.string.click_this_icon_to_enter_and_exit_editmode),
                        style = TextStyle(
                            color = Color.White,
                            fontSize = 20.sp
                        )
                    )
                }
                if (highlightStep == 3) {
                    Text(
                        text = stringResource(Res.string.editmode_tip),
                        style = TextStyle(
                            color = Color.White,
                            fontSize = 20.sp
                        )
                    )
                }
                if (highlightStep == 4) {
                    Text(
                        text = stringResource(Res.string.editmode_tip_drag_tip),
                        style = TextStyle(
                            color = Color.White,
                            fontSize = 20.sp
                        )
                    )
                }
                if (highlightStep == 5) {
                    Text(
                        text = stringResource(Res.string.now_you_try),
                        style = TextStyle(
                            color = Color.White,
                            fontSize = 20.sp
                        )
                    )
                }
                if (highlightStep == 6) {
                    Text(
                        text = stringResource(Res.string.click_the_spinning_yellow_dots_tip),
                        style = TextStyle(
                            color = Color.White,
                            fontSize = 20.sp
                        )
                    )
                }
                if (highlightStep == 7) {
                    var countdown by remember { mutableIntStateOf(5) }
                    editMode = false

                    LaunchedEffect(Unit) {
                        while (countdown > 0) {
                            delay(1000L.milliseconds)
                            countdown -= 1
                        }
                        GameControls.host.onTutorialFinished()
                        ControlPreferences.setPreference(ControlPreferences.TUTORIAL_KEY, false)
                        // After countdown reaches 0, execute these actions
                        highlightStep = 0
                        launchedActivity = false
                        GameControls.host.closeScreen()
                    }

                    if (countdown > 0) {
                        Text(
                            text = stringResource(Res.string.ui_toturial_finish_tip, countdown),
                            style = TextStyle(
                                color = Color.White,
                                fontSize = 20.sp
                            ),
                        )
                    }
                }
            }
        }

        val menuAlignment = when (menuCorner) {
            0 -> Alignment.TopEnd
            1 -> Alignment.TopStart
            2 -> Alignment.BottomEnd
            3 -> Alignment.BottomStart
            else -> Alignment.TopEnd
        }

        Surface(
            color = Color.Transparent,
            modifier = Modifier.align(menuAlignment)
        ) {
            AnimatedContent(
                targetState = expanded,
                transitionSpec = {
                    fadeIn(animationSpec = tween(150, 150)) togetherWith
                            fadeOut(animationSpec = tween(150)) using
                            SizeTransform { initialSize, targetSize ->
                                if (targetState) {
                                    keyframes {
                                        // Expand horizontally first.
                                        IntSize(targetSize.width, initialSize.height) at 150
                                        durationMillis = 600
                                    }
                                } else {
                                    keyframes {
                                        // Shrink vertically first.
                                        IntSize(initialSize.width, targetSize.height) at 150
                                        durationMillis = 600
                                    }
                                }
                            }
                },
                label = stringResource(Res.string.size_transform)
            ) { targetExpanded ->
                if (targetExpanded) {
                    Column(
                        modifier = Modifier
                            .align(menuAlignment)
                            .background(Color(alpha = 0.6f, red = 0f, green = 0f, blue = 0f))
                            .padding(5.dp)
                    ) {
                        PopUpWindow(
                            onClose = { expanded = false }
                        ) { GameControls.host.Settings() }
                    }
                }
                Row(
                    modifier = Modifier
                        .align(menuAlignment)
                        .padding(
                            top = if (menuCorner < 2) 15.dp else 0.dp,
                            bottom = if (menuCorner >= 2) 15.dp else 0.dp,
                            start = if (menuCorner % 2 == 1) 15.dp else 0.dp,
                            end = if (menuCorner % 2 == 0) 15.dp else 0.dp
                        )
                ) {
                    val isRightSide = menuCorner % 2 == 0

                    val settingsIcon = @Composable {
                        if (GameControls.host.hasSettings) Box(
                            modifier = Modifier
                                .padding(top = 10.dp, start = 10.dp)
                        ) {
                            if (iconGlowChecked) {
                                Icon(
                                    imageVector = Icons.Rounded.Settings,
                                    contentDescription = null,
                                    modifier = Modifier
                                        .size(30.dp)
                                        .scale(scaleFactor)
                                        .blur(blurRadius),
                                    tint = shadowColor,
                                )
                            }
                            Icon(
                                imageVector = Icons.Rounded.Settings,
                                contentDescription = "Settings",
                                modifier = Modifier
                                    .size(30.dp)
                                    .rotate(rotationAngle)
                                    .pointerInput(Unit) {
                                        detectTapGestures(
                                            onTap = { expanded = !expanded }
                                        )
                                    },
                                tint = if (matchIconColorChecked) {
                                    menuColor.copy(alpha = menuAlpha)
                                } else {
                                    Color.Black
                                }
                            )
                        }
                    }

                    val expansionButton = @Composable {
                        IconButton(
                            onClick = {
                                expanded2 = !expanded2
                                showMouseMenu = false
                                if (configureControls && tutorial && highlightStep == 1) {
                                    highlightStep++
                                }
                                if (!expanded2) {
                                    editMode = false
                                }
                            }
                        ) {
                            val isLeftEdge = menuCorner % 2 == 1
                            val iconTint = if (configureControls && tutorial && highlightStep == 1) {
                                Color.Yellow
                            } else if (matchIconColorChecked) {
                                menuColor.copy(alpha = menuAlpha)
                            } else {
                                Color.Black
                            }

                            val expandedIcon = if (isLeftEdge) Icons.AutoMirrored.Filled.KeyboardArrowLeft else Icons.AutoMirrored.Filled.KeyboardArrowRight
                            val collapsedIcon = if (isLeftEdge) Icons.AutoMirrored.Filled.KeyboardArrowRight else Icons.AutoMirrored.Filled.KeyboardArrowLeft

                            if (iconGlowChecked) {
                                @Suppress("DEPRECATION")
                                Icon(
                                    imageVector = if (expanded2) expandedIcon else collapsedIcon,
                                    contentDescription = null,
                                    modifier = Modifier
                                        .size(30.dp)
                                        .scale(scaleFactor)
                                        .blur(blurRadius)
                                        .alpha(if (configureControls && tutorial && highlightStep == 1) alpha.value else 1f),
                                    tint = shadowColor,
                                )
                            }

                            @Suppress("DEPRECATION")
                            Icon(
                                imageVector = if (expanded2) expandedIcon else collapsedIcon,
                                contentDescription = if (expanded2) "Collapse" else "Expand",
                                modifier = Modifier
                                    .size(30.dp)
                                    .alpha(if (configureControls && tutorial && highlightStep == 1) alpha.value else 1f),
                                tint = iconTint
                            )
                        }
                    }

                    if (isRightSide) {
                        expansionButton()
                    } else {
                        settingsIcon()
                    }

                    AnimatedVisibility(
                        visible = expanded2,
                        enter = expandHorizontally(
                            animationSpec = tween(300),
                            expandFrom = if (menuCorner % 2 == 1) Alignment.Start else Alignment.End
                        ),
                        exit = shrinkHorizontally(
                            animationSpec = tween(300),
                            shrinkTowards = if (menuCorner % 2 == 1) Alignment.Start else Alignment.End
                        )
                    ) {
                        Row(
                            verticalAlignment = Alignment.Top
                        ) {
                            DynamicButtonManager(
                                onNewButtonAdded = { newButtonState ->
                                    UIStateManager.addButtonState(newButtonState)
                                }
                            )
                            if (!editMode && !configureControls) {
                                plugins.forEach { with(it) { MenuStart() } }
                                if (isCursorVisible == 1) {
                                    OverlayMenuButton(
                                        painterResource(Res.drawable.mouse_24dp_e8eaed_fill0_wght400_grad0_opsz24), "Enable Cursor"
                                    ) { showMouseMenu = !showMouseMenu }
                                    if (showMouseMenu) {
                                        val isBottom = menuCorner >= 2
                                        Column(
                                            verticalArrangement = Arrangement.Top,
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            modifier = Modifier
                                                .padding(
                                                    top = if (!isBottom) 32.dp else 0.dp,
                                                    bottom = if (isBottom) 32.dp else 0.dp
                                                )
                                                .then(
                                                    if (isBottom) Modifier.offset(y = (-300).dp) else Modifier
                                                )
                                                .background(
                                                    color = Color.White,
                                                    shape = RoundedCornerShape(8.dp)
                                                )
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(color = customColor)
                                        ) {
                                            Text(
                                                text = "${sensitivityMouse.roundToInt()}",
                                                fontSize = 24.sp,
                                                color = Color.White
                                            )
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Slider(
                                                    value = sensitivityMouse,
                                                    onValueChange = { newValue ->
                                                        sensitivityMouse = newValue
                                                        CoroutineScope(Dispatchers.Main).launch {
                                                            ControlPreferences.setNullablePreference(ControlPreferences.SENSITIVITY_MOUSE, newValue)
                                                        }
                                                    },
                                                    valueRange = 400f..9000f,
                                                    steps = 49,
                                                    modifier = Modifier.width(150.dp),
                                                    colors = SliderDefaults.colors(
                                                        thumbColor = Color.Black, // Color of the thumb
                                                        activeTrackColor = Color.Black, // Color of the active track
                                                        inactiveTrackColor = Color.Black, // Color of the inactive track
                                                        activeTickColor = Color.Red, // Color of the active ticks
                                                        inactiveTickColor = Color.Red // Color of the inactive ticks
                                                    )
                                                )
                                            }
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = stringResource(Res.string.set_offset_x),
                                                fontSize = 24.sp,
                                                color = Color.White
                                            )

                                            Row(
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                IconButton(
                                                    onClick = {
                                                        offsetXMouse = (offsetXMouse - 1f).coerceIn(-100f..100f)
                                                        CoroutineScope(Dispatchers.Main).launch {
                                                            ControlPreferences.setNullablePreference(ControlPreferences.OFFSET_X_MOUSE, offsetXMouse)
                                                        }
                                                    }
                                                ) {
                                                    Icon(
                                                        Icons.Default.ChevronLeft,
                                                        contentDescription = "Decrease Offset X",
                                                        modifier = Modifier.size(24.dp),
                                                        tint = Color.White
                                                    )
                                                }
                                                Text(
                                                    text = "${offsetXMouse.roundToInt()}",
                                                    fontSize = 24.sp,
                                                    color = Color.White
                                                )
                                                IconButton(
                                                    onClick = {
                                                        offsetXMouse = (offsetXMouse + 1f).coerceIn(-100f..100f)
                                                        CoroutineScope(Dispatchers.Main).launch {
                                                            ControlPreferences.setNullablePreference(ControlPreferences.OFFSET_X_MOUSE, offsetXMouse)
                                                        }
                                                    }
                                                ) {
                                                    Icon(
                                                        Icons.Default.ChevronRight,
                                                        contentDescription = "Increase Offset X",
                                                        modifier = Modifier.size(24.dp),
                                                        tint = Color.White
                                                    )
                                                }
                                            }

                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = stringResource(Res.string.set_offset_y),
                                                fontSize = 24.sp,
                                                color = Color.White
                                            )

                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier.padding(top = 16.dp)
                                            ) {
                                                IconButton(
                                                    onClick = {
                                                        offsetYMouse = (offsetYMouse - 1f).coerceIn(-100f..100f)
                                                        CoroutineScope(Dispatchers.Main).launch {
                                                            ControlPreferences.setNullablePreference(ControlPreferences.OFFSET_Y_MOUSE, offsetYMouse)
                                                        }
                                                    }
                                                ) {
                                                    Icon(
                                                        Icons.Default.ArrowDropDown,
                                                        contentDescription = "Decrease Offset Y",
                                                        modifier = Modifier.size(24.dp),
                                                        tint = Color.White
                                                    )
                                                }
                                                Text(
                                                    text = "${offsetYMouse.roundToInt()}",
                                                    fontSize = 24.sp,
                                                    color = Color.White
                                                )
                                                IconButton(
                                                    onClick = {
                                                        offsetYMouse = (offsetYMouse + 1f).coerceIn(-100f..100f)
                                                        CoroutineScope(Dispatchers.Main).launch {
                                                            ControlPreferences.setNullablePreference(ControlPreferences.OFFSET_Y_MOUSE, offsetYMouse)
                                                        }
                                                    }
                                                ) {
                                                    Icon(
                                                        Icons.Default.ArrowDropUp,
                                                        contentDescription = "Increase Offset Y",
                                                        modifier = Modifier.size(24.dp),
                                                        tint = Color.White
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                OverlayMenuButton(
                                    painterResource(Res.drawable.keyboard_24dp_e8eaed_fill0_wght400_grad0_opsz24), "Show Keyboard"
                                ) {
                                    if (virtualKeyboard) UIKeyboard.showVKB = !UIKeyboard.showVKB
                                    else GameControls.host.showSoftKeyboard()
                                }
                                plugins.forEach { with(it) { MenuEnd() } }
                            }

                            if (editMode) {
                                OverlayMenuButton(
                                    painterResource(Res.drawable.grid_3x3_24dp_e8eaed_fill0_wght400_grad0_opsz24), "Toggle Grid Visibility"
                                ) { gridVisible.value = !gridVisible.value }
                                OverlayMenuButton(
                                    painterResource(Res.drawable.grid_4x4_24dp_e8eaed_fill0_wght400_grad0_opsz24), "Change Grid Size"
                                ) { gridSize.intValue = (gridSize.intValue % 100) + 10 }
                                OverlayMenuButton(
                                    painterResource(Res.drawable.light_mode_24dp_e8eaed_fill0_wght400_grad0_opsz24), "Change Grid Alpha"
                                ) { gridAlpha.floatValue = if (gridAlpha.floatValue == 0.25f) 0.5f else 0.25f }
                                OverlayMenuButton(rememberVectorPainter(Icons.Default.OpenInFull), "Change Menu Corner") {
                                    CoroutineScope(Dispatchers.Main).launch {
                                        ControlPreferences.setPreference(ControlPreferences.MENU_CORNER_KEY, (menuCorner + 1) % 4)
                                    }
                                }
                            }
                        }
                    }

                    if (isRightSide) {
                        settingsIcon()
                    } else {
                        expansionButton()
                    }
                }
            }
        }
        // Information display
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            plugins.forEach { with(it) { InfoBoxes() } }
        }
    }
}

/** A button of the overlay's bar, in the look the player chose (its colour, the glow behind it). */
@Composable
fun OverlayMenuButton(icon: Painter, description: String, onClick: () -> Unit) {
    val glow by ControlPreferences.getPreference(ControlPreferences.ICON_GLOW_KEY, true).collectAsState(initial = true)
    val matchColor by remember {
        ControlPreferences.getPreference(ControlPreferences.MATCH_ICON_COLOR_KEY, "false").map { it.toBoolean() }
    }.collectAsState(initial = false)
    IconButton(onClick = onClick) {
        if (glow) {
            Icon(
                painter = icon,
                contentDescription = null,
                modifier = Modifier.size(30.dp).scale(1.2f).blur(6.dp),
                tint = Color.White.copy(alpha = 0.6f)
            )
        }
        Icon(
            painter = icon,
            contentDescription = description,
            modifier = Modifier.size(24.dp),
            tint = if (matchColor) menuColor.copy(alpha = menuAlpha) else Color.Black
        )
    }
}

/** How an info box is drawn: text alone with a soft shadow over the game, or on a dark or light glass panel. */
private enum class BoxStyle(val text: Color, val panel: Color?) {
    CLEAR(Color.White, null),
    DARK(Color.White, Color(0xFF0B0F14).copy(alpha = 0.62f)),
    LIGHT(Color(0xFF15181C), Color(0xFFF2F0EA).copy(alpha = 0.78f)),
}

@Composable
fun DraggableBox(
    initialWidth: Float = 200f,
    initialHeight: Float = 100f,
    /** Logs follow their newest line; a box that reads from the top turns this off. */
    followBottom: Boolean = true,
    content: @Composable (Float, Color, Float, Float) -> Unit
) {
    val density = androidx.compose.ui.platform.LocalDensity.current.density
    var offsetX by remember { mutableFloatStateOf(0f) }
    var offsetY by remember { mutableFloatStateOf(0f) }
    var boxWidth by remember { mutableFloatStateOf(initialWidth) }
    var boxHeight by remember { mutableFloatStateOf(initialHeight) }
    var isDragging by remember { mutableStateOf(false) }
    var isResizing by remember { mutableStateOf(false) }
    var fontSize by remember { mutableFloatStateOf(10f) }
    var style by remember { mutableStateOf(BoxStyle.CLEAR) }
    val scrollState = rememberScrollState()
    val coroutineScope = rememberCoroutineScope()
    val gold = UIStateManager.gold
    val shape = RoundedCornerShape(10.dp)
    val active = isDragging || isResizing

    // Auto scroll to bottom when content changes
    LaunchedEffect(scrollState.maxValue) {
        if (followBottom) {
            coroutineScope.launch {
                scrollState.animateScrollTo(scrollState.maxValue)
            }
        }
    }

    Box(
        modifier = Modifier
            .offset { IntOffset(offsetX.roundToInt(), offsetY.roundToInt()) }
            .size(width = boxWidth.dp, height = boxHeight.dp)
            .then(
                if (editMode) {
                    Modifier.pointerInput(Unit) {
                        detectDragGestures(
                            onDragStart = { isDragging = true },
                            onDrag = { change, dragAmount ->
                                change.consume()
                                offsetX += dragAmount.x
                                offsetY += dragAmount.y
                            },
                            onDragEnd = { isDragging = false },
                            onDragCancel = { isDragging = false }
                        )
                    }
                } else Modifier
            )
            .clip(shape)
            .then(style.panel?.let { Modifier.background(it, shape) } ?: Modifier)
            .then(
                when {
                    active -> Modifier.border(1.5.dp, gold, shape)
                    editMode -> Modifier.border(1.dp, gold.copy(alpha = 0.55f), shape)
                    style.panel != null -> Modifier.border(0.5.dp, Color.White.copy(alpha = 0.12f), shape)
                    else -> Modifier
                }
            )
            .padding(horizontal = 10.dp, vertical = 8.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(scrollState),
                contentAlignment = Alignment.Center
            ) {
                // over the bare game a soft shadow keeps the text readable on bright and dark scenes alike
                val shadow = if (style == BoxStyle.CLEAR)
                    androidx.compose.ui.graphics.Shadow(Color.Black.copy(alpha = 0.85f), Offset(0f, 1.5f), 4f) else null
                androidx.compose.runtime.CompositionLocalProvider(
                    androidx.compose.material3.LocalTextStyle provides androidx.compose.material3.LocalTextStyle.current.copy(shadow = shadow)
                ) {
                    content(fontSize, style.text, boxWidth, boxHeight)
                }
            }
            if (editMode) Spacer(Modifier.height(30.dp))  // room for the controls
        }

        if (editMode) {
            // the controls: one compact pill, the corner grip beside it
            Row(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .height(26.dp)
                    .background(Color.Black.copy(alpha = 0.55f), RoundedCornerShape(13.dp))
                    .border(0.5.dp, gold.copy(alpha = 0.4f), RoundedCornerShape(13.dp))
                    .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                @Composable
                fun pill(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, onClick: () -> Unit) {
                    Box(
                        Modifier
                            .size(24.dp)
                            .clip(androidx.compose.foundation.shape.CircleShape)
                            .then(Modifier.clickable(onClick = onClick)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(icon, contentDescription = label, tint = gold, modifier = Modifier.size(15.dp))
                    }
                }
                pill(Icons.Default.Remove, "Smaller text") { fontSize = (fontSize - 1f).coerceAtLeast(5f) }
                Text(
                    fontSize.roundToInt().toString(),
                    color = Color.White.copy(alpha = 0.85f),
                    fontSize = 11.sp,
                    modifier = Modifier.padding(horizontal = 2.dp)
                )
                pill(Icons.Default.Add, "Larger text") { fontSize = (fontSize + 1f).coerceAtMost(30f) }
                Box(Modifier.padding(horizontal = 3.dp).size(1.dp, 14.dp).background(gold.copy(alpha = 0.35f)))
                pill(Icons.Default.Palette, "Box style") { style = BoxStyle.entries[(style.ordinal + 1) % BoxStyle.entries.size] }
            }
            // corner grip: drag to resize
            Canvas(
                Modifier
                    .align(Alignment.BottomEnd)
                    .size(26.dp)
                    .pointerInput(Unit) {
                        detectDragGestures(
                            onDragStart = { isResizing = true },
                            onDrag = { change, dragAmount ->
                                change.consume()
                                boxWidth = (boxWidth + dragAmount.x / density).coerceIn(120f, 2000f)
                                boxHeight = (boxHeight + dragAmount.y / density).coerceIn(60f, 2000f)
                            },
                            onDragEnd = { isResizing = false },
                            onDragCancel = { isResizing = false }
                        )
                    }
            ) {
                val c = if (isResizing) gold else gold.copy(alpha = 0.75f)
                val w = size.width; val h = size.height
                for (i in 1..3) {
                    val d = i * w / 4.2f
                    drawLine(c, Offset(w - d, h - 2f), Offset(w - 2f, h - d), strokeWidth = 1.6.dp.toPx(), cap = androidx.compose.ui.graphics.StrokeCap.Round)
                }
            }
        }
    }
}

// This is the settings window while in-game when you hit the gear icon. (top left)
@Composable
internal fun PopUpWindow(
    onClose: () -> Unit,
    content: @Composable () -> Unit
) {
   Dialog(onDismissRequest = onClose) {
    Column(
        modifier = Modifier
            .fillMaxHeight(0.85f)
            .fillMaxWidth(0.95f)
            .background(
                Color(alpha = 0.8f, red = 0f, green = 0f, blue = 0f),
                shape = RoundedCornerShape(12.dp)
            )
            .padding(8.dp)
    ) {
        content()
        }
    }
}

// This is the snap to grid for the UI buttons.
@Composable
fun GridOverlay(gridSize: Int, snapX: Float?, snapY: Float?, alpha: Float) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val width = size.width
        val height = size.height
        val lineColor = Color.LightGray.copy(alpha = alpha)
        val dotColor = Color.Red.copy(alpha = alpha)
        val highlightColor = Color.Red.copy(alpha = 1.0f)

        // Draw vertical lines
        for (x in 0 until width.toInt() step gridSize) {
            drawLine(
                color = lineColor,
                start = Offset(x.toFloat(), 0f),
                end = Offset(x.toFloat(), height),
                strokeWidth = 1.dp.toPx()
            )
        }

        // Draw horizontal lines
        for (y in 0 until height.toInt() step gridSize) {
            drawLine(
                color = lineColor,
                start = Offset(0f, y.toFloat()),
                end = Offset(width, y.toFloat()),
                strokeWidth = 1.dp.toPx()
            )
        }

        // Draw dots at intersections
        for (x in 0 until width.toInt() step gridSize) {
            for (y in 0 until height.toInt() step gridSize) {
                val color = if (snapX == x.toFloat() && snapY == y.toFloat()) highlightColor else dotColor
                drawCircle(
                    color = color,
                    radius = 2.dp.toPx(),
                    center = Offset(x.toFloat(), y.toFloat())
                )
            }
        }
    }
}
