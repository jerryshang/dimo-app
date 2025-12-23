package com.wanontech.dimo.update

import android.app.Application
import android.content.Intent
import android.net.Uri
import android.os.Environment
import androidx.core.content.FileProvider
import com.wanontech.dimo.AppViewModel
import com.wanontech.dimo.Event.Level
import com.wanontech.dimo.EventManager
import com.wanontech.dimo.update.ReleaseProgress.Done
import com.wanontech.dimo.update.ReleaseProgress.Downloaded
import com.wanontech.dimo.update.ReleaseProgress.Downloading
import com.wanontech.dimo.update.ReleaseProgress.Failed
import com.wanontech.dimo.update.ReleaseProgress.Ready
import io.github.aakira.napier.Napier
import io.ktor.client.call.body
import io.ktor.http.contentLength
import io.ktor.utils.io.ByteReadChannel
import io.ktor.utils.io.readRemaining
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.io.readByteArray
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import java.io.File

class UpdateCoordinator(
  private val application: Application,
  private val viewModel: AppViewModel,
) : KoinComponent {
  private val eventManager: EventManager by inject()
  private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

  fun start() {
    scope.launch {
      viewModel.releaseStateStream.collect { release ->
        if (release.progress == Ready && release.selected != null) {
          downloadAndInstall(
            release.selected.fileName,
            release.selected.versionName,
            release.selected.sizeBytes,
          )
        }
      }
    }
  }

  fun stop() {
    scope.cancel()
  }

  private suspend fun downloadAndInstall(
    fileName: String,
    versionName: String,
    expectedSize: Long?,
  ) {
    withContext(Dispatchers.IO) {
      val downloadsDir = application.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)
      val apkFile = File(downloadsDir, fileName)
      if (apkFile.exists()) {
        apkFile.delete()
      }
      apkFile.parentFile?.mkdirs()

      viewModel.updateReleaseState(Downloading(0f))

      val downloadedApk =
        runCatching {
          var downloaded = 0L
          UpdaterService.downloadRelease(versionName) { response ->
            val channel: ByteReadChannel = response.body()
            val totalBytes =
              expectedSize?.takeIf { it > 0 } ?: response.contentLength()?.takeIf { it > 0 }
            while (!channel.isClosedForRead) {
              val packet = channel.readRemaining(DEFAULT_BUFFER_SIZE.toLong())
              while (!packet.exhausted()) {
                val bytes = packet.readByteArray()
                apkFile.appendBytes(bytes)
                downloaded += bytes.size
                totalBytes?.let { total ->
                  val fraction =
                    (downloaded.toDouble() / total.toDouble()).toFloat().coerceIn(0f, 1f)
                  viewModel.updateReleaseState(Downloading(fraction))
                }
              }
            }
          }
          Napier.v("apk downloaded to ${apkFile.absolutePath}")
          apkFile
        }.onFailure {
          eventManager.post(
            level = Level.Error,
            message = "Update download failed: ${it.message}",
          )
          Napier.e("updater download error", it)
          viewModel.updateReleaseState(Failed(it.message))
        }.getOrNull()

      downloadedApk?.let { file ->
        viewModel.updateReleaseState(Downloaded)
        installApk(file)
        viewModel.updateReleaseState(Done)
        viewModel.updateReleaseState(ReleaseState.Dummy)
      }
    }
  }

  private fun installApk(apk: File) {
    val apkUri: Uri =
      FileProvider.getUriForFile(
        application,
        application.packageName + ".provider",
        apk,
      )

    val intent =
      Intent(Intent.ACTION_VIEW).apply {
        setDataAndType(apkUri, "application/vnd.android.package-archive")
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION
        // Make the intent explicit by targeting the system package installer
        // This is required for Android 12+ (API 31+) implicit intent restrictions
        val resolveInfo = application.packageManager.resolveActivity(this, 0)
        resolveInfo?.activityInfo?.packageName?.let { setPackage(it) }
      }

    application.startActivity(intent)
  }

  companion object {
    private const val DEFAULT_BUFFER_SIZE = 8192
  }
}
