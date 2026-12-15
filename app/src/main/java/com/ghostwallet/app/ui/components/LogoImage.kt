package com.ghostwallet.app.ui.components

import android.graphics.BitmapFactory
import android.util.Base64
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun GhostLogo(
    size: Dp = 40.dp,
    corner: Dp = 10.dp
) {
    val context = LocalContext.current
    val bitmap = remember {
        try {
            val b64 = context.assets.open("logo.png.b64").bufferedReader().use { it.readText() }
            val bytes = Base64.decode(b64, Base64.DEFAULT)
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
        } catch (_: Exception) {
            null
        }
    }
    if (bitmap != null) {
        Image(
            bitmap = bitmap.asImageBitmap(),
            contentDescription = "GhostWallet",
            modifier = Modifier
                .size(size)
                .clip(RoundedCornerShape(corner))
        )
    }
}
