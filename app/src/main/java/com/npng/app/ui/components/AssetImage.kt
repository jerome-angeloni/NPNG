package com.npng.app.ui.components

import android.content.Context
import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Shows an image bundled in `app/src/main/assets/`.
 *
 * Decoding happens off the main thread, is downsampled to [requestedSizePx] and the
 * result is cached in memory, so the image can be used inside a `LazyColumn` without
 * being decoded again every time a row scrolls back into view.
 *
 * When [assetPath] is `null` or the file cannot be read, an empty placeholder with the
 * `surfaceVariant` background is drawn instead.
 */
@Composable
fun AssetImage(
    assetPath: String?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
    requestedSizePx: Int = DEFAULT_SIZE_PX,
) {
    val context = LocalContext.current
    val image by produceState(
        initialValue = assetPath?.let { AssetBitmapCache.get(it, requestedSizePx) },
        assetPath,
        requestedSizePx,
    ) {
        value = if (assetPath == null) null else loadAsset(context, assetPath, requestedSizePx)
    }

    val bitmap = image
    if (bitmap == null) {
        Box(modifier = modifier.background(MaterialTheme.colorScheme.surfaceVariant))
    } else {
        Image(
            bitmap = bitmap,
            contentDescription = contentDescription,
            modifier = modifier,
            contentScale = contentScale,
        )
    }
}

/** Decodes [assetPath] into the cache ahead of time, so the next [AssetImage] shows it at once. */
suspend fun preloadAsset(context: Context, assetPath: String, requestedSizePx: Int) {
    loadAsset(context, assetPath, requestedSizePx)
}

private const val DEFAULT_SIZE_PX = 192

private suspend fun loadAsset(context: Context, path: String, requestedSizePx: Int): ImageBitmap? =
    AssetBitmapCache.get(path, requestedSizePx) ?: withContext(Dispatchers.IO) {
        decodeAsset(context, path, requestedSizePx)
            ?.also { AssetBitmapCache.put(path, requestedSizePx, it) }
    }

private fun decodeAsset(context: Context, path: String, requestedSizePx: Int): ImageBitmap? =
    runCatching {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.assets.open(path).use { BitmapFactory.decodeStream(it, null, bounds) }
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

        val options = BitmapFactory.Options().apply {
            inSampleSize = sampleSizeFor(bounds.outWidth, bounds.outHeight, requestedSizePx)
        }
        context.assets.open(path).use {
            BitmapFactory.decodeStream(it, null, options)?.asImageBitmap()
        }
    }.getOrNull()

/** Largest power of two that keeps the decoded bitmap at or above [requestedSizePx]. */
private fun sampleSizeFor(width: Int, height: Int, requestedSizePx: Int): Int {
    var sampleSize = 1
    while (width / (sampleSize * 2) >= requestedSizePx || height / (sampleSize * 2) >= requestedSizePx) {
        sampleSize *= 2
    }
    return sampleSize
}

/**
 * In-memory cache limited by bitmap size (an eighth of the app's memory budget) rather than by
 * entry count, so small thumbnails and full-size pictures can share it safely.
 */
private object AssetBitmapCache {
    private const val BYTES_PER_PIXEL = 4

    private val cache = object : LruCache<String, ImageBitmap>(maxSizeKb()) {
        override fun sizeOf(key: String, value: ImageBitmap): Int =
            maxOf(1, value.width * value.height * BYTES_PER_PIXEL / 1024)
    }

    fun get(path: String, sizePx: Int): ImageBitmap? = cache.get(key(path, sizePx))

    fun put(path: String, sizePx: Int, bitmap: ImageBitmap) {
        cache.put(key(path, sizePx), bitmap)
    }

    private fun key(path: String, sizePx: Int) = "$path@$sizePx"

    private fun maxSizeKb() = (Runtime.getRuntime().maxMemory() / 1024 / 8).toInt()
}
