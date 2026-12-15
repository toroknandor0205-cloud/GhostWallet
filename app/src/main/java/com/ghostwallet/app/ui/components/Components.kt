package com.ghostwallet.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowDownward
import androidx.compose.material.icons.outlined.ArrowUpward
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ghostwallet.app.data.model.Asset
import com.ghostwallet.app.data.model.Transaction
import com.ghostwallet.app.data.model.TxType
import com.ghostwallet.app.ui.theme.GhostAccentPurple
import com.ghostwallet.app.ui.theme.GhostCardBackground
import com.ghostwallet.app.ui.theme.GhostDivider
import com.ghostwallet.app.ui.theme.GhostPrimaryPurple
import com.ghostwallet.app.ui.theme.GhostPrimaryText
import com.ghostwallet.app.ui.theme.GhostSecondaryText
import com.ghostwallet.app.ui.theme.GhostSuccess
import com.ghostwallet.app.ui.theme.GhostError
import java.text.NumberFormat
import java.util.Locale

fun formatUsd(value: Double, visible: Boolean = true): String {
    if (!visible) return "••••••"
    return NumberFormat.getCurrencyInstance(Locale.US).format(value)
}

fun formatQty(qty: Double, ticker: String): String {
    return when {
        qty >= 1_000_000 -> String.format("%.2fM %s", qty / 1_000_000, ticker)
        qty >= 1_000 -> String.format("%.2fK %s", qty / 1_000, ticker)
        qty >= 1 -> String.format("%.4f %s", qty, ticker)
        else -> String.format("%.6f %s", qty, ticker)
    }
}

fun formatChange(percent: Double): String {
    val sign = if (percent >= 0) "+" else ""
    return String.format("%s%.2f%%", sign, percent)
}

@Composable
fun GhostCard(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(GhostCardBackground)
            .padding(16.dp)
    ) {
        content()
    }
}

@Composable
fun QuickActionButton(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(52.dp)
                .clip(CircleShape)
                .background(GhostPrimaryPurple.copy(alpha = 0.18f))
                .border(1.dp, GhostPrimaryPurple.copy(alpha = 0.35f), CircleShape)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = GhostAccentPurple,
                modifier = Modifier.size(24.dp)
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = label,
            color = GhostPrimaryText,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
fun AssetRow(
    asset: Asset,
    balanceVisible: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(Color(asset.colorHex).copy(alpha = 0.2f))
        ) {
            Text(
                text = asset.iconEmoji,
                fontSize = 20.sp
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = asset.name,
                color = GhostPrimaryText,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = formatQty(asset.quantity, asset.ticker),
                color = GhostSecondaryText,
                fontSize = 13.sp
            )
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = formatUsd(asset.valueUsd, balanceVisible),
                color = GhostPrimaryText,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = formatChange(asset.change24hPercent),
                color = if (asset.change24hPercent >= 0) GhostSuccess else GhostError,
                fontSize = 13.sp
            )
        }
    }
}

@Composable
fun TransactionRow(
    tx: Transaction,
    balanceVisible: Boolean,
    modifier: Modifier = Modifier
) {
    val isIncoming = tx.type == TxType.RECEIVE || tx.type == TxType.ADD_FUNDS
    val icon = when (tx.type) {
        TxType.SEND -> Icons.Outlined.ArrowUpward
        TxType.RECEIVE, TxType.ADD_FUNDS -> Icons.Outlined.ArrowDownward
        TxType.SWAP -> Icons.Outlined.SwapHoriz
    }
    val amountPrefix = if (isIncoming) "+" else "-"

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(GhostPrimaryPurple.copy(alpha = 0.15f))
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (isIncoming) GhostSuccess else GhostAccentPurple,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = tx.counterparty,
                color = GhostPrimaryText,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = tx.type.name.lowercase().replaceFirstChar { it.uppercase() },
                color = GhostSecondaryText,
                fontSize = 12.sp
            )
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = if (balanceVisible) "$amountPrefix${String.format("%.4f", tx.amount)} ${tx.assetTicker}" else "••••",
                color = if (isIncoming) GhostSuccess else GhostPrimaryText,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = formatUsd(tx.amountUsd, balanceVisible),
                color = GhostSecondaryText,
                fontSize = 12.sp
            )
        }
    }
}

@Composable
fun SectionHeader(
    title: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            color = GhostPrimaryText,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold
        )
        if (actionLabel != null && onAction != null) {
            Text(
                text = actionLabel,
                color = GhostPrimaryPurple,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.clickable(onClick = onAction)
            )
        }
    }
}

@Composable
fun SimplePriceChart(
    changePercent: Double,
    modifier: Modifier = Modifier
) {
    val positive = changePercent >= 0
    val lineColor = if (positive) GhostSuccess else GhostError
    // Simple decorative chart bars representing fictional history
    val heights = if (positive) listOf(0.3f, 0.45f, 0.4f, 0.55f, 0.5f, 0.7f, 0.65f, 0.85f, 0.9f, 1.0f)
    else listOf(1.0f, 0.9f, 0.85f, 0.7f, 0.65f, 0.5f, 0.55f, 0.4f, 0.45f, 0.3f)

    Row(
        modifier = modifier.height(80.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        heights.forEach { h ->
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .height((80 * h).dp)
                    .clip(RoundedCornerShape(topStart = 3.dp, topEnd = 3.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(lineColor.copy(alpha = 0.15f), lineColor.copy(alpha = 0.7f))
                        )
                    )
            )
        }
    }
}
