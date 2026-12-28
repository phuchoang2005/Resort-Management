package org.mobile.resort.auth.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import org.mobile.resort.core.R

@Composable
internal fun AuthHeader(welcome: String) {
    Box(Modifier.fillMaxWidth().height(200.dp).clip(MaterialTheme.shapes.extraLarge)) {
        Image(
            painterResource(R.drawable.resort_hero),
            contentDescription = null,
            modifier = Modifier.matchParentSize(),
            contentScale = ContentScale.Crop,
        )
        val scrim =
            Brush.verticalGradient(
                0f to Color.Transparent,
                0.5f to Color.Black.copy(alpha = 0.6f),
                1f to Color.Black.copy(alpha = 0.8f),
            )
        Box(Modifier.matchParentSize().background(scrim))
        Column(Modifier.align(Alignment.BottomStart).padding(16.dp)) {
            Text("Resort", style = MaterialTheme.typography.headlineLarge, color = Color.White)
            Text(welcome, style = MaterialTheme.typography.bodyLarge, color = Color.White)
        }
    }
}
