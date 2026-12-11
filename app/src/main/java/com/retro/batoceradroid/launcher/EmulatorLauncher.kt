package com.retro.batoceradroid.launcher

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.core.content.FileProvider
import com.retro.batoceradroid.data.CoreManager
import com.retro.batoceradroid.model.ConsoleSystem
import com.retro.batoceradroid.model.GameItem
import com.retro.batoceradroid.model.LaunchType
import com.retro.batoceradroid.player.PlayerActivity
import java.io.File

object EmulatorLauncher {

    fun isReady(ctx: Context, system: ConsoleSystem): Boolean {
        return when (system.launchType) {
            LaunchType.INTERNAL_CORE -> CoreManager.isCoreReady(ctx, system.coreFileName)
            else -> true
        }
    }

    fun launch(context: Context, system: ConsoleSystem, game: GameItem?) {
        try {
            when (system.launchType) {
                LaunchType.INTERNAL_CORE -> {
                    val path = game?.localPath
                    if (path.isNullOrEmpty()) {
                        Toast.makeText(context, "Sin ROM", Toast.LENGTH_SHORT).show()
                        return
                    }
                    val coreName = system.coreFileName ?: return
                    if (!CoreManager.isCoreReady(context, coreName)) {
                        Toast.makeText(
                            context,
                            "Descarga primero el nucleo interno de " + system.name + " (boton NUCLEO)",
                            Toast.LENGTH_LONG
                        ).show()
                        return
                    }
                    val core = CoreManager.coreFile(context, coreName)
                    val intent = Intent(context, PlayerActivity::class.java).apply {
                        putExtra("systemId", system.id)
                        putExtra("systemName", system.name)
                        putExtra("romPath", path)
                        putExtra("coreFile", core.absolutePath)
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    context.startActivity(intent)
                }
                LaunchType.STANDALONE_INTENT -> {
                    val path = game?.localPath ?: return
                    val uri: Uri = FileProvider.getUriForFile(
                        context, context.packageName + ".provider", File(path)
                    )
                    val intent = Intent(Intent.ACTION_VIEW).apply {
                        setPackage(system.packageName)
                        setDataAndType(uri, "*/*")
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    }
                    context.startActivity(intent)
                }
                LaunchType.APP_ONLY -> {
                    val intent = context.packageManager.getLaunchIntentForPackage(system.packageName)
                    if (intent != null) context.startActivity(intent)
                    else Toast.makeText(context, "Instala " + system.packageName, Toast.LENGTH_LONG).show()
                }
            }
        } catch (e: Exception) {
            Toast.makeText(context, "No se pudo lanzar: " + e.message, Toast.LENGTH_LONG).show()
        }
    }
}
