package com.retro.batoceradroid.data

import android.content.Context
import android.os.Environment
import com.retro.batoceradroid.model.ConsoleSystem
import com.retro.batoceradroid.model.GameItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL

class LibraryRepository(private val context: Context) {

    private fun getRomsRoot(): File {
        val base = Environment.getExternalStorageDirectory()
        val root = File(base, "BatoceraDroid/roms")
        if (!root.exists()) root.mkdirs()
        return root
    }

    fun getLocalGames(system: ConsoleSystem): List<GameItem> {
        val sysDir = File(getRomsRoot(), system.id)
        if (!sysDir.exists()) sysDir.mkdirs()
        return sysDir.listFiles()
            ?.filter { file ->
                file.isFile && system.extensions.contains(file.extension.lowercase())
            }
            ?.map { file ->
                GameItem(
                    id = system.id + "_" + file.name,
                    title = file.nameWithoutExtension.replace("_", " "),
                    systemId = system.id,
                    localPath = file.absolutePath,
                    description = "Instalado localmente (" + (file.length() / (1024 * 1024)) + " MB)"
                )
            } ?: emptyList()
    }

    suspend fun fetchRemoteCatalog(catalogUrl: String): List<GameItem> = withContext(Dispatchers.IO) {
        val list = mutableListOf<GameItem>()
        try {
            val url = URL(catalogUrl)
            val conn = url.openConnection() as HttpURLConnection
            conn.connectTimeout = 8000
            conn.readTimeout = 8000
            val jsonText = conn.inputStream.bufferedReader().use { it.readText() }
            val array = JSONArray(jsonText)
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                list.add(
                    GameItem(
                        id = obj.getString("id"),
                        title = obj.getString("title"),
                        systemId = obj.getString("systemId"),
                        downloadUrl = obj.optString("downloadUrl", null),
                        coverUrl = obj.optString("coverUrl", ""),
                        description = obj.optString("description", ""),
                        sizeMb = obj.optString("sizeMb", "N/A")
                    )
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        list
    }

    fun downloadGame(game: GameItem): Flow<Int> = flow {
        val downloadUrl = game.downloadUrl ?: return@flow
        val sysDir = File(getRomsRoot(), game.systemId)
        if (!sysDir.exists()) sysDir.mkdirs()
        val fileName = downloadUrl.substringAfterLast("/").ifEmpty { game.id + ".zip" }
        val targetFile = File(sysDir, fileName)
        val url = URL(downloadUrl)
        val conn = url.openConnection() as HttpURLConnection
        conn.connect()
        val totalLength = conn.contentLength
        val input = conn.inputStream
        val output = FileOutputStream(targetFile)
        val data = ByteArray(8192)
        var totalRead = 0L
        var count: Int
        while (input.read(data).also { count = it } != -1) {
            totalRead += count
            output.write(data, 0, count)
            if (totalLength > 0) {
                val progress = ((totalRead * 100) / totalLength).toInt()
                emit(progress)
            }
        }
        output.flush()
        output.close()
        input.close()
        emit(100)
    }.flowOn(Dispatchers.IO)
}
