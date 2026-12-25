package com.vknxworks.lumenctrl.data

import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.nio.file.Files

/** "Forgot PIN?": true only when nothing of the library is left. */
class EraseTest {
    private val root = Files.createTempDirectory("erase").toFile()
    private val files = File(root, "files")
    private val cache = File(root, "cache")

    @After fun close() {
        File(files, "library").setWritable(true)
        root.deleteRecursively()
    }

    private fun put(f: File) { f.parentFile!!.mkdirs(); f.writeText("x") }

    private fun fill() {
        for (n in listOf("library/a.img", "library/a.json", "library/a.json.unreadable-1", "library/albums.json", "luts/luts.json", "luts/b.lut", "presets.json", "presets.json.unreadable-2", "presets.json.tmp", "import-staging/library/c.img")) put(File(files, n))
        put(File(cache, "thumbs/a_1.jpg")); put(File(cache, "share/a.jpg"))
        put(File(files, "other"))
    }

    @Test fun everythingGoesAndTheRestStays() {
        fill()
        assertTrue(eraseFiles(files, cache))
        assertEquals(listOf("other"), files.walkTopDown().filter { it.isFile }.map { it.name }.toList())
        assertTrue(cache.walkTopDown().none { it.isFile })
        assertTrue("nothing there is fine too", eraseFiles(files, cache))
    }

    @Test fun whatCantBeDeletedIsNotGone() {
        fill()
        File(files, "library").setWritable(false)
        assertFalse(eraseFiles(files, cache))
        assertFalse("the rest goes", File(files, "presets.json").exists())
        File(files, "library").setWritable(true)
        assertTrue(eraseFiles(files, cache))
    }
}
