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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.ghostwallet.app.data.AssetSort
import com.ghostwallet.app.data.RepoHolder
import com.ghostwallet.app.ui.components.AssetRow
import com.ghostwallet.app.ui.components.GhostCard
import com.ghostwallet.app.ui.components.formatUsd
import com.ghostwallet.app.ui.theme.GhostCardBackground
import com.ghostwallet.app.ui.theme.GhostDivider
import com.ghostwallet.app.ui.theme.GhostPrimaryPurple
import com.ghostwallet.app.ui.theme.GhostPrimaryText
import com.ghostwallet.app.ui.theme.GhostSecondaryText

@Composable
fun WalletScreen(navController: NavController? = null) {
    val repo = RepoHolder.repository
    val balanceVisible by repo.balanceVisible.collectAsState()
    var query by remember { mutableStateOf("") }
    var sort by remember { mutableStateOf(AssetSort.VALUE_DESC) }

    val displayed = remember(query, sort) {
        val base = if (query.isBlank()) repo.sortedAssets(sort)
        else repo.searchAssets(query).let { list ->
            when (sort) {
                AssetSort.VALUE_DESC -> list.sortedByDescending { it.valueUsd }
                AssetSort.VALUE_ASC -> list.sortedBy { it.valueUsd }
                AssetSort.NAME -> list.sortedBy { it.name }
                AssetSort.CHANGE_DESC -> list.sortedByDescending { it.change24hPercent }
            }
        }
        base
    }

    val portfolio = repo.portfolio()
    val total = portfolio.totalUsd

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp)
            .padding(top = 12.dp)
    ) {
        Text(
            text = "Wallet",
            color = GhostPrimaryText,
            fontSize = 22.sp,
            fontWeight = FontWeight.SemiBold
        )
        Text(
            text = formatUsd(total, balanceVisible),
            color = GhostSecondaryText,
            fontSize = 14.sp,
            modifier = Modifier.padding(top = 4.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Portfolio distribution bar
        GhostCard(modifier = Modifier.fillMaxWidth()) {
            Column {
                Text(
                    text = "Allocation",
                    color = GhostSecondaryText,
                    fontSize = 12.sp
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(5.dp))
                ) {
                    displayed.take(6).forEach { asset ->
                        val weight = (asset.valueUsd / total).toFloat().coerceAtLeast(0.02f)
                        Box(
                            modifier = Modifier
                                .weight(weight)
                                .height(10.dp)
                                .background(Color(asset.colorHex))
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    displayed.take(4).forEach { asset ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .width(8.dp)
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(Color(asset.colorHex))
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = asset.ticker,
                                color = GhostSecondaryText,
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Search
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text("Search assets", color = GhostSecondaryText) },
            leadingIcon = {
                Icon(Icons.Outlined.Search, contentDescription = null, tint = GhostSecondaryText)
            },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = GhostPrimaryPurple,
                unfocusedBorderColor = GhostDivider,
                focusedContainerColor = GhostCardBackground,
                unfocusedContainerColor = GhostCardBackground,
                focusedTextColor = GhostPrimaryText,
                unfocusedTextColor = GhostPrimaryText,
                cursorColor = GhostPrimaryPurple
            )
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Sort chips
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            SortChip("Value", sort == AssetSort.VALUE_DESC) { sort = AssetSort.VALUE_DESC }
            SortChip("Name", sort == AssetSort.NAME) { sort = AssetSort.NAME }
            SortChip("24h", sort == AssetSort.CHANGE_DESC) { sort = AssetSort.CHANGE_DESC }
        }

        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(
            modifier = Modifier.fillMaxSize()
        ) {
            items(displayed, key = { it.id }) { asset ->
                AssetRow(
                    asset = asset,
                    balanceVisible = balanceVisible,
                    onClick = { navController?.navigate("asset/${asset.id}") }
                )
            }
            item { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }
}

@Composable
private fun SortChip(label: String, selected: Boolean, onClick: () -> Unit) {
    TextButton(onClick = onClick) {
        Text(
            text = label,
            color = if (selected) GhostPrimaryPurple else GhostSecondaryText,
            fontSize = 13.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
        )
    }
}
