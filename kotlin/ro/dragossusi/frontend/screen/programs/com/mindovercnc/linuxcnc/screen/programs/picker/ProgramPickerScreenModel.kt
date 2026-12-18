package com.mindovercnc.linuxcnc.screen.programs.picker

import com.arkivanov.decompose.ComponentContext
import ro.dragossusi.data.linuxcnc.api.FileSystemRepository
import com.mindovercnc.linuxcnc.domain.BreadCrumbDataUseCase
import com.mindovercnc.linuxcnc.domain.FileSystemDataUseCase
import com.mindovercnc.linuxcnc.screen.BaseScreenModel
import com.mindovercnc.linuxcnc.screen.programs.preview.ProgramPreviewComponent
import com.mindovercnc.linuxcnc.screen.programs.preview.ProgramPreviewScreenModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import mu.KotlinLogging
import kotlinx.io.files.Path
import org.kodein.di.DI
import org.kodein.di.instance
import ro.dragossusi.dispatcher.IoDispatcher
import ro.dragossusi.ktcnc.rpc.FileResponse
import java.nio.file.Paths

class ProgramPickerScreenModel(private val di: DI, componentContext: ComponentContext) :
    BaseScreenModel<ProgramPickerState>(ProgramPickerState(), componentContext),
    ProgramPickerComponent {

    private val fileSystemRepository: FileSystemRepository by di.instance()
    private val fileSystemDataUseCase: FileSystemDataUseCase by di.instance()
    private val breadCrumbDataUseCase: BreadCrumbDataUseCase by di.instance()
    private val ioDispatcher: IoDispatcher by di.instance()

    private val logger = KotlinLogging.logger("ProgramsRootScreenModel")
    private var folderLoadJob: Job? = null
    private var rootPath: Path? = null

    init {
        coroutineScope.launch {
            try {
                val file = withContext(ioDispatcher.dispatcher) {
                    fileSystemRepository.getNcRootAppFile()
                }
                rootPath = Path(Paths.get(file.path).normalize().toString())
                logger.info { "NC Root App File path ${file.path}" }
                setCurrentFolder(file)
            } catch (e: Exception) {
                logger.error(e) { "Failed to load NC root folder" }
                showError(e.message ?: "Failed to load programs folder")
            }
        }
    }

    override fun showError(error: String) {
        mutableState.update { it.copy(error = error) }
    }

    override fun clearError() {
        mutableState.update { it.copy(error = null) }
    }

    override fun selectItem(file: FileResponse) {
        if (file.isDirectory) {
            println("---Folder clicked: ${file.path}")
            loadFolderContents(file)
        } else {
            setCurrentFile(Path(file.path))
        }
    }

    override fun loadFolderContents(file: FileResponse) {
        setCurrentFolder(file)
        setCurrentFile(null)
    }

    override fun setCurrentFile(file: Path?) {
        logger.info { "Setting current file to $file" }
        mutableState.update {
            it.copy(preview = file?.let(::createPreviewComponent))
        }
    }

    private fun loadFolder(path: Path) {
        folderLoadJob?.cancel()
        folderLoadJob = coroutineScope.launch {
            try {
                val file = withContext(ioDispatcher.dispatcher) {
                    fileSystemRepository.getFile(path.toString())
                }
                loadFolderContentsInternal(file)
            } catch (e: Exception) {
                logger.error(e) { "Failed to open folder: $path" }
                showError(e.message ?: "Failed to open folder")
            }
        }
    }

    private fun setCurrentFolder(file: FileResponse) {
        folderLoadJob?.cancel()
        folderLoadJob = coroutineScope.launch {
            try {
                loadFolderContentsInternal(file)
            } catch (e: Exception) {
                logger.error(e) { "Failed to load folder contents: ${file.path}" }
                showError(e.message ?: "Failed to load folder contents")
            }
        }
    }

    private suspend fun loadFolderContentsInternal(file: FileResponse) {
        logger.info { "Setting current folder to $file" }
        val (fileSystemData, breadCrumbData) = withContext(ioDispatcher.dispatcher) {
            val fsData =
                with(fileSystemDataUseCase) { file.toFileSystemData(onItemClick = ::selectItem) }
            val bcData =
                with(breadCrumbDataUseCase) {
                    file.toBreadCrumbData(rootPath = rootPath, onItemClick = ::loadFolder)
                }
            fsData to bcData
        }
        mutableState.update {
            it.copy(breadCrumbData = breadCrumbData, fileSystemData = fileSystemData)
        }
    }

    private fun createPreviewComponent(path: Path): ProgramPreviewComponent {
        return ProgramPreviewScreenModel(path, di)
    }
}
