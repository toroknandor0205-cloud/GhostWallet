package com.ghostwallet.app.feature.transfer

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.ghostwallet.app.data.RepoHolder
import com.ghostwallet.app.data.model.Asset
import com.ghostwallet.app.ui.components.formatQty
import com.ghostwallet.app.ui.components.formatUsd
import com.ghostwallet.app.ui.theme.GhostCardBackground
import com.ghostwallet.app.ui.theme.GhostDivider
import com.ghostwallet.app.ui.theme.GhostPrimaryPurple
import com.ghostwallet.app.ui.theme.GhostPrimaryText
import com.ghostwallet.app.ui.theme.GhostSecondaryText
import com.ghostwallet.app.ui.theme.GhostSuccess
import com.ghostwallet.app.ui.theme.GhostError

enum class SendStep { SELECT, AMOUNT, REVIEW, DONE }

@Composable
fun SendScreen(navController: NavController) {
    val repo = RepoHolder.repository
    val assets by repo.assets.collectAsState()
    var step by remember { mutableStateOf(SendStep.SELECT) }
    var selected by remember { mutableStateOf<Asset?>(null) }
    var recipient by remember { mutableStateOf("") }
    var amountText by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var lastTxId by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(top = 8.dp, bottom = 32.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = {
                if (step == SendStep.SELECT || step == SendStep.DONE) navController.popBackStack()
                else step = SendStep.values()[step.ordinal - 1]
            }) {
                Icon(Icons.AutoMirrored.Outlined.ArrowBack, null, tint = GhostPrimaryText)
            }
            Text(
                text = when (step) {
                    SendStep.SELECT -> "Send"
                    SendStep.AMOUNT -> "Enter amount"
                    SendStep.REVIEW -> "Review"
                    SendStep.DONE -> "Sent"
                },
                color = GhostPrimaryText,
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        when (step) {
            SendStep.SELECT -> {
                Text("Select asset", color = GhostSecondaryText, fontSize = 13.sp)
                Spacer(modifier = Modifier.height(12.dp))
                assets.forEach { asset ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(GhostCardBackground)
                            .clickable {
                                selected = asset
                                step = SendStep.AMOUNT
                            }
                            .padding(14.dp)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(Color(asset.colorHex).copy(alpha = 0.2f))
                        ) {
                            Text(asset.iconEmoji, fontSize = 18.sp)
                        }
                        Spacer(modifier = Modifier.size(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(asset.name, color = GhostPrimaryText, fontWeight = FontWeight.Medium)
                            Text(formatQty(asset.quantity, asset.ticker), color = GhostSecondaryText, fontSize = 13.sp)
                        }
                        Text(formatUsd(asset.valueUsd), color = GhostPrimaryText, fontSize = 14.sp)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }

            SendStep.AMOUNT -> {
                val asset = selected ?: return
                Text("${asset.iconEmoji}  ${asset.ticker}", color = GhostPrimaryText, fontSize = 16.sp)
                Text("Available: ${formatQty(asset.quantity, asset.ticker)}", color = GhostSecondaryText, fontSize = 13.sp)
                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = recipient,
                    onValueChange = { recipient = it; error = null },
                    label = { Text("Recipient") },
                    placeholder = { Text("@username or address") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = fieldColors()
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it.filter { c -> c.isDigit() || c == '.' }; error = null },
                    label = { Text("Amount") },
                    placeholder = { Text("0.00") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = fieldColors(),
                    trailingIcon = {
                        Text(
                            text = "Max",
                            color = GhostPrimaryPurple,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier
                                .clickable { amountText = asset.quantity.toString() }
                                .padding(end = 12.dp)
                        )
                    }
                )
                if (error != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(error!!, color = GhostError, fontSize = 13.sp)
                }
                Spacer(modifier = Modifier.height(24.dp))
                Button(
                    onClick = {
                        val amt = amountText.toDoubleOrNull()
                        when {
                            recipient.isBlank() -> error = "Enter a recipient"
                            amt == null || amt <= 0 -> error = "Enter a valid amount"
                            amt > asset.quantity -> error = "Insufficient balance"
                            else -> { error = null; step = SendStep.REVIEW }
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = GhostPrimaryPurple)
                ) {
                    Text("Continue", fontWeight = FontWeight.SemiBold)
                }
            }

            SendStep.REVIEW -> {
                val asset = selected ?: return
                val amt = amountText.toDoubleOrNull() ?: 0.0
                ReviewRow("Asset", "${asset.iconEmoji} ${asset.ticker}")
                ReviewRow("Amount", formatQty(amt, asset.ticker))
                ReviewRow("USD value", formatUsd(amt * asset.priceUsd))
                ReviewRow("To", recipient)
                ReviewRow("Network fee", "Simulated · free")
                Spacer(modifier = Modifier.height(24.dp))
                Button(
                    onClick = {
                        val err = repo.send(asset.id, amt, recipient)
                        if (err != null) error = err
                        else {
                            lastTxId = repo.transactions.value.firstOrNull()?.id
                            step = SendStep.DONE
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = GhostPrimaryPurple)
                ) {
                    Text("Confirm send", fontWeight = FontWeight.SemiBold)
                }
                if (error != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(error!!, color = GhostError, fontSize = 13.sp)
                }
            }

            SendStep.DONE -> {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth().padding(top = 40.dp)
                ) {
                    Icon(
                        Icons.Outlined.CheckCircle,
                        contentDescription = null,
                        tint = GhostSuccess,
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Transfer complete", color = GhostPrimaryText, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
                    Text("Simulated transaction recorded", color = GhostSecondaryText, fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(32.dp))
                    Button(
                        onClick = { navController.popBackStack() },
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = GhostPrimaryPurple)
                    ) {
                        Text("Done", fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

@Composable
private fun ReviewRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = GhostSecondaryText, fontSize = 14.sp)
        Text(value, color = GhostPrimaryText, fontSize = 14.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun fieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = GhostPrimaryPurple,
    unfocusedBorderColor = GhostDivider,
    focusedContainerColor = GhostCardBackground,
    unfocusedContainerColor = GhostCardBackground,
    focusedTextColor = GhostPrimaryText,
    unfocusedTextColor = GhostPrimaryText,
    cursorColor = GhostPrimaryPurple,
    focusedLabelColor = GhostSecondaryText,
    unfocusedLabelColor = GhostSecondaryText
)
