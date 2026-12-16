package ro.dragossusi.ktcnc.server.service

import kotlinx.coroutines.test.runTest
import okio.FileSystem
import okio.Path.Companion.toOkioPath
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class FileSystemServiceImplTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    @Test
    fun `lists ngc files writes conversational programs reads lines and blocks path traversal`() = runTest {
        val root = tempFolder.root.toOkioPath()
        val fs = FileSystem.SYSTEM
        fs.write(root.div("part1.ngc")) { writeUtf8("G0 X0\nG1 Z-10 F0.2\n") }
        fs.write(root.div("notes.txt")) { writeUtf8("ignored") }
        fs.write(root.div(".hidden.ngc")) { writeUtf8("hidden") }

        val service = FileSystemServiceImpl(root, fs)

        val rootResp = service.getRoot()
        assertTrue(rootResp.isDirectory)

        val files = service.getFilesInPath(root.toString())
        assertEquals(listOf("part1.ngc"), files.map { it.name })

        val lines = service.readFileLines(root.div("part1.ngc").toString())
        assertEquals(listOf("G0 X0", "G1 Z-10 F0.2", ""), lines)

        service.writeProgramLines(listOf("G90\n", "M2\n"), "facing.ngc")
        val saved = service.readFileLines(root.div("conversational").div("facing.ngc").toString())
        assertEquals(listOf("G90", "M2", ""), saved)

        val failed = runCatching {
            service.readFileLines(root.div("..").div("etc").div("passwd").toString())
        }
        assertTrue(failed.isFailure)
    }
}
