package com.shizenworks.zapflow.data.platform

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.media.AudioManager
import android.net.Uri
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.shizenworks.zapflow.domain.model.RunInteractionHandler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt

class AndroidRunInteractionHandler(
    private val context: Context,
    private val onAskForInput: suspend (prompt: String, defaultValue: String) -> String?,
    private val onShowAlert: suspend (title: String, message: String) -> Unit,
) : RunInteractionHandler {

    override suspend fun askForInput(prompt: String, defaultValue: String): String? =
        onAskForInput(prompt, defaultValue)

    override suspend fun showAlert(title: String, message: String) =
        onShowAlert(title, message)

    override suspend fun showNotification(title: String, body: String): Boolean = withContext(Dispatchers.Main) {
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS,
        ) == PackageManager.PERMISSION_GRANTED
        if (!granted) return@withContext false

        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channelId = "zapflow_shortcuts"
        val channel = NotificationChannel(
            channelId,
            "Shortcut Notifications",
            NotificationManager.IMPORTANCE_DEFAULT,
        )
        nm.createNotificationChannel(channel)

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(body)
            .setAutoCancel(true)
            .build()
        nm.notify(System.currentTimeMillis().toInt(), notification)
        true
    }

    override suspend fun openUrl(url: String): Boolean = withContext(Dispatchers.Main) {
        runCatching {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    override suspend fun openApp(packageName: String): Boolean = withContext(Dispatchers.Main) {
        runCatching {
            val launchIntent = context.packageManager.getLaunchIntentForPackage(packageName)
                ?: return@withContext false
            launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(launchIntent)
            true
        }.getOrDefault(false)
    }

    override suspend fun copyToClipboard(text: String) = withContext(Dispatchers.Main) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("ZapFlow", text))
    }

    override suspend fun setVolume(normalizedLevel: Float): Boolean = withContext(Dispatchers.Main) {
        runCatching {
            val audio = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
            val max = audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
            val target = (max * normalizedLevel.coerceIn(0f, 1f)).roundToInt()
            audio.setStreamVolume(AudioManager.STREAM_MUSIC, target, 0)
            true
        }.getOrDefault(false)
    }

    override suspend fun toggleFlashlight(enabled: Boolean): Boolean = withContext(Dispatchers.Main) {
        runCatching {
            val cameraManager = context.getSystemService(Context.CAMERA_SERVICE) as CameraManager
            val cameraId = cameraManager.cameraIdList.firstOrNull { id ->
                cameraManager.getCameraCharacteristics(id)
                    .get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
            } ?: return@withContext false
            cameraManager.setTorchMode(cameraId, enabled)
            true
        }.getOrDefault(false)
    }

    override suspend fun shareText(text: String): Boolean = withContext(Dispatchers.Main) {
        runCatching {
            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, text)
            }
            val chooser = Intent.createChooser(sendIntent, "Share via").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
            true
        }.getOrDefault(false)
    }
}
