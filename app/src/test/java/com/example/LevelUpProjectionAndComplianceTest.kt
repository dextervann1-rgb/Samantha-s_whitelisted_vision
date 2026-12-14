package com.example

import com.example.data.model.zk.ProjectAppraisalReport
import com.example.data.repository.ZkProofEngine
import com.example.ui.components.GrowthScenario
import com.example.ui.components.ProjectionHorizon
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LevelUpProjectionAndComplianceTest {

    @Test
    fun `financial projections balance across all horizons and scenarios`() {
        GrowthScenario.entries.forEach { scenario ->
            listOf(scenario.y1, scenario.y2, scenario.y3, scenario.snapshotFor(ProjectionHorizon.CUMULATIVE_3YR))
                .forEach { snap ->
                    val sumStreams = snap.saasRevenueUsd + snap.haasRevenueUsd + snap.ipRoyaltyRevenueUsd
                    assertEquals(snap.grossRevenueUsd, sumStreams, 0.01)
                    assertEquals(snap.netIncomeUsd, snap.grossRevenueUsd - snap.operatingCostUsd, 0.01)
                }
        }
    }

    @Test
    fun `cumulative 3 year net income matches plan targets`() {
        assertEquals(1_891_500.0, GrowthScenario.CONSERVATIVE.snapshotFor(ProjectionHorizon.CUMULATIVE_3YR).netIncomeUsd, 0.01)
        assertEquals(5_840_000.0, GrowthScenario.TARGET.snapshotFor(ProjectionHorizon.CUMULATIVE_3YR).netIncomeUsd, 0.01)
        assertEquals(16_450_000.0, GrowthScenario.AGGRESSIVE.snapshotFor(ProjectionHorizon.CUMULATIVE_3YR).netIncomeUsd, 0.01)
    }

    @Test
    fun `appraisal report reflects L8 distinguished level and 9_8 rating`() {
        val report = ProjectAppraisalReport()
        assertEquals(9.8, report.systemRating, 0.001)
        assertTrue(report.developerLevel.contains("L8"))
        assertTrue(ZkProofEngine.compliancePolicies.any { it.complianceTag == "PLAY_BLOCKCHAIN_POLICY_COMPLIANT" })
        assertTrue(ZkProofEngine.compliancePolicies.any { it.complianceTag == "PLAY_STORE_DATA_SAFETY_VERIFIED" })
    }
}
