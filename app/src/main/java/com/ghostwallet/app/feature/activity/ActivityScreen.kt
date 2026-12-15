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
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import com.ghostwallet.app.data.model.TxType
import com.ghostwallet.app.ui.components.GhostCard
import com.ghostwallet.app.ui.components.TransactionRow
import com.ghostwallet.app.ui.theme.GhostPrimaryPurple
import com.ghostwallet.app.ui.theme.GhostPrimaryText
import com.ghostwallet.app.ui.theme.GhostSecondaryText

enum class ActivityFilter { ALL, SEND, RECEIVE, SWAP }

@Composable
fun ActivityScreen(navController: NavController? = null) {
    val repo = RepoHolder.repository
    val transactions by repo.transactions.collectAsState()
    val balanceVisible by repo.balanceVisible.collectAsState()
    var filter by remember { mutableStateOf(ActivityFilter.ALL) }

    val filtered = when (filter) {
        ActivityFilter.ALL -> transactions
        ActivityFilter.SEND -> transactions.filter { it.type == TxType.SEND }
        ActivityFilter.RECEIVE -> transactions.filter {
            it.type == TxType.RECEIVE || it.type == TxType.ADD_FUNDS
        }
        ActivityFilter.SWAP -> transactions.filter { it.type == TxType.SWAP }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp)
            .padding(top = 12.dp)
    ) {
        Text("Activity", color = GhostPrimaryText, fontSize = 22.sp, fontWeight = FontWeight.SemiBold)
        Text(
            "Simulated transaction history",
            color = GhostSecondaryText,
            fontSize = 13.sp,
            modifier = Modifier.padding(top = 4.dp)
        )

        Spacer(modifier = Modifier.height(12.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(
                ActivityFilter.ALL to "All",
                ActivityFilter.SEND to "Sent",
                ActivityFilter.RECEIVE to "Received",
                ActivityFilter.SWAP to "Swaps"
            ).forEach { (f, label) ->
                FilterChip(
                    selected = filter == f,
                    onClick = { filter = f },
                    label = { Text(label, fontSize = 13.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = GhostPrimaryPurple.copy(alpha = 0.25f),
                        selectedLabelColor = GhostPrimaryPurple
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        LazyColumn(modifier = Modifier.fillMaxSize()) {
            item {
                GhostCard(modifier = Modifier.fillMaxWidth()) {
                    Column {
                        if (filtered.isEmpty()) {
                            Text(
                                "No transactions in this filter",
                                color = GhostSecondaryText,
                                fontSize = 14.sp,
                                modifier = Modifier.padding(vertical = 12.dp)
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
