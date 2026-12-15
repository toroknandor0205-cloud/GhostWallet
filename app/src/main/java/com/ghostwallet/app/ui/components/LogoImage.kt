package com.ghostwallet.app.ui.components

import android.graphics.BitmapFactory
import android.util.Base64
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ghostwallet.app.ui.theme.GhostAccentPurple
import com.ghostwallet.app.ui.theme.GhostPrimaryPurple

@Composable
fun GhostLogo(
    size: Dp = 40.dp,
    corner: Dp = 10.dp
) {
    val context = LocalContext.current
    val bitmap = remember {
        try {
            val sb = StringBuilder()
            var i = 0
            while (true) {
                try {
                    context.assets.open("logo_part_$i.b64").bufferedReader().use { sb.append(it.readText().trim()) }
                    i++
                } catch (_: Exception) {
                    break
                }
            }
            if (sb.isEmpty()) {
                try {
                    context.assets.open("logo.png.b64").bufferedReader().use { sb.append(it.readText().trim()) }
                } catch (_: Exception) {}
            }
            if (sb.isEmpty()) return@remember null
            val bytes = Base64.decode(sb.toString(), Base64.DEFAULT)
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
    } else {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(size)
                .clip(RoundedCornerShape(corner))
                .background(Brush.linearGradient(listOf(GhostPrimaryPurple, GhostAccentPurple)))
        ) {
            Text("👻", fontSize = (size.value * 0.5f).sp)
        }
    }
}
