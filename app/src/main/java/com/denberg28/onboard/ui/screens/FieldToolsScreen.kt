package com.denberg28.onboard.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.denberg28.onboard.domain.AirframeConfig
import com.denberg28.onboard.domain.BatteryChemistry
import com.denberg28.onboard.domain.BuildSizer
import com.denberg28.onboard.domain.BuildSizingVerdict
import com.denberg28.onboard.domain.CaapComplianceStatus
import com.denberg28.onboard.domain.MissionProfile
import com.denberg28.onboard.domain.OperationIntent
import com.denberg28.onboard.domain.PowerHeadroomStatus
import com.denberg28.onboard.domain.SafetyCalculators
import com.denberg28.onboard.model.FieldChecklist
import com.denberg28.onboard.ui.OnboardUiState
import com.denberg28.onboard.ui.components.StatusPill
import com.denberg28.onboard.ui.components.subtleBorder
import com.denberg28.onboard.ui.theme.OnboardColors
import com.denberg28.onboard.ui.theme.OnboardSpacing

// UI — Minimalist Bench & Field Tools screen
// Clean 4-tab utility layout (Gates · Battery · Power · Sizer) for instant bench/field use.
@Composable
fun FieldToolsScreen(
    checklists: List<FieldChecklist>,
    state: OnboardUiState,
    onToggleChecklistItem: (String, String) -> Unit,
    onResetChecklist: (String) -> Unit,
    onSelectChemistry: (BatteryChemistry) -> Unit,
    onSelectCellCount: (Int) -> Unit,
    onCapacityChange: (String) -> Unit,
    onCRatingChange: (String) -> Unit,
    onDrawChange: (String) -> Unit,
    onSelectAirframe: (AirframeConfig) -> Unit,
    onSelectMission: (MissionProfile) -> Unit,
    onSelectOperation: (OperationIntent) -> Unit,
    onAirframeGramsChange: (String) -> Unit,
    onBatteryGramsChange: (String) -> Unit,
    onPayloadGramsChange: (String) -> Unit,
    onThrustPerMotorChange: (String) -> Unit
) {
    var activeToolTab by rememberSaveable { mutableIntStateOf(0) }
    val toolTabs = listOf("Gates", "Battery", "Power", "Sizer")

    Column(modifier = Modifier.fillMaxSize()) {
        Text(
            text = "Tools",
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.padding(
                start = OnboardSpacing.ScreenHorizontalPadding,
                end = OnboardSpacing.ScreenHorizontalPadding,
                top = OnboardSpacing.ScreenVerticalPadding,
                bottom = 6.dp
            )
        )

        TabRow(selectedTabIndex = activeToolTab) {
            toolTabs.forEachIndexed { index, label ->
                Tab(
                    selected = activeToolTab == index,
                    onClick = { activeToolTab = index },
                    text = { Text(label) }
                )
            }
        }

        when (activeToolTab) {
            0 -> GatesToolPane(
                checklists = checklists,
                checkedMap = state.progress.fieldChecklistChecked,
                onToggleItem = onToggleChecklistItem,
                onReset = onResetChecklist
            )
            1 -> BatteryToolPane(
                selectedChemistry = state.selectedChemistry,
                selectedCellCount = state.selectedCellCount,
                onSelectChemistry = onSelectChemistry,
                onSelectCellCount = onSelectCellCount
            )
            2 -> PowerToolPane(
                capacityInput = state.capacityMahInput,
                cRatingInput = state.cRatingInput,
                drawInput = state.estimatedDrawAmpsInput,
                onCapacityChange = onCapacityChange,
                onCRatingChange = onCRatingChange,
                onDrawChange = onDrawChange
            )
            3 -> BuildSizerToolPane(
                airframe = state.sizerAirframe,
                mission = state.sizerMission,
                operation = state.sizerOperation,
                airframeInput = state.sizerAirframeGramsInput,
                batteryInput = state.sizerBatteryGramsInput,
                payloadInput = state.sizerPayloadGramsInput,
                thrustPerMotorInput = state.sizerThrustPerMotorGramsInput,
                onSelectAirframe = onSelectAirframe,
                onSelectMission = onSelectMission,
                onSelectOperation = onSelectOperation,
                onAirframeChange = onAirframeGramsChange,
                onBatteryChange = onBatteryGramsChange,
                onPayloadChange = onPayloadGramsChange,
                onThrustChange = onThrustPerMotorChange
            )
        }
    }
}

