package com.ghostwallet.app.feature.wallet

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.ghostwallet.app.data.RepoHolder
import com.ghostwallet.app.ui.components.GhostCard
import com.ghostwallet.app.ui.components.SectionHeader
import com.ghostwallet.app.ui.components.SimplePriceChart
import com.ghostwallet.app.ui.components.TransactionRow
import com.ghostwallet.app.ui.components.formatChange
import com.ghostwallet.app.ui.components.formatQty
import com.ghostwallet.app.ui.components.formatUsd
import com.ghostwallet.app.ui.theme.GhostPrimaryText
import com.ghostwallet.app.ui.theme.GhostSecondaryText
import com.ghostwallet.app.ui.theme.GhostSuccess
import com.ghostwallet.app.ui.theme.GhostError

@Composable
fun AssetDetailScreen(
    assetId: String,
    navController: NavController
) {
    val repo = RepoHolder.repository
    val balanceVisible by repo.balanceVisible.collectAsState()
    val asset = repo.assetById(assetId)

    if (asset == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Asset not found", color = GhostSecondaryText)
        }
        return
    }

    val relatedTx = repo.transactionsForAsset(asset.ticker)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(top = 8.dp, bottom = 24.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { navController.popBackStack() }) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                    contentDescription = "Back",
                    tint = GhostPrimaryText
                )
            }
            Spacer(modifier = Modifier.size(4.dp))
            Text(
                text = asset.name,
                color = GhostPrimaryText,
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(Color(asset.colorHex).copy(alpha = 0.2f))
            ) {
                Text(asset.iconEmoji, fontSize = 28.sp)
            }
            Spacer(modifier = Modifier.size(16.dp))
            Column {
                Text(
                    text = asset.ticker,
                    color = GhostSecondaryText,
                    fontSize = 14.sp
                )
                Text(
                    text = formatUsd(asset.priceUsd),
                    color = GhostPrimaryText,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = formatChange(asset.change24hPercent),
                    color = if (asset.change24hPercent >= 0) GhostSuccess else GhostError,
                    fontSize = 14.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        GhostCard(modifier = Modifier.fillMaxWidth()) {
            Column {
                Text("Your balance", color = GhostSecondaryText, fontSize = 13.sp)
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = formatQty(asset.quantity, asset.ticker),
                    color = GhostPrimaryText,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = formatUsd(asset.valueUsd, balanceVisible),
                    color = GhostSecondaryText,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        GhostCard(modifier = Modifier.fillMaxWidth()) {
            Column {
                Text("7-day trend (simulated)", color = GhostSecondaryText, fontSize = 13.sp)
                Spacer(modifier = Modifier.height(12.dp))
                SimplePriceChart(
                    changePercent = asset.change24hPercent,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        if (relatedTx.isNotEmpty()) {
            Spacer(modifier = Modifier.height(24.dp))
            SectionHeader(title = "Related activity")
            Spacer(modifier = Modifier.height(8.dp))
            GhostCard(modifier = Modifier.fillMaxWidth()) {
                Column {
                    relatedTx.forEach { tx ->
                        TransactionRow(tx = tx, balanceVisible = balanceVisible)
                    }
                }
            }
        }
    }
}
