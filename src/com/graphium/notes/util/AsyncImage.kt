package com.graphium.notes.util

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

/** Stand-in for coil's AsyncImage (coil isn't in AOSP); loads a local file off the main thread. */
@Composable
fun AsyncImage(
    model: File,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Fit,
) {
    val bitmap: ImageBitmap? by produceState<ImageBitmap?>(null, model) {
        value =
            withContext(Dispatchers.IO) {
                runCatching { BitmapFactory.decodeFile(model.absolutePath)?.asImageBitmap() }.getOrNull()
            }
    }
    bitmap?.let {
        Image(
            bitmap = it,
            contentDescription = contentDescription,
            modifier = modifier,
            contentScale = contentScale,
        )
    }
}
