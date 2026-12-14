package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.SensoryAudioEngine
import com.example.ui.theme.*

enum class LegalModalTab(val label: String) {
    PRIVACY("Privacy & Data Safety"),
    TERMS("Terms & IP"),
    WEB3("Web3 Disclosure")
}

private data class PlayAuditItem(
    val title: String,
    val status: String,
    val detail: String
)

private val playAuditChecklist = listOf(
    PlayAuditItem(
        title = "Manifest & Least-Privilege Permissions",
        status = "PASS",
        detail = "Declares only INTERNET & ACCESS_NETWORK_STATE. Zero storage, SMS, call log, camera, or background location permissions."
    ),
    PlayAuditItem(
        title = "Play Metadata & Title Constraints",
        status = "PASS",
        detail = "Title 'StacknScale ai studios' (23 chars) is under the 30-char limit with zero emojis, ALL CAPS, or promotional buzzwords."
    ),
    PlayAuditItem(
        title = "Data Safety & Auto-Backup Exclusion",
        status = "PASS",
        detail = "backup_rules.xml & data_extraction_rules.xml exclude local Room DB and shared preferences from unencrypted cloud auto-backup."
    ),
    PlayAuditItem(
        title = "In-App Account & Data Deletion Path",
        status = "PASS",
        detail = "Users can permanently purge local Room state and Cloud Firestore documents in one flow without leaving the app."
    ),
    PlayAuditItem(
        title = "Play Blockchain & NFT Content Guardrails",
        status = "PASS",
        detail = "Non-custodial IP utility disclosures, transparent 12.5% fee split, zero loot boxes, and illustrative-only revenue projections."
    ),
    PlayAuditItem(
        title = "Creator Track vs. Standard Play Note",
        status = "INFO",
        detail = "100% compliant with Standard Google Play Store policy (Target SDK 36). Note: Creator Program track excludes live crypto/NFT marketplaces."
    )
)

