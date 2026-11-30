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
        initialValue = assetPath?.let(AssetBitmapCache::get),
        assetPath,
        requestedSizePx,
    ) {
        if (assetPath == null) {
            value = null
        } else {
            value = AssetBitmapCache.get(assetPath) ?: withContext(Dispatchers.IO) {
                decodeAsset(context, assetPath, requestedSizePx)
                    ?.also { AssetBitmapCache.put(assetPath, it) }
            }
        }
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

private const val DEFAULT_SIZE_PX = 192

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

private object AssetBitmapCache {
    private val cache = LruCache<String, ImageBitmap>(MAX_ENTRIES)

    fun get(path: String): ImageBitmap? = cache.get(path)

    fun put(path: String, bitmap: ImageBitmap) {
        cache.put(path, bitmap)
    }

    private const val MAX_ENTRIES = 64
}
