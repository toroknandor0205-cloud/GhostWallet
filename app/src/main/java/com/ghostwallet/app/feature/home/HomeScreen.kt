package com.ghostwallet.app.feature.home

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ArrowDownward
import androidx.compose.material.icons.outlined.ArrowUpward
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.ghostwallet.app.data.RepoHolder
import com.ghostwallet.app.navigation.NavDestination
import com.ghostwallet.app.ui.components.AssetRow
import com.ghostwallet.app.ui.components.GhostCard
import com.ghostwallet.app.ui.components.QuickActionButton
import com.ghostwallet.app.ui.components.SectionHeader
import com.ghostwallet.app.ui.components.TransactionRow
import com.ghostwallet.app.ui.components.formatChange
import com.ghostwallet.app.ui.components.formatUsd
import com.ghostwallet.app.ui.theme.GhostAccentPurple
import com.ghostwallet.app.ui.theme.GhostCardBackground
import com.ghostwallet.app.ui.theme.GhostPrimaryPurple
import com.ghostwallet.app.ui.theme.GhostPrimaryText
import com.ghostwallet.app.ui.theme.GhostSecondaryText
import com.ghostwallet.app.ui.theme.GhostSuccess
import com.ghostwallet.app.ui.theme.GhostError

@Composable
fun HomeScreen(navController: NavController? = null) {
    val repo = RepoHolder.repository
    val assets by repo.assets.collectAsState()
    val transactions by repo.transactions.collectAsState()
    val balanceVisible by repo.balanceVisible.collectAsState()
    val portfolio = repo.portfolio()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(top = 12.dp, bottom = 24.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                listOf(GhostPrimaryPurple, GhostAccentPurple)
                            )
                        )
                ) {
                    Text("👻", fontSize = 20.sp)
                }
                Spacer(modifier = Modifier.size(12.dp))
                Column {
                    Text(
                        text = "GhostWallet",
                        color = GhostPrimaryText,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Good evening",
                        color = GhostSecondaryText,
                        fontSize = 13.sp
                    )
                }
            }
            IconButton(onClick = { /* notifications placeholder */ }) {
                Icon(
                    imageVector = Icons.Outlined.Notifications,
                    contentDescription = "Notifications",
                    tint = GhostSecondaryText
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Main balance card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(
                            GhostCardBackground,
                            GhostPrimaryPurple.copy(alpha = 0.12f)
                        )
                    )
                )
                .padding(20.dp)
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Total balance",
                        color = GhostSecondaryText,
                        fontSize = 13.sp
                    )
                    IconButton(
                        onClick = { repo.toggleBalanceVisibility() },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = if (balanceVisible) Icons.Outlined.Visibility else Icons.Outlined.VisibilityOff,
                            contentDescription = "Toggle visibility",
                            tint = GhostSecondaryText,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = formatUsd(portfolio.totalUsd, balanceVisible),
                    color = GhostPrimaryText,
                    fontSize = 34.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = formatChange(portfolio.change24hPercent),
                        color = if (portfolio.change24hPercent >= 0) GhostSuccess else GhostError,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = "  ·  24h",
                        color = GhostSecondaryText,
                        fontSize = 13.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Quick actions
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            QuickActionButton(
                label = "Send",
                icon = Icons.Outlined.ArrowUpward,
                onClick = { /* Phase 4 */ }
            )
            QuickActionButton(
                label = "Receive",
                icon = Icons.Outlined.ArrowDownward,
                onClick = { /* Phase 4 */ }
            )
            QuickActionButton(
                label = "Swap",
                icon = Icons.Outlined.SwapHoriz,
                onClick = { /* Phase 4 */ }
            )
            QuickActionButton(
                label = "Add Funds",
                icon = Icons.Outlined.Add,
                onClick = { /* Phase 4 */ }
            )
        }

        Spacer(modifier = Modifier.height(28.dp))

        // Asset overview
        SectionHeader(
            title = "Assets",
            actionLabel = "See all",
            onAction = { navController?.navigate(NavDestination.WALLET.route) }
        )
        Spacer(modifier = Modifier.height(8.dp))
        GhostCard(modifier = Modifier.fillMaxWidth()) {
            Column {
                assets.take(5).forEach { asset ->
                    AssetRow(
                        asset = asset,
                        balanceVisible = balanceVisible,
                        onClick = {
                            navController?.navigate("asset/${asset.id}")
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        // Recent activity
        SectionHeader(
            title = "Recent activity",
            actionLabel = "See all",
            onAction = { navController?.navigate(NavDestination.ACTIVITY.route) }
        )
        Spacer(modifier = Modifier.height(8.dp))
        GhostCard(modifier = Modifier.fillMaxWidth()) {
            Column {
                transactions.take(4).forEach { tx ->
                    TransactionRow(tx = tx, balanceVisible = balanceVisible)
                }
            }
        }
    }
}
