package com.example.relics.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.relics.storage.CloudMediaPackManager

/** Shows owner supplied cloud art when installed and keeps the bundled safe fallback. */
@Composable
fun CloudMediaArtwork(
    path: String,
    @DrawableRes fallbackRes: Int,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
    contentScale: ContentScale = ContentScale.Fit,
    fallbackColorFilter: ColorFilter? = null
) {
    val context = LocalContext.current
    val packState by CloudMediaPackManager.state.collectAsStateWithLifecycle()
    val bitmap by produceState<ImageBitmap?>(null, path, packState.installed) {
        value = if (packState.installed) CloudMediaPackManager.loadBitmap(context, path) else null
    }
    if (bitmap != null) {
        Image(bitmap = bitmap!!, contentDescription = contentDescription, contentScale = contentScale, modifier = modifier)
    } else {
        Image(painter = painterResource(fallbackRes), contentDescription = contentDescription, contentScale = contentScale, colorFilter = fallbackColorFilter, modifier = modifier)
    }
}
