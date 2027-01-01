// SPDX-License-Identifier: MIT
// Copyright (c) 2027 Riasad Alvi

package si.jakobkreft.aftergleam.data

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.LruCache
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

/**
 * The first figure of an arXiv paper, taken from arXiv's HTML version.
 *
 * Null for other servers, for papers with no HTML version and for papers with no raster figure.
 * The idea follows PaperScroll's `figures.py`, MIT License, Copyright (c) 2026 Kunyu Yang.
 */
object Figures {
    private const val WIDTH = 1080
    private const val MAX_BYTES = 8_000_000

    private val pages = RateLimiter(3_000)
    private val memory = object : LruCache<String, Bitmap>(24 * 1024 * 1024) {
        override fun sizeOf(key: String, value: Bitmap) = value.byteCount
    }

    private val figure = Regex(
        """<figure[^>]*\bltx_figure\b[^>]*>(?:(?!</figure>).)*?<img[^>]*?\bsrc="([^"]+)"""",
        RegexOption.DOT_MATCHES_ALL,
    )
    private val base = Regex("""<base[^>]*\bhref="([^"]+)"""")

    fun cached(id: String): Bitmap? = memory.get(id)

    /** The address of the figure in [html], resolved as a browser would. */
    fun imageUrl(html: String, pageUrl: String): String? {
        val src = figure.find(html)?.groupValues?.get(1) ?: return null
        if (src.startsWith("data:")) return null
        val page = URL(pageUrl)
        val from = base.find(html)?.groupValues?.get(1)?.let { URL(page, it) } ?: page
        return URL(from, src).toString()
    }

    suspend fun load(dir: File, paper: Paper): Bitmap? = withContext(Dispatchers.IO) {
        if (paper.source != Source.ARXIV) return@withContext null
        memory.get(paper.id)?.let { return@withContext it }

        dir.mkdirs()
        val name = paper.id.replace(Regex("[^0-9A-Za-z._-]"), "_")
        val file = File(dir, name)
        val none = File(dir, "$name.none")
        if (none.exists()) return@withContext null

        // An empty file is a save that was cut short, and is fetched again.
        if (file.length() == 0L) {
            val pageUrl = "https://arxiv.org/html/${paper.id}"
            // Null is "no answer" as much as "no page", so it is not remembered.
            val html = pages.paced { Http.get(pageUrl) } ?: return@withContext null
            val url = runCatching { imageUrl(html, pageUrl) }.getOrNull()
            if (url == null) {
                none.createNewFile()
                return@withContext null
            }
            val bytes = download(url) ?: return@withContext null
            if (bytes.isEmpty()) return@withContext null
            // Written aside and renamed, so a file under its own name is always whole.
            val part = File(dir, "$name.part")
            part.writeBytes(bytes)
            if (!part.renameTo(file)) return@withContext null
        }
        val bitmap = decode(file)
        if (bitmap == null) file.delete() else memory.put(paper.id, bitmap)
        bitmap
    }

    private fun download(url: String): ByteArray? = runCatching {
        val conn = (URL(url).openConnection() as HttpURLConnection).apply {
            setRequestProperty("User-Agent", Http.USER_AGENT)
            connectTimeout = 20_000
            readTimeout = 30_000
        }
        try {
            if (conn.responseCode != 200 || conn.contentLength > MAX_BYTES) null
            else conn.inputStream.use { it.readBytes() }
        } finally {
            conn.disconnect()
        }
    }.getOrNull()

    private fun decode(file: File): Bitmap? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(file.path, bounds)
        var sample = 1
        while (bounds.outWidth / (sample * 2) >= WIDTH || bounds.outHeight / (sample * 2) >= WIDTH) sample *= 2
        return BitmapFactory.decodeFile(file.path, BitmapFactory.Options().apply { inSampleSize = sample })
    }
}
