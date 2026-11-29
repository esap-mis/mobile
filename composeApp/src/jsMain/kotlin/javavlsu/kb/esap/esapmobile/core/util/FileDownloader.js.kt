package javavlsu.kb.esap.esapmobile.core.util

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import org.koin.core.module.Module
import org.koin.dsl.module

class WebFileDownloader : FileDownloader {

    override fun downloadFile(
        url: String,
        fileName: String,
        fileExtension: String
    ): Flow<DownloadResult> = flow {
        emit(DownloadResult.Starting)
        try {
            // Browser download: open URL in new window
            kotlinx.browser.window.open(url, "_blank")
            emit(DownloadResult.Success(url))
        } catch (e: Exception) {
            emit(DownloadResult.Error(e.message ?: "Download error"))
        }
    }

    override fun getDownloadedFilePath(fileName: String, fileExtension: String): String? {
        return null
    }

    override suspend fun isFileDownloaded(fileName: String, fileExtension: String): Boolean {
        return false
    }

    override suspend fun deleteDownloadedFile(fileName: String, fileExtension: String): Boolean {
        return false
    }
}

actual val fileDownloaderModule: Module = module {
    single<FileDownloader> { WebFileDownloader() }
}
