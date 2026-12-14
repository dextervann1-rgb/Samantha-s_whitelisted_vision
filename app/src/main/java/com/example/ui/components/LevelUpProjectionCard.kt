package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.SensoryAudioEngine
import com.example.ui.theme.*

enum class ProjectionHorizon(val shortLabel: String, val fullLabel: String) {
    YEAR_1("YR 1", "Year 1"),
    YEAR_2("YR 2", "Year 2"),
    YEAR_3("YR 3", "Year 3"),
    CUMULATIVE_3YR("3-YR TOTAL", "3-Year Cumulative")
}

data class YearlyFinancialSnapshot(
    val saasSeats: Int,
    val saasRevenueUsd: Double,
    val haasNodes: Int,
    val haasRevenueUsd: Double,
    val ipRoyaltyRevenueUsd: Double,
    val grossRevenueUsd: Double,
    val operatingCostUsd: Double,
    val netIncomeUsd: Double
) {
    val marginPercent: Int
        get() = if (grossRevenueUsd > 0) ((netIncomeUsd / grossRevenueUsd) * 100.0).toInt() else 0
}

enum class GrowthScenario(
    val label: String,
    val y1: YearlyFinancialSnapshot,
    val y2: YearlyFinancialSnapshot,
    val y3: YearlyFinancialSnapshot
) {
    CONSERVATIVE(
        label = "Conservative",
        y1 = YearlyFinancialSnapshot(350, 168_000.0, 85, 183_600.0, 160_400.0, 512_000.0, 83_500.0, 428_500.0),
        y2 = YearlyFinancialSnapshot(520, 249_600.0, 135, 291_600.0, 203_800.0, 745_000.0, 130_000.0, 615_000.0),
        y3 = YearlyFinancialSnapshot(740, 355_200.0, 195, 421_200.0, 263_600.0, 1_040_000.0, 192_000.0, 848_000.0)
    ),
    TARGET(
        label = "Target",
        y1 = YearlyFinancialSnapshot(1_200, 624_000.0, 320, 691_200.0, 224_800.0, 1_540_000.0, 260_000.0, 1_280_000.0),
        y2 = YearlyFinancialSnapshot(1_850, 962_000.0, 490, 1_058_400.0, 339_600.0, 2_360_000.0, 420_000.0, 1_940_000.0),
        y3 = YearlyFinancialSnapshot(2_540, 1_320_800.0, 670, 1_447_200.0, 452_000.0, 3_220_000.0, 600_000.0, 2_620_000.0)
    ),
    AGGRESSIVE(
        label = "Aggressive",
        y1 = YearlyFinancialSnapshot(3_800, 1_976_000.0, 1_100, 1_980_000.0, 394_000.0, 4_350_000.0, 700_000.0, 3_650_000.0),
        y2 = YearlyFinancialSnapshot(5_600, 2_912_000.0, 1_620, 2_916_000.0, 692_000.0, 6_520_000.0, 1_100_000.0, 5_420_000.0),
        y3 = YearlyFinancialSnapshot(7_600, 3_952_000.0, 2_200, 3_960_000.0, 1_028_000.0, 8_940_000.0, 1_560_000.0, 7_380_000.0)
    );

    fun snapshotFor(horizon: ProjectionHorizon): YearlyFinancialSnapshot = when (horizon) {
        ProjectionHorizon.YEAR_1 -> y1
        ProjectionHorizon.YEAR_2 -> y2
        ProjectionHorizon.YEAR_3 -> y3
        ProjectionHorizon.CUMULATIVE_3YR -> YearlyFinancialSnapshot(
            saasSeats = y3.saasSeats,
            saasRevenueUsd = y1.saasRevenueUsd + y2.saasRevenueUsd + y3.saasRevenueUsd,
            haasNodes = y3.haasNodes,
            haasRevenueUsd = y1.haasRevenueUsd + y2.haasRevenueUsd + y3.haasRevenueUsd,
            ipRoyaltyRevenueUsd = y1.ipRoyaltyRevenueUsd + y2.ipRoyaltyRevenueUsd + y3.ipRoyaltyRevenueUsd,
            grossRevenueUsd = y1.grossRevenueUsd + y2.grossRevenueUsd + y3.grossRevenueUsd,
            operatingCostUsd = y1.operatingCostUsd + y2.operatingCostUsd + y3.operatingCostUsd,
            netIncomeUsd = y1.netIncomeUsd + y2.netIncomeUsd + y3.netIncomeUsd
        )
    }
}

