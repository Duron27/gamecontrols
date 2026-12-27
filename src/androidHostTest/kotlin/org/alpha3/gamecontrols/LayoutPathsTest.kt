package org.alpha3.gamecontrols

import org.alpha3.gamecontrols.controls.ButtonConfig
import org.alpha3.gamecontrols.controls.ButtonConfigManager
import org.alpha3.gamecontrols.controls.UIConfig
import org.alpha3.gamecontrols.util.Uri
import java.io.File
import java.nio.file.Files
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** Every path comes from the config, and a layout works in whatever folder it is in. */
class LayoutPathsTest {
    private val root = Files.createTempDirectory("gamecontrols").toFile().apply { deleteOnExit() }

    private fun install(dir: File, name: String = "button_configs.json") = GameControls.install(
        GameControlsConfig(dir.path, File(root, "${dir.name}.preferences_pb").path, layoutFileName = name)
    )

    private fun button(uri: String?) =
        ButtonConfig(type = "dynamic", keyCode = 62, id = 1, color = "#FFFFFFFF", alpha = 1f, uri = uri?.let { Uri(it) })

    private fun loadedIcon() = ButtonConfigManager.loadConfig().buttons.single().uri?.toString()

    @Test
    fun writesWhereTheConfigSays() {
        val dir = File(root, "a/b")
        install(dir, "mine.json")
        ButtonConfigManager.saveConfig(UIConfig(listOf(button(null))))
        assertTrue(File(dir, "mine.json").exists())
        assertEquals(null, loadedIcon())
    }

    @Test
    fun iconsAreStoredByNameAndFollowTheFolder() {
        val dir = File(root, "first").apply { mkdirs() }
        install(dir)
        ButtonConfigManager.saveConfig(UIConfig(listOf(button("file://${dir.path}/1.png"))))
        val json = File(dir, "button_configs.json").readText()
        assertFalse(dir.path in json, json)
        assertEquals("file://${dir.path}/1.png", loadedIcon())

        val moved = File(root, "second")
        assertTrue(dir.renameTo(moved))
        install(moved)
        assertEquals("file://${moved.path}/1.png", loadedIcon())
    }

    @Test
    fun fullPathsOfOlderLayoutsStillWork() {
        val dir = File(root, "old").apply { mkdirs() }
        install(dir)
        fun layout(uri: String) = File(dir, "button_configs.json").writeText(
            """[{"type":"dynamic","keyCode":62,"id":1,"color":"#FFFFFFFF","alpha":1.0,"uri":"$uri"}]"""
        )
        // elsewhere and there: left alone
        val elsewhere = File(root, "elsewhere.png").apply { writeText("x") }
        layout(elsewhere.path)
        assertEquals(elsewhere.path, loadedIcon())
        // another device's folder: found by name in this one
        File(dir, "3.png").writeText("x")
        layout("file:///storage/emulated/0/Some/ui/3.png")
        assertEquals("file://${dir.path}/3.png", loadedIcon())
    }
}
