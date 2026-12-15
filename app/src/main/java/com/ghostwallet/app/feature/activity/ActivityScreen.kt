package com.ghostwallet.app.feature.activity

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.ghostwallet.app.data.RepoHolder
import com.ghostwallet.app.data.model.TxStatus
import com.ghostwallet.app.data.model.TxType
import com.ghostwallet.app.ui.components.GhostCard
import com.ghostwallet.app.ui.components.TransactionRow
import com.ghostwallet.app.ui.theme.GhostCardBackground
import com.ghostwallet.app.ui.theme.GhostDivider
import com.ghostwallet.app.ui.theme.GhostPrimaryPurple
import com.ghostwallet.app.ui.theme.GhostPrimaryText
import com.ghostwallet.app.ui.theme.GhostSecondaryText

@Composable
fun ActivityScreen(navController: NavController? = null) {
    val repo = RepoHolder.repository
    val balanceVisible by repo.balanceVisible.collectAsState()
    var query by remember { mutableStateOf("") }
    var typeFilter by remember { mutableStateOf<TxType?>(null) }
    var statusFilter by remember { mutableStateOf<TxStatus?>(null) }

    val filtered = remember(query, typeFilter, statusFilter, repo.transactions.value) {
        repo.filterTransactions(typeFilter, statusFilter, query)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp)
            .padding(top = 12.dp)
    ) {
        Text(
            text = "Activity",
            color = GhostPrimaryText,
            fontSize = 22.sp,
            fontWeight = FontWeight.SemiBold
        )
        Text(
            text = "Simulated transaction history",
            color = GhostSecondaryText,
            fontSize = 13.sp,
            modifier = Modifier.padding(top = 4.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text("Search transactions", color = GhostSecondaryText) },
            leadingIcon = { Icon(Icons.Outlined.Search, null, tint = GhostSecondaryText) },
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

        Spacer(modifier = Modifier.height(10.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = typeFilter == null && statusFilter == null,
                onClick = { typeFilter = null; statusFilter = null },
                label = { Text("All") },
                colors = chipColors()
            )
            FilterChip(
                selected = typeFilter == TxType.SEND,
                onClick = { typeFilter = if (typeFilter == TxType.SEND) null else TxType.SEND },
                label = { Text("Sent") },
                colors = chipColors()
            )
            FilterChip(
                selected = typeFilter == TxType.RECEIVE,
                onClick = { typeFilter = if (typeFilter == TxType.RECEIVE) null else TxType.RECEIVE },
                label = { Text("Received") },
                colors = chipColors()
            )
            FilterChip(
                selected = statusFilter == TxStatus.PENDING,
                onClick = { statusFilter = if (statusFilter == TxStatus.PENDING) null else TxStatus.PENDING },
                label = { Text("Pending") },
                colors = chipColors()
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        LazyColumn(modifier = Modifier.fillMaxSize()) {
            item {
                GhostCard(modifier = Modifier.fillMaxWidth()) {
                    Column {
                        if (filtered.isEmpty()) {
                            Text(
                                text = "No transactions match",
                                color = GhostSecondaryText,
                                fontSize = 14.sp,
                                modifier = Modifier.padding(vertical = 24.dp)
                            )
                        } else {
                            filtered.forEach { tx ->
                                TransactionRow(
                                    tx = tx,
                                    balanceVisible = balanceVisible,
                                    modifier = Modifier.clickable {
                                        navController?.navigate("tx/${tx.id}")
                                    }
                                )
                            }
                        }
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }
}

@Composable
private fun chipColors() = FilterChipDefaults.filterChipColors(
    selectedContainerColor = GhostPrimaryPurple.copy(alpha = 0.2f),
    selectedLabelColor = GhostPrimaryPurple,
    containerColor = GhostCardBackground,
    labelColor = GhostSecondaryText
)
