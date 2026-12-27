package org.alpha3.gamecontrols.util

/**
 * How a button's icon is written in the layout file: by its name alone when it is in the layout's folder, so a layout
 * works wherever that folder is (another device, another app, iOS moving the app's container).
 */
internal object IconPaths {
    fun toStored(uri: Uri, layoutDir: String): Uri {
        val name = uri.path.removePrefix("${layoutDir.trimEnd('/')}/")
        return if (name.isNotEmpty() && '/' !in name) Uri(name) else uri
    }

    /** Full paths from older layouts are kept while the file is there; otherwise the icon is looked for by its name. */
    fun fromStored(uri: Uri, layoutDir: String, exists: (String) -> Boolean = { File(it).exists() }): Uri {
        val local = "${layoutDir.trimEnd('/')}/${uri.path.substringAfterLast('/')}"
        if ('/' !in uri.toString()) return Uri("file://$local")
        return if (!exists(uri.path) && exists(local)) Uri("file://$local") else uri
    }
}
