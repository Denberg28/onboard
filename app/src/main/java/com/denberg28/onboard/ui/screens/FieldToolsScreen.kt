package com.denberg28.onboard.ui.screens

import androidx.compose.foundation.clickable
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
import com.denberg28.onboard.domain.BatteryChemistry
import com.denberg28.onboard.domain.PowerHeadroomStatus
import com.denberg28.onboard.domain.SafetyCalculators
import com.denberg28.onboard.model.FieldChecklist
import com.denberg28.onboard.ui.OnboardUiState
import com.denberg28.onboard.ui.components.subtleBorder
import com.denberg28.onboard.ui.theme.OnboardColors
import com.denberg28.onboard.ui.theme.OnboardSpacing

// UI — Minimalist Field & Bench Tools screen
// Clean 3-tab utility layout (Gates · Battery · Power) for instant zero-scroll access at the field.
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
    onDrawChange: (String) -> Unit
) {
    var activeToolTab by rememberSaveable { mutableIntStateOf(0) }
    val toolTabs = listOf("Gates", "Battery", "Power")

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
                    checklists.forEachIndexed { idx, gate ->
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
                    PowerHeadroomStatus.SAFE -> OnboardColors.VerifiedEmerald
                    PowerHeadroomStatus.CAUTION -> OnboardColors.CautionAmber
                    PowerHeadroomStatus.OVERLOAD -> OnboardColors.SafetyCritical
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
                        PowerMetricRow("Safe Continuous (80%)", "${estimate.safeContinuousAmps} A")
                        PowerMetricRow("Label Max", "${estimate.theoreticalMaxAmps} A")
                        PowerMetricRow("Load Utilization", "${estimate.utilizationPercent}%")
                        PowerMetricRow("Est. Time (20% reserve)", "~${estimate.estimatedMinutesAt80PercentUsable} min")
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

@Composable
private fun PowerMetricRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(text = value, style = MaterialTheme.typography.titleSmall)
    }
}
