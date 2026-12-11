package com.retro.batoceradroid.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.util.zip.Inflater

// Los nucleos de libretro se distribuyen como .so.z (comprimido con zlib, sin cabecera zip).
// Esto lo descomprime y lo deja en filesDir/cores/ listo para cargar con System.load().
object CoreManager {
    fun coresDir(ctx: Context): File {
        val d = File(ctx.filesDir, "cores")
        if (!d.exists()) d.mkdirs()
        return d
    }

    fun coreFile(ctx: Context, fileName: String): File = File(coresDir(ctx), fileName)

    fun isCoreReady(ctx: Context, fileName: String?): Boolean {
        if (fileName.isNullOrEmpty()) return false
        val f = coreFile(ctx, fileName)
        return f.exists() && f.length() > 100_000
    }

    // Descarga el .so.z y emite progreso 0..100
    fun downloadCore(ctx: Context, fileName: String, url: String): Flow<Int> = flow {
        val dir = coresDir(ctx)
        val tmpZ = File(dir, fileName + ".z")
        val target = File(dir, fileName)
        try {
            val conn = URL(url).openConnection() as HttpURLConnection
            conn.connectTimeout = 15000
            conn.readTimeout = 15000
            conn.connect()
            val total = conn.contentLength
            conn.inputStream.use { input ->
                tmpZ.outputStream().use { output ->
                    val buf = ByteArray(16384)
                    var read = 0L
                    var n: Int
                    while (input.read(buf).also { n = it } != -1) {
                        output.write(buf, 0, n)
                        read += n
                        if (total > 0) emit(((read * 90) / total).toInt().coerceIn(0, 90))
                    }
                }
            }
            emit(92)
            // Descomprimir zlib -> .so
            val compressed = tmpZ.readBytes()
            val inflater = Inflater()
            inflater.setInput(compressed)
            target.outputStream().use { out ->
                val buf = ByteArray(65536)
                while (!inflater.finished()) {
                    val n = inflater.inflate(buf)
                    if (n == 0) break
                    out.write(buf, 0, n)
                }
            }
            inflater.end()
            tmpZ.delete()
            // El .so debe ser ejecutable/cargable
            target.setReadable(true, false)
            emit(100)
        } catch (e: Exception) {
            e.printStackTrace()
            tmpZ.delete()
            throw e
        }
    }.flowOn(Dispatchers.IO)

    suspend fun deleteCore(ctx: Context, fileName: String) = withContext(Dispatchers.IO) {
        coreFile(ctx, fileName).delete()
    }
}
