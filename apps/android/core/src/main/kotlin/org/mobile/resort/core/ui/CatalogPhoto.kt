package org.mobile.resort.core.ui

import androidx.annotation.DrawableRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import coil3.compose.AsyncImage
import org.mobile.resort.core.network.ApiClientFactory

/** [photo] is a server photo name or the bytes of a picked photo. */
@Composable
fun CatalogPhoto(photo: Any?, @DrawableRes default: Int, modifier: Modifier = Modifier) {
    val placeholder = painterResource(default)
    AsyncImage(
        model = if (photo is String) "${ApiClientFactory.baseUrl}/photos/$photo" else photo,
        contentDescription = null,
        modifier = modifier,
        placeholder = placeholder,
        error = placeholder,
        fallback = placeholder,
        contentScale = ContentScale.Crop,
    )
}
