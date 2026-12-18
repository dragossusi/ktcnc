package ro.dragossusi.ktcnc.server.service

import kotlinx.coroutines.test.runTest
import kotlinx.io.buffered
import kotlinx.io.files.Path
import kotlinx.io.files.SystemFileSystem
import kotlinx.io.writeString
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
        val root = Path(tempFolder.root.path)
        val fs = SystemFileSystem
        fs.sink(Path(root, "part1.ngc")).buffered().use { it.writeString("G0 X0\nG1 Z-10 F0.2\n") }
        fs.sink(Path(root, "notes.txt")).buffered().use { it.writeString("ignored") }
        fs.sink(Path(root, ".hidden.ngc")).buffered().use { it.writeString("hidden") }

        val service = FileSystemServiceImpl(root, fs)

        val rootResp = service.getRoot()
        assertTrue(rootResp.isDirectory)

        val files = service.getFilesInPath(root.toString())
        assertEquals(listOf("part1.ngc"), files.map { it.name })

        val lines = service.readFileLines(Path(root, "part1.ngc").toString())
        assertEquals(listOf("G0 X0", "G1 Z-10 F0.2", ""), lines)

        service.writeProgramLines(listOf("G90\n", "M2\n"), "facing.ngc")
        val saved = service.readFileLines(Path(Path(root, "conversational"), "facing.ngc").toString())
        assertEquals(listOf("G90", "M2", ""), saved)

        val failed = runCatching {
            service.readFileLines(Path(root, "..", "etc", "passwd").toString())
        }
        assertTrue(failed.isFailure)
    }
}
