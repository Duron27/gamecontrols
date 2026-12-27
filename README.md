# gamecontrols

On-screen game controls and an in-game overlay for Compose Multiplatform (Android and iOS): movable buttons, two
thumbsticks, touch areas, a scroll wheel, a quick-slot and radial menu, a keyboard, a mouse cursor and a layout editor.
It knows no game and no paths; the app gives it both.

## Use

```kotlin
// settings.gradle.kts
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        maven("https://jitpack.io")
    }
}

// build.gradle.kts, in commonMain's dependencies or an Android app's
implementation("com.github.Duron27.gamecontrols:gamecontrols:0.1.0")
```

Versions are this repository's tags. Android needs minSdk 26 and compileSdk 37. Then:

```kotlin
// once, e.g. in Application.onCreate
GameControls.install(
    GameControlsConfig(
        layoutDir = "$filesDir/controls",                          // the layout file and the buttons' icons
        preferencesFile = "$filesDir/controls.preferences_pb",     // the controls' settings
        engine = MyEngineBridge(),                                 // where input goes
        host = MyHost(),                                           // vibration, icon picker, settings window, ...
        plugins = listOf(MyGamePlugin),                            // what your game adds
    )
)

// above the game's view
GameplayScreen()
```

`GameplayScreen(config = ...)` installs a config too. Keep one config per process: there is one set of controls, and
DataStore allows a file to be opened once.

| Setting | What it is | Default |
|---|---|---|
| `layoutDir` | Folder of the layout and icons. Pass a lambda to change it at run time (the other constructor) | required |
| `preferencesFile` / `preferences` | A file of the controls' own, or your app's `DataStore` | required |
| `layoutFileName` | The layout's file in `layoutDir` | `button_configs.json` |
| `cursorImage` | The picture of the mouse cursor | `pointer_arrow.png` in `layoutDir` |

The module ships no layout and no pictures. Without a layout file there are no
buttons until the player adds them in edit mode; ship a default one (Alpha3's is in its `composeApp/UI`). Icons in `layoutDir` are stored by name, so a layout can be copied anywhere.

## The engine

Implement `EngineBridge`. It uses SDL's terms (key down/up, relative and absolute mouse, joystick axes) and Android's key
codes. For SDL 2 on Android each call is one line to `SDLActivity` or `SDLControllerManager`; see Alpha3's
[`SdlEngineBridge`](https://github.com/Duron27/Alpha3/blob/gamecontrols-module/androidApp/src/main/java/org/openmw/SdlEngineBridge.kt). Set `GameControlsHost.supportsVirtualGamepad` when `nativeAddJoystick` works.

## Plugins

A game's own parts go in a `GameControlsPlugin`: buttons in the bar, boxes, layers under and over the controls, the cursor
magnifier's settings, and `features` (which sticks, whether there is a cursor). `active` says when it takes part.

```kotlin
object MyGamePlugin : GameControlsPlugin() {
    override val features get() = GameControlsFeatures(rightStick = StickVisibility.NEVER)

    @Composable
    override fun RowScope.MenuEnd() =
        OverlayMenuButton(rememberVectorPainter(Icons.Default.Map), "Map") { openMap() }
}
```

Plugins are part of the app that registers them; nothing is loaded from storage. For
real ones, see Alpha3's [`ui/overlay`](https://github.com/Duron27/Alpha3/tree/gamecontrols-module/composeApp/src/commonMain/kotlin/org/alpha3/launcher/ui/overlay).

## License

GPLv3 (see `LICENSE`). An app that ships with this library has to be under a compatible license.

The code comes from [Alpha3](https://github.com/Duron27/Alpha3), where its earlier history is.