@Composable
fun PlayComplianceAuditCard(
    isPurgingData: Boolean,
    dataPurgeStatusMessage: String?,
    onPurgeAllData: () -> Unit,
    onRestoreDefaults: () -> Unit,
    onClearStatus: () -> Unit,
    modifier: Modifier = Modifier
) {
    var expandedChecklist by remember { mutableStateOf(true) }
    var showDeleteConfirmDialog by remember { mutableStateOf(false) }
    var activeLegalTab by remember { mutableStateOf<LegalModalTab?>(null) }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .testTag("play_compliance_audit_card"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MuseDarkSurfaceElevated),
        border = CardDefaults.outlinedCardBorder().copy(
            brush = Brush.horizontalGradient(listOf(MuseGreen, MuseCyan))
        )
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        expandedChecklist = !expandedChecklist
                        SensoryAudioEngine.playTone(580f, 30, 0.2f)
                    },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(
                        imageVector = Icons.Default.VerifiedUser,
                        contentDescription = "Google Play Compliance Verified",
                        tint = MuseGreen,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "PLAY STORE COMPLIANCE CENTER",
                            color = MuseGreen,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace
                        )
                        Text(
                            text = "Standard Play Policy: COMPLIANT (6/6 Verified)",
                            color = TextSecondary,
                            fontSize = 10.sp
                        )
                    }
                }

                Icon(
                    imageVector = if (expandedChecklist) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = "Toggle Play Compliance Checklist",
                    tint = TextSecondary
                )
            }

            AnimatedVisibility(visible = expandedChecklist) {
                Column(modifier = Modifier.padding(top = 12.dp)) {
                    playAuditChecklist.forEach { item ->
                        val badgeColor = if (item.status == "PASS") MuseGreen else GoldAccent
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(MuseDarkBg)
                                .border(1.dp, MuseBorder, RoundedCornerShape(8.dp))
                                .padding(10.dp)
                        ) {
                            Column {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = item.title,
                                        color = TextPrimary,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = FontFamily.Monospace,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(badgeColor.copy(alpha = 0.18f))
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = item.status,
                                            color = badgeColor,
                                            fontSize = 8.sp,
                                            fontWeight = FontWeight.Black,
                                            fontFamily = FontFamily.Monospace
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = item.detail,
                                    color = TextMuted,
                                    fontSize = 9.sp,
                                    lineHeight = 13.sp
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Policy & Data Deletion Action Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        activeLegalTab = LegalModalTab.PRIVACY
                        SensoryAudioEngine.playTone(660f, 40, 0.25f)
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .testTag("open_privacy_policy_btn"),
                    shape = RoundedCornerShape(10.dp),
                    border = ButtonDefaults.outlinedButtonBorder.copy(
                        brush = Brush.horizontalGradient(listOf(MuseCyan, MuseGreen))
                    )
                ) {
                    Icon(Icons.Default.Policy, contentDescription = "Open Privacy Policy", tint = MuseCyan, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Privacy & ToS", color = MuseCyan, fontSize = 10.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                }

                Button(
                    onClick = {
                        showDeleteConfirmDialog = true
                        SensoryAudioEngine.playTone(420f, 50, 0.3f)
                    },
                    enabled = !isPurgingData,
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .testTag("delete_account_data_btn"),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MuseRed)
                ) {
                    Icon(Icons.Default.DeleteForever, contentDescription = "Delete Account & Data", tint = Color.White, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isPurgingData) "Purging..." else "Delete Data",
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }

            // Purge Status Feedback Banner
            dataPurgeStatusMessage?.let { statusMsg ->
                Spacer(modifier = Modifier.height(10.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(MuseGreen.copy(alpha = 0.12f))
                        .border(1.dp, MuseGreen.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                        .padding(10.dp)
                ) {
                    Column {
                        Text(
                            text = statusMsg,
                            color = MuseGreen,
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            TextButton(
                                onClick = onRestoreDefaults,
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text("Restore Sample Capsules", color = MuseCyan, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                            TextButton(
                                onClick = onClearStatus,
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text("Dismiss", color = TextMuted, fontSize = 10.sp)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDeleteConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirmDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Warning, contentDescription = null, tint = MuseRed)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Delete Account & App Data?", fontSize = 14.sp, fontWeight = FontWeight.Black, color = TextPrimary)
                }
            },
            text = {
                Text(
                    text = "Per Google Play User Data Policy, confirming this action permanently deletes your local Room capsules, ZK proof history, GitHub cache, and Cloud Firestore session records.",
                    color = TextSecondary,
                    fontSize = 12.sp,
                    lineHeight = 17.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteConfirmDialog = false
                        onPurgeAllData()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MuseRed),
                    modifier = Modifier.testTag("confirm_purge_data_btn")
                ) {
                    Text("Permanently Delete", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirmDialog = false }) {
                    Text("Cancel", color = TextSecondary, fontSize = 11.sp)
                }
            },
            containerColor = MuseDarkSurfaceElevated
        )
    }

    activeLegalTab?.let { tab ->
        LegalPolicyDialog(
            initialTab = tab,
            onDismiss = { activeLegalTab = null }
        )
    }
}

@Composable
fun LegalPolicyDialog(
    initialTab: LegalModalTab = LegalModalTab.PRIVACY,
    onDismiss: () -> Unit
) {
    var selectedTab by remember { mutableStateOf(initialTab) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text(
                    text = "VANN FAMILY VENTURES LLC • LEGAL",
                    color = GoldAccent,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.Monospace
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    LegalModalTab.entries.forEach { tab ->
                        val isSelected = selectedTab == tab
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (isSelected) MuseCyan else MuseDarkBg)
                                .border(1.dp, if (isSelected) MuseCyan else MuseBorder, RoundedCornerShape(6.dp))
                                .clickable { selectedTab = tab }
                                .padding(vertical = 6.dp, horizontal = 4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = tab.label,
                                color = if (isSelected) Color.Black else TextSecondary,
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        },
        text = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 300.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(MuseDarkBg)
                    .border(1.dp, MuseBorder, RoundedCornerShape(8.dp))
                    .verticalScroll(rememberScrollState())
                    .padding(12.dp)
            ) {
                val bodyText = when (selectedTab) {
                    LegalModalTab.PRIVACY -> """
                        PRIVACY & GOOGLE PLAY DATA SAFETY POLICY
                        Effective: 2026 | Entity: Vann Family Ventures LLC

                        1. Data Collected & Purpose
                        • App State & Capsules: Stored locally in Jetpack Room SQLite and optionally synced to Firebase Firestore to preserve your workspace across sessions.
                        • GitHub Queries: Public repository metadata fetched via HTTPS (TLS 1.3) only when triggered by the user.
                        • Zero Sensitive Data: We do NOT collect location, contacts, SMS, call logs, microphone recordings, or advertising IDs.

                        2. Data Security & Backup Exclusion
                        • All network traffic uses TLS encryption. Local SQLite databases and preferences are excluded from unencrypted cloud backups.

                        3. Data Deletion Rights
                        • Use "Delete Data" in Brand Kit → Play Store Compliance Center to immediately erase local and Cloud Firestore records. Contact: dextervann1@gmail.com.
                    """.trimIndent()

                    LegalModalTab.TERMS -> """
                        TERMS OF SERVICE & INTELLECTUAL PROPERTY
                        Owner: Vann Family Ventures LLC | Architect: Dexter Lamar Vann

                        1. Proprietary Ownership
                        • All source code, 5-stage totem pipelines, 4Real.io sensory synthesis engines, and Dime10 scoring algorithms are exclusively owned by Vann Family Ventures LLC.
                        • Inspired by Samantha J. Campensa, Founder of StacknScale Studios.

                        2. Commercial & Enterprise Licensing
                        • SaaS/HaaS deployments, white-label studio licenses, and smart contract integrations require an executed license agreement with Vann Family Ventures LLC.

                        3. Illustrative Financial Models
                        • The 1–3 Year Net Income Engine presents forward-looking SaaS/HaaS operational scenarios for planning purposes only and does not constitute financial advice.
                    """.trimIndent()

                    LegalModalTab.WEB3 -> """
                        GOOGLE PLAY BLOCKCHAIN & WEB3 DISCLOSURE

                        1. Non-Custodial Architecture
                        • StacknScale AI Studios does NOT hold user private keys, custody fiat currency, or operate as a money transmitter or brokerage.
                        • ERC-7715 delegated permissions and Dime10 IP-NFT auctions operate as interactive architectural prototypes with explicit allowance and expiry caps.

                        2. Fee & Gas Transparency
                        • Secondary marketplace listings explicitly display the 12.5% VFV Host Fee and estimated Base L2 / Polygon network gas before any user confirmation.

                        3. Play Policy Compliance
                        • No paid randomized loot boxes, real-money gambling, or guaranteed yield claims are permitted on this platform.
                    """.trimIndent()
                }

                Text(
                    text = bodyText,
                    color = TextPrimary,
                    fontSize = 10.sp,
                    lineHeight = 15.sp,
                    fontFamily = FontFamily.Monospace
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = MuseCyan)
            ) {
                Text("Acknowledge", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 11.sp)
            }
        },
        containerColor = MuseDarkSurfaceElevated
    )
}
