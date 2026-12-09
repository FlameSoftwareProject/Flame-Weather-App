package app.flameproject.weather.data.remote

import android.content.Context
import android.graphics.BitmapFactory
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.Request
import java.io.File
import java.security.MessageDigest

/**
 * Disk-backed tile loader: every successful download is persisted under app storage
 * and served from there on later launches or when the network is unavailable.
 */
object MapTileClient {

    private const val MAX_TILES_PER_TEMPLATE = 2000
    private const val EVICT_COUNT = 400

    private fun root(context: Context): File =
        File(context.applicationContext.filesDir, "map_tiles").apply { mkdirs() }

    private fun templateDir(context: Context, template: String): File =
        File(root(context), hash(template)).apply { mkdirs() }

    private fun tileFile(context: Context, template: String, url: String): File =
        File(templateDir(context, template), hash(url) + ".tile")

    suspend fun bitmap(context: Context, url: String, template: String): ImageBitmap? =
        withContext(Dispatchers.IO) {
            val file = tileFile(context, template, url)
            val bytes = if (file.exists()) {
                runCatching { file.readBytes() }.getOrNull()
            } else {
                download(url)?.also { data ->
                    runCatching { file.writeBytes(data) }
                    trim(context, template)
                }
            }
            bytes?.let { data ->
                runCatching { BitmapFactory.decodeByteArray(data, 0, data.size)?.asImageBitmap() }
                    .getOrNull()
            }
        }

    private fun download(url: String): ByteArray? = runCatching {
        val request = Request.Builder().url(url).build()
        NetworkClient.okHttpClient.newCall(request).execute().use { response ->
            if (!response.isSuccessful) return@use null
            response.body?.bytes()
        }
    }.getOrNull()

    private fun trim(context: Context, template: String) {
        val files = templateDir(context, template).listFiles() ?: return
        if (files.size <= MAX_TILES_PER_TEMPLATE) return
        files.sortedBy { it.lastModified() }.take(EVICT_COUNT).forEach { it.delete() }
    }

    fun hasCachedTiles(context: Context, template: String): Boolean =
        templateDir(context, template).listFiles()?.isNotEmpty() == true

    fun isCached(context: Context, template: String, url: String): Boolean =
        tileFile(context, template, url).exists()

    fun rememberTemplate(context: Context, template: String) {
        runCatching { File(root(context), "last_template").writeText(template) }
    }

    fun lastTemplate(context: Context): String? =
        runCatching {
            File(root(context), "last_template").takeIf { it.exists() }?.readText()?.takeIf { it.isNotBlank() }
        }.getOrNull()

    private fun hash(value: String): String =
        MessageDigest.getInstance("SHA-1")
            .digest(value.toByteArray())
            .joinToString("") { (it.toInt() and 0xFF).toString(16).padStart(2, '0') }
}