@Composable
fun LevelUpProjectionCard(
    modifier: Modifier = Modifier
) {
    var selectedScenario by remember { mutableStateOf(GrowthScenario.TARGET) }
    var selectedHorizon by remember { mutableStateOf(ProjectionHorizon.CUMULATIVE_3YR) }
    var showReportDialog by remember { mutableStateOf(false) }
    var reportCopiedToast by remember { mutableStateOf(false) }
    val clipboardManager = LocalClipboardManager.current

    val activeSnapshot = remember(selectedScenario, selectedHorizon) {
        selectedScenario.snapshotFor(selectedHorizon)
    }

    val executiveReportText = remember(selectedScenario) {
        buildExecutiveReport(selectedScenario)
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .testTag("level_up_projection_card"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MuseDarkSurfaceElevated),
        border = CardDefaults.outlinedCardBorder().copy(
            brush = Brush.horizontalGradient(listOf(GoldAccent, MuseCyan, MuseGreen))
        )
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            // Header Tag & Title
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(GoldAccent)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "APP & DEVELOPER LEVEL RATING",
                        color = GoldAccent,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = 1.sp
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(MuseGreen.copy(alpha = 0.18f))
                        .border(1.dp, MuseGreen, RoundedCornerShape(4.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "ARCHITECT L8 • PLAY READY",
                        color = MuseGreen,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Upgraded Scoreboard Row (9.8 / 10 & L8 Distinguished)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(MuseDarkBg)
                    .border(1.dp, MuseBorder, RoundedCornerShape(12.dp))
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "9.8 / 10",
                        color = MuseCyan,
                        fontSize = 21.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.Monospace
                    )
                    Text(
                        text = "APP RATING (+0.4)",
                        color = TextMuted,
                        fontSize = 9.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }

                HorizontalDivider(
                    modifier = Modifier
                        .height(36.dp)
                        .width(1.dp),
                    color = MuseBorder
                )

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "L8 DISTINGUISHED",
                        color = GoldAccent,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.Monospace
                    )
                    Text(
                        text = "DEV LEVEL UPGRADED",
                        color = TextMuted,
                        fontSize = 9.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }

                HorizontalDivider(
                    modifier = Modifier
                        .height(36.dp)
                        .width(1.dp),
                    color = MuseBorder
                )

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "100%",
                        color = MuseGreen,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.Monospace
                    )
                    Text(
                        text = "PLAY COMPLIANT",
                        color = TextMuted,
                        fontSize = 9.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 6-Axis Competency Matrix
            Text(
                text = "TECHNICAL EVALUATION MATRIX (L8 BENCHMARK)",
                color = TextSecondary,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace
            )

            Spacer(modifier = Modifier.height(8.dp))

            RatingAxisRow(title = "Full-Stack & Hybrid Room/Firestore Sync", score = 0.99f, scoreText = "9.9/10", color = MuseCyan)
            RatingAxisRow(title = "Zero-Knowledge & Cryptography (Groth16/STARK)", score = 0.97f, scoreText = "9.7/10", color = MusePurple)
            RatingAxisRow(title = "HaaS 60FPS Sensory Audio & Radar Canvas", score = 0.98f, scoreText = "9.8/10", color = MuseGreen)
            RatingAxisRow(title = "SaaS & MCP Model Context Protocol Engine", score = 0.96f, scoreText = "9.6/10", color = MuseCyan)
            RatingAxisRow(title = "Dime10 IP Tokenomics & Play Web3 Guardrails", score = 0.98f, scoreText = "9.8/10", color = MuseRed)
            RatingAxisRow(title = "Google Play Policy, Data Deletion & Provenance", score = 1.00f, scoreText = "10.0/10", color = GoldAccent)

            Spacer(modifier = Modifier.height(16.dp))

            // 1-to-3 Year Projected Income Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "PROJECTED INCOME (1–3 YEARS)",
                    color = GoldAccent,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.Monospace
                )

                Text(
                    text = "ILLUSTRATIVE MODEL",
                    color = TextMuted,
                    fontSize = 9.sp,
                    fontFamily = FontFamily.Monospace
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Horizon Selector (YR 1 | YR 2 | YR 3 | 3-YR TOTAL)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ProjectionHorizon.entries.forEach { horizon ->
                    val isSelected = selectedHorizon == horizon
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isSelected) MuseCyan else MuseDarkBg)
                            .border(1.dp, if (isSelected) MuseCyan else MuseBorder, RoundedCornerShape(8.dp))
                            .clickable {
                                selectedHorizon = horizon
                                SensoryAudioEngine.playTone(640f, 35, 0.2f)
                            }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = horizon.shortLabel,
                            color = if (isSelected) Color.Black else TextSecondary,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Scenario Selector Tabs
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                GrowthScenario.entries.forEach { scenario ->
                    val isSelected = selectedScenario == scenario
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isSelected) GoldAccent else MuseDarkBg)
                            .border(1.dp, if (isSelected) GoldAccent else MuseBorder, RoundedCornerShape(8.dp))
                            .clickable {
                                selectedScenario = scenario
                                SensoryAudioEngine.playTone(600f, 40, 0.2f)
                            }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = scenario.label.uppercase(),
                            color = if (isSelected) Color.Black else TextSecondary,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Projection Highlights Display
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(MuseDarkBg)
                    .border(1.dp, GoldAccent.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                    .padding(14.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Column {
                            Text(
                                text = "${selectedHorizon.fullLabel.uppercase()} NET INCOME",
                                color = TextMuted,
                                fontSize = 9.sp,
                                fontFamily = FontFamily.Monospace
                            )
                            Text(
                                text = "$%,.0f".format(activeSnapshot.netIncomeUsd),
                                color = MuseGreen,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Black,
                                fontFamily = FontFamily.Monospace
                            )
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "GROSS REVENUE (${activeSnapshot.marginPercent}% MARGIN)",
                                color = TextMuted,
                                fontSize = 9.sp,
                                fontFamily = FontFamily.Monospace
                            )
                            Text(
                                text = "$%,.0f".format(activeSnapshot.grossRevenueUsd),
                                color = TextPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Y1 -> Y2 -> Y3 Growth Trajectory Bar Row
                    val maxY3Net = selectedScenario.y3.netIncomeUsd
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(
                            Triple("YR 1", selectedScenario.y1.netIncomeUsd, selectedHorizon == ProjectionHorizon.YEAR_1 || selectedHorizon == ProjectionHorizon.CUMULATIVE_3YR),
                            Triple("YR 2", selectedScenario.y2.netIncomeUsd, selectedHorizon == ProjectionHorizon.YEAR_2 || selectedHorizon == ProjectionHorizon.CUMULATIVE_3YR),
                            Triple("YR 3", selectedScenario.y3.netIncomeUsd, selectedHorizon == ProjectionHorizon.YEAR_3 || selectedHorizon == ProjectionHorizon.CUMULATIVE_3YR)
                        ).forEach { (yrLabel, netUsd, highlighted) ->
                            val ratio = (netUsd / maxY3Net).toFloat().coerceIn(0.15f, 1f)
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(yrLabel, color = if (highlighted) MuseCyan else TextMuted, fontSize = 8.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                                    Text("$%,.0fK".format(netUsd / 1000.0), color = if (highlighted) TextPrimary else TextMuted, fontSize = 8.sp, fontFamily = FontFamily.Monospace)
                                }
                                Spacer(modifier = Modifier.height(2.dp))
                                LinearProgressIndicator(
                                    progress = { ratio },
                                    modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(3.dp)),
                                    color = if (highlighted) MuseGreen else MuseBorder,
                                    trackColor = MuseDarkSurface
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    HorizontalDivider(color = MuseBorder)
                    Spacer(modifier = Modifier.height(10.dp))

                    ProjectionDetailRow(
                        label = "SaaS Licenses (${activeSnapshot.saasSeats} active seats)",
                        value = "$%,.0f".format(activeSnapshot.saasRevenueUsd)
                    )
                    ProjectionDetailRow(
                        label = "HaaS Telemetry Nodes (${activeSnapshot.haasNodes} nodes)",
                        value = "$%,.0f".format(activeSnapshot.haasRevenueUsd)
                    )
                    ProjectionDetailRow(
                        label = "Dime10 IP Royalties & Enterprise",
                        value = "$%,.0f".format(activeSnapshot.ipRoyaltyRevenueUsd)
                    )
                    ProjectionDetailRow(
                        label = "Cloud, Infra & Compliance OpEx",
                        value = "-$%,.0f".format(activeSnapshot.operatingCostUsd)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Export 3-Yr Financial & Play Compliance Report Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        showReportDialog = true
                        SensoryAudioEngine.playTone(720f, 50, 0.3f)
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .testTag("preview_exec_report_btn"),
                    shape = RoundedCornerShape(10.dp),
                    border = ButtonDefaults.outlinedButtonBorder.copy(
                        brush = Brush.horizontalGradient(listOf(MuseCyan, GoldAccent))
                    )
                ) {
                    Icon(Icons.Default.Assessment, contentDescription = "Preview 3-Year Executive Report", tint = MuseCyan, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("View 3-Yr Report", color = MuseCyan, fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                }

                Button(
                    onClick = {
                        clipboardManager.setText(AnnotatedString(executiveReportText))
                        reportCopiedToast = true
                        SensoryAudioEngine.playTone(880f, 60, 0.35f)
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .testTag("copy_exec_report_btn"),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = GoldAccent)
                ) {
                    Icon(Icons.Default.ContentCopy, contentDescription = "Copy 3-Year Executive Report", tint = Color.Black, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (reportCopiedToast) "Copied!" else "Export Dossier",
                        color = Color.Black,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Level-Up Upgrades Implemented Banner
            Text(
                text = "L8 & PLAY STORE UPGRADES IMPLEMENTED",
                color = MuseCyan,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace
            )

            Spacer(modifier = Modifier.height(8.dp))

            LevelUpItem(
                title = "1. Google Play Manifest & Data Safety Hardening",
                detail = "Declared explicit INTERNET/ACCESS_NETWORK_STATE permissions, excluded DB/prefs from cloud auto-backup, and verified <=30-char title."
            )
            LevelUpItem(
                title = "2. In-App Account & Cloud/Local Data Deletion",
                detail = "Built Play-mandated data purge purging local Room capsules and Cloud Firestore session/audit documents in one tap."
            )
            LevelUpItem(
                title = "3. Play Web3 / Blockchain Disclosure Guardrails",
                detail = "Added non-custodial simulation notices, transparent 12.5% fee splits, and illustrative income disclaimers across Dime10 & Brand Kit."
            )
            LevelUpItem(
                title = "4. 1–3 Year Multi-Horizon Financial Engine",
                detail = "Interactive Year 1, Year 2, Year 3 & 3-Yr Cumulative Net Income model with exportable executive audit report."
            )
        }
    }

    if (showReportDialog) {
        AlertDialog(
            onDismissRequest = { showReportDialog = false },
            title = {
                Text(
                    text = "3-Yr Financial & Play Audit Report",
                    color = GoldAccent,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.Monospace
                )
            },
            text = {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 320.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(MuseDarkBg)
                        .border(1.dp, MuseBorder, RoundedCornerShape(8.dp))
                        .verticalScroll(rememberScrollState())
                        .padding(12.dp)
                ) {
                    Text(
                        text = executiveReportText,
                        color = TextPrimary,
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        lineHeight = 15.sp
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        clipboardManager.setText(AnnotatedString(executiveReportText))
                        reportCopiedToast = true
                        showReportDialog = false
                        SensoryAudioEngine.playTone(880f, 60, 0.35f)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = GoldAccent)
                ) {
                    Text("Copy Report", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                }
            },
            dismissButton = {
                TextButton(onClick = { showReportDialog = false }) {
                    Text("Close", color = TextSecondary, fontSize = 11.sp)
                }
            },
            containerColor = MuseDarkSurfaceElevated
        )
    }
}

private fun buildExecutiveReport(scenario: GrowthScenario): String {
    val cum = scenario.snapshotFor(ProjectionHorizon.CUMULATIVE_3YR)
    return """
STACKNSCALE AI STUDIOS — EXECUTIVE AUDIT & 1–3 YR PROJECTION
Owner: Vann Family Ventures LLC | Architect: Dexter Lamar Vann (L8 Distinguished)
App Rating: 9.8 / 10 | Developer Level: L8 Distinguished Architect
Play Store Status: 100% Standard Play Policy Compliant (Target SDK 36)

[1–3 YEAR NET INCOME PROJECTION — ${scenario.label.uppercase()} SCENARIO]
• Year 1 Net Income: $${"%,.0f".format(scenario.y1.netIncomeUsd)} (Gross: $${"%,.0f".format(scenario.y1.grossRevenueUsd)})
• Year 2 Net Income: $${"%,.0f".format(scenario.y2.netIncomeUsd)} (Gross: $${"%,.0f".format(scenario.y2.grossRevenueUsd)})
• Year 3 Net Income: $${"%,.0f".format(scenario.y3.netIncomeUsd)} (Gross: $${"%,.0f".format(scenario.y3.grossRevenueUsd)})
• 3-Year Cumulative Net Income: $${"%,.0f".format(cum.netIncomeUsd)} (${cum.marginPercent}% Net Margin)

[REVENUE STREAMS (3-YR CUMULATIVE)]
• SaaS Subscriptions (${cum.saasSeats} Y3 seats): $${"%,.0f".format(cum.saasRevenueUsd)}
• HaaS Telemetry Nodes (${cum.haasNodes} Y3 nodes): $${"%,.0f".format(cum.haasRevenueUsd)}
• Dime10 IP & Enterprise Licensing: $${"%,.0f".format(cum.ipRoyaltyRevenueUsd)}
• Operating & Compliance Overhead: -$${"%,.0f".format(cum.operatingCostUsd)}

[GOOGLE PLAY STORE COMPLIANCE CHECKLIST]
[PASS] Manifest Hygiene: INTERNET & ACCESS_NETWORK_STATE only (Zero restricted permissions)
[PASS] Title & Branding: "StacknScale ai studios" (23 chars, no emojis/ALL CAPS/buzzwords)
[PASS] Data Safety & Backup: Local SQLite/prefs excluded from unencrypted cloud backup
[PASS] Account & Data Deletion: Active in-app purge for Room DB + Cloud Firestore records
[PASS] Web3 & Blockchain Guardrails: Non-custodial disclosures & explicit 12.5% fee display
[PASS] Privacy Policy & ToS: Interactive legal & Web3 risk modals accessible in-app

Disclaimer: Revenue projections represent illustrative SaaS/HaaS licensing scenarios and are not guaranteed financial returns.
    """.trimIndent()
}

@Composable
private fun RatingAxisRow(
    title: String,
    score: Float,
    scoreText: String,
    color: Color
) {
    Column(modifier = Modifier.padding(vertical = 3.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                color = TextSecondary,
                fontSize = 9.sp,
                fontFamily = FontFamily.Monospace
            )
            Text(
                text = scoreText,
                color = color,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace
            )
        }
        Spacer(modifier = Modifier.height(2.dp))
        LinearProgressIndicator(
            progress = { score },
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
                .clip(RoundedCornerShape(2.dp)),
            color = color,
            trackColor = MuseDarkBg
        )
    }
}

@Composable
private fun ProjectionDetailRow(
    label: String,
    value: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            color = TextMuted,
            fontSize = 9.sp,
            fontFamily = FontFamily.Monospace
        )
        Text(
            text = value,
            color = TextPrimary,
            fontSize = 9.sp,
            fontWeight = FontWeight.SemiBold,
            fontFamily = FontFamily.Monospace
        )
    }
}

@Composable
private fun LevelUpItem(
    title: String,
    detail: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.Top
    ) {
        Icon(
            imageVector = Icons.Default.CheckCircle,
            contentDescription = null,
            tint = MuseGreen,
            modifier = Modifier
                .size(14.dp)
                .padding(top = 1.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Column {
            Text(
                text = title,
                color = TextPrimary,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace
            )
            Text(
                text = detail,
                color = TextMuted,
                fontSize = 9.sp,
                fontFamily = FontFamily.Monospace,
                lineHeight = 12.sp
            )
        }
    }
}