@Composable
private fun GatesToolPane(
    checklists: List<FieldChecklist>,
    checkedMap: Map<String, Set<String>>,
    onToggleItem: (String, String) -> Unit,
    onReset: (String) -> Unit
) {
    var selectedGateIdx by rememberSaveable { mutableIntStateOf(0) }
    val activeChecklist = checklists.getOrNull(selectedGateIdx) ?: return
    val checkedIds = checkedMap[activeChecklist.id].orEmpty()
    val allDone = activeChecklist.items.isNotEmpty() && activeChecklist.items.all { it.id in checkedIds }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(OnboardSpacing.ScreenHorizontalPadding),
        verticalArrangement = Arrangement.spacedBy(OnboardSpacing.ItemGap)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    checklists.forEachIndexed { idx, _ ->
                        val shortLabel = if (idx == 0) "Bench" else "Pre-Flight"
                        FilterChip(
                            selected = selectedGateIdx == idx,
                            onClick = { selectedGateIdx = idx },
                            label = { Text(shortLabel) }
                        )
                    }
                }
                TextButton(onClick = { onReset(activeChecklist.id) }) {
                    Text("Reset")
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = activeChecklist.title, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                Text(
                    text = if (allDone) "Ready" else "${checkedIds.size}/${activeChecklist.items.size}",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (allDone) OnboardColors.VerifiedEmerald else MaterialTheme.colorScheme.primary
                )
            }
        }

        items(activeChecklist.items, key = { it.id }) { item ->
            val checked = item.id in checkedIds
            OutlinedCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onToggleItem(activeChecklist.id, item.id) },
                shape = RoundedCornerShape(OnboardSpacing.CardCornerRadius),
                border = subtleBorder()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Checkbox(
                        checked = checked,
                        onCheckedChange = { onToggleItem(activeChecklist.id, item.id) }
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(text = item.text, style = MaterialTheme.typography.bodyMedium)
                        Text(
                            text = item.verificationHint,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BatteryToolPane(
    selectedChemistry: BatteryChemistry,
    selectedCellCount: Int,
    onSelectChemistry: (BatteryChemistry) -> Unit,
    onSelectCellCount: (Int) -> Unit
) {
    val ref = SafetyCalculators.calculatePackVoltages(selectedChemistry, selectedCellCount)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(OnboardSpacing.ScreenHorizontalPadding),
        verticalArrangement = Arrangement.spacedBy(OnboardSpacing.SectionGap)
    ) {
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(BatteryChemistry.entries) { chem ->
                    FilterChip(
                        selected = selectedChemistry == chem,
                        onClick = { onSelectChemistry(chem) },
                        label = { Text(chem.displayName) }
                    )
                }
            }
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items((SafetyCalculators.MIN_CELL_COUNT..SafetyCalculators.MAX_CELL_COUNT).toList()) { cells ->
                    FilterChip(
                        selected = selectedCellCount == cells,
                        onClick = { onSelectCellCount(cells) },
                        label = { Text("${cells}S") }
                    )
                }
            }
        }

        if (ref != null) {
            item {
                OutlinedCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(OnboardSpacing.CardCornerRadius),
                    border = subtleBorder()
                ) {
                    Column(
                        modifier = Modifier.padding(OnboardSpacing.CardInnerPadding),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        VoltageMetricRow("Full Max", "${ref.fullChargeV} V", "${ref.chemistry.fullChargeCellV} V/cell")
                        HorizontalDivider()
                        VoltageMetricRow("Storage", "${ref.storageV} V", "${ref.chemistry.storageCellV} V/cell")
                        HorizontalDivider()
                        VoltageMetricRow("Nominal", "${ref.nominalV} V", "${ref.chemistry.nominalCellV} V/cell")
                        HorizontalDivider()
                        VoltageMetricRow("Land Now", "${ref.landNowV} V", "${ref.chemistry.landNowCellV} V/cell")
                        HorizontalDivider()
                        VoltageMetricRow("Min Floor", "${ref.damageFloorV} V", "${ref.chemistry.damageFloorCellV} V/cell")
                    }
                }
            }

            item {
                Text(
                    text = ref.chemistry.safetyNote,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun VoltageMetricRow(label: String, packValue: String, cellValue: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(text = cellValue, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(text = packValue, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
        }
    }
}

@Composable
private fun PowerToolPane(
    capacityInput: String,
    cRatingInput: String,
    drawInput: String,
    onCapacityChange: (String) -> Unit,
    onCRatingChange: (String) -> Unit,
    onDrawChange: (String) -> Unit
) {
    val dark = isSystemInDarkTheme()
    val cap = capacityInput.toIntOrNull()
    val cRate = cRatingInput.toIntOrNull()
    val draw = drawInput.toDoubleOrNull()
    val estimate = if (cap != null && cRate != null && draw != null) {
        SafetyCalculators.calculatePowerBudget(cap, cRate, draw)
    } else {
        null
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(OnboardSpacing.ScreenHorizontalPadding),
        verticalArrangement = Arrangement.spacedBy(OnboardSpacing.SectionGap)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = capacityInput,
                    onValueChange = onCapacityChange,
                    label = { Text("mAh") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = cRatingInput,
                    onValueChange = onCRatingChange,
                    label = { Text("C") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = drawInput,
                    onValueChange = onDrawChange,
                    label = { Text("Amps") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f)
                )
            }
        }

        if (estimate == null) {
            item {
                Text(
                    text = "Valid bounds: 100–30000 mAh · 1–200 C · 0.1–500 A",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error
                )
            }
        } else {
            item {
                val statusColor = when (estimate.status) {
                    PowerHeadroomStatus.SAFE -> if (dark) OnboardColors.VerifiedEmeraldDark else OnboardColors.VerifiedEmerald
                    PowerHeadroomStatus.CAUTION -> if (dark) OnboardColors.CautionAmberDark else OnboardColors.CautionAmber
                    PowerHeadroomStatus.OVERLOAD -> if (dark) OnboardColors.SafetyCriticalDark else OnboardColors.SafetyCritical
                }

                OutlinedCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(OnboardSpacing.CardCornerRadius),
                    border = subtleBorder()
                ) {
                    Column(
                        modifier = Modifier.padding(OnboardSpacing.CardInnerPadding),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = estimate.status.label,
                            style = MaterialTheme.typography.titleMedium,
                            color = statusColor
                        )
                        HorizontalDivider()
                        MetricRow("Safe Continuous (80%)", "${estimate.safeContinuousAmps} A")
                        MetricRow("Label Max", "${estimate.theoreticalMaxAmps} A")
                        MetricRow("Load Utilization", "${estimate.utilizationPercent}%")
                        MetricRow("Est. Time (20% reserve)", "~${estimate.estimatedMinutesAt80PercentUsable} min")
                    }
                }
            }

            item {
                Text(
                    text = estimate.guidance,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

// UI — Drone Build Sizer, MTOW & CAAP PCAR Part 11 Compliance Estimator
@Composable
private fun BuildSizerToolPane(
    airframe: AirframeConfig,
    mission: MissionProfile,
    operation: OperationIntent,
    airframeInput: String,
    batteryInput: String,
    payloadInput: String,
    thrustPerMotorInput: String,
    onSelectAirframe: (AirframeConfig) -> Unit,
    onSelectMission: (MissionProfile) -> Unit,
    onSelectOperation: (OperationIntent) -> Unit,
    onAirframeChange: (String) -> Unit,
    onBatteryChange: (String) -> Unit,
    onPayloadChange: (String) -> Unit,
    onThrustChange: (String) -> Unit
) {
    val dark = isSystemInDarkTheme()
    val airG = airframeInput.toIntOrNull()
    val batG = batteryInput.toIntOrNull()
    val payG = payloadInput.toIntOrNull()
    val thrustG = thrustPerMotorInput.toIntOrNull()

    val result = if (airG != null && batG != null && payG != null && thrustG != null) {
        BuildSizer.evaluate(airframe, mission, operation, airG, batG, payG, thrustG)
    } else {
        null
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(OnboardSpacing.ScreenHorizontalPadding),
        verticalArrangement = Arrangement.spacedBy(OnboardSpacing.ItemGap)
    ) {
        // Airframe + Mission selectors
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(AirframeConfig.entries) { cfg ->
                    FilterChip(
                        selected = airframe == cfg,
                        onClick = { onSelectAirframe(cfg) },
                        label = { Text(cfg.displayName) }
                    )
                }
            }
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(MissionProfile.entries) { prof ->
                    FilterChip(
                        selected = mission == prof,
                        onClick = { onSelectMission(prof) },
                        label = { Text("${prof.displayName} ${prof.targetTwr}:1") }
                    )
                }
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OperationIntent.entries.forEach { intent ->
                    FilterChip(
                        selected = operation == intent,
                        onClick = { onSelectOperation(intent) },
                        label = { Text(intent.displayName) }
                    )
                }
            }
        }

        // Compact 2x2 weight & motor thrust inputs (grams)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = airframeInput,
                        onValueChange = onAirframeChange,
                        label = { Text("Frame+Elec (g)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = batteryInput,
                        onValueChange = onBatteryChange,
                        label = { Text("Battery (g)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = payloadInput,
                        onValueChange = onPayloadChange,
                        label = { Text("Payload (g)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = thrustPerMotorInput,
                        onValueChange = onThrustChange,
                        label = { Text("Thrust/Motor (g)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        if (result == null) {
            item {
                Text(
                    text = "Enter valid weights: Frame 20–50000 g · Battery 10–30000 g · Payload 0–30000 g · Thrust 30–25000 g",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error
                )
            }
        } else {
            // Propulsion & MTOW Sizing Card
            item {
                val (verdictFg, verdictBg) = when (result.verdict) {
                    BuildSizingVerdict.OPTIMAL -> (if (dark) OnboardColors.VerifiedEmeraldDark else OnboardColors.VerifiedEmerald) to
                        (if (dark) OnboardColors.VerifiedEmeraldBgDark else OnboardColors.VerifiedEmeraldBgLight)
                    BuildSizingVerdict.MARGINAL -> (if (dark) OnboardColors.CautionAmberDark else OnboardColors.CautionAmber) to
                        (if (dark) OnboardColors.CautionAmberBgDark else OnboardColors.CautionAmberBgLight)
                    BuildSizingVerdict.UNDERPOWERED -> (if (dark) OnboardColors.SafetyCriticalDark else OnboardColors.SafetyCritical) to
                        (if (dark) OnboardColors.SafetyCriticalBgDark else OnboardColors.SafetyCriticalBgLight)
                }

                OutlinedCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(OnboardSpacing.CardCornerRadius),
                    border = subtleBorder()
                ) {
                    Column(
                        modifier = Modifier.padding(OnboardSpacing.CardInnerPadding),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "MTOW ${result.mtowGrams} g (${result.mtowKg} kg)",
                                style = MaterialTheme.typography.titleMedium
                            )
                            StatusPill(
                                text = result.verdict.label,
                                containerColor = verdictBg,
                                contentColor = verdictFg
                            )
                        }
                        HorizontalDivider()
                        MetricRow("Total Max Thrust", "${result.totalMaxThrustGrams} g")
                        MetricRow("Thrust-to-Weight", "${result.thrustToWeightRatio} : 1")
                        MetricRow("Hover Thrust", "${result.hoverThrustPercent}%")
                        MetricRow("Payload Share", "${result.payloadFractionPercent}%")
                        MetricRow(
                            "Margin to ${mission.targetTwr}:1",
                            if (result.payloadMarginForTargetGrams >= 0) "+${result.payloadMarginForTargetGrams} g" else "${result.payloadMarginForTargetGrams} g"
                        )
                        MetricRow("Class Hint", result.recommendedClass)
                        Text(
                            text = result.sizingNote,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Live CAAP PCAR Part 11 Regulatory Card
            item {
                val (caapFg, caapBg) = when (result.caapStatus) {
                    CaapComplianceStatus.SMALL_RECREATIONAL -> (if (dark) OnboardColors.VerifiedEmeraldDark else OnboardColors.VerifiedEmerald) to
                        (if (dark) OnboardColors.VerifiedEmeraldBgDark else OnboardColors.VerifiedEmeraldBgLight)
                    CaapComplianceStatus.LARGE_RPA_REQUIRED,
                    CaapComplianceStatus.COMMERCIAL_REQUIRED -> (if (dark) OnboardColors.CautionAmberDark else OnboardColors.CautionAmber) to
                        (if (dark) OnboardColors.CautionAmberBgDark else OnboardColors.CautionAmberBgLight)
                }

                OutlinedCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(OnboardSpacing.CardCornerRadius),
                    border = subtleBorder()
                ) {
                    Column(
                        modifier = Modifier.padding(OnboardSpacing.CardInnerPadding),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        StatusPill(
                            text = result.caapStatus.label,
                            containerColor = caapBg,
                            contentColor = caapFg
                        )
                        if (result.caapHeadroomGrams != null) {
                            MetricRow(
                                "CAAP 7 kg Limit Margin",
                                if (result.caapHeadroomGrams >= 0) "${result.caapHeadroomGrams} g remaining" else "${-result.caapHeadroomGrams} g over"
                            )
                        }
                        Text(
                            text = result.caapGuidance,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(text = value, style = MaterialTheme.typography.titleSmall)
    }
}
