package com.vknxworks.lumenctrl.data

import java.io.File

/** "Forgot PIN?": the library, presets, LUTs, a half-read import and the cache. True only when nothing of it is left on the disk. */
internal fun eraseFiles(files: File, cache: File): Boolean {
    fun inside(dir: File): List<File> = if (dir.exists()) dir.listFiles()?.toList() ?: listOf(dir) else emptyList()
    fun left() = inside(File(files, "library")) + inside(File(files, "luts")) + inside(cache) +
        inside(files).filter { it.name == "import-staging" || it.name.startsWith("presets.json") }
    // Twice: Android itself may put something in the cache in between.
    repeat(2) { left().forEach { it.deleteRecursively() } }
    return left().isEmpty()
}
