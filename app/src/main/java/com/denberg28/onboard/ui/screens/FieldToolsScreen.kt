package com.denberg28.onboard.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.denberg28.onboard.domain.BatteryChemistry
import com.denberg28.onboard.domain.PowerHeadroomStatus
import com.denberg28.onboard.domain.SafetyCalculators
import com.denberg28.onboard.model.FieldChecklist
import com.denberg28.onboard.ui.OnboardUiState
import com.denberg28.onboard.ui.components.SafetyLevelBadge
import com.denberg28.onboard.ui.theme.OnboardColors
import com.denberg28.onboard.ui.theme.OnboardSpacing

// UI — Practical Bench & Field Tools screen
// Provides interactive sequential safety checklists, LiPo/LiHV/Li-Ion voltage calculator,
// and conservative power/C-rating headroom estimator — 100% offline.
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
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            horizontal = OnboardSpacing.ScreenHorizontalPadding,
            vertical = OnboardSpacing.ScreenVerticalPadding
        ),
        verticalArrangement = Arrangement.spacedBy(OnboardSpacing.SectionGap)
    ) {
        item {
            Column {
                Text(text = "Field & Bench Tools", style = MaterialTheme.typography.headlineSmall)
                Text(
                    text = "Offline skill-transfer safety gates and deterministic electrical calculators.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Sequential Safety Checklists
        items(checklists, key = { it.id }) { checklist ->
            val checkedIds = state.progress.fieldChecklistChecked[checklist.id].orEmpty()
            val allDone = checklist.items.isNotEmpty() && checklist.items.all { it.id in checkedIds }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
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
                        SafetyLevelBadge(level = checklist.safetyLevel)
                        TextButton(onClick = { onResetChecklist(checklist.id) }) {
                            Text("Reset")
                        }
                    }

                    Text(text = checklist.title, style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = checklist.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Text(
                        text = if (allDone) {
                            "Gate Complete (${checkedIds.size}/${checklist.items.size}) — Ready to proceed safely."
                        } else {
                            "Progress: ${checkedIds.size}/${checklist.items.size} verified"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = if (allDone) OnboardColors.VerifiedEmerald else MaterialTheme.colorScheme.primary
                    )

                    HorizontalDivider()

                    checklist.items.forEach { item ->
                        val isChecked = item.id in checkedIds
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onToggleChecklistItem(checklist.id, item.id) }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Checkbox(
                                checked = isChecked,
                                onCheckedChange = { onToggleChecklistItem(checklist.id, item.id) }
                            )
                            Column {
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

        // Battery Voltage Reference Calculator
        item {
            BatteryVoltageCalculatorCard(
                selectedChemistry = state.selectedChemistry,
                selectedCellCount = state.selectedCellCount,
                onSelectChemistry = onSelectChemistry,
                onSelectCellCount = onSelectCellCount
            )
        }

        // Power & Current Headroom Estimator
        item {
            PowerBudgetCalculatorCard(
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
private fun BatteryVoltageCalculatorCard(
    selectedChemistry: BatteryChemistry,
    selectedCellCount: Int,
    onSelectChemistry: (BatteryChemistry) -> Unit,
    onSelectCellCount: (Int) -> Unit
) {
    val ref = SafetyCalculators.calculatePackVoltages(selectedChemistry, selectedCellCount)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(
            modifier = Modifier.padding(OnboardSpacing.CardInnerPadding),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(text = "Battery Voltage Reference", style = MaterialTheme.typography.titleMedium)

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(BatteryChemistry.entries) { chem ->
                    FilterChip(
                        selected = selectedChemistry == chem,
                        onClick = { onSelectChemistry(chem) },
                        label = { Text(chem.displayName) }
                    )
                }
            }

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items((SafetyCalculators.MIN_CELL_COUNT..SafetyCalculators.MAX_CELL_COUNT).toList()) { cells ->
                    FilterChip(
                        selected = selectedCellCount == cells,
                        onClick = { onSelectCellCount(cells) },
                        label = { Text("${cells}S") }
                    )
                }
            }

            if (ref != null) {
                VoltageRow("Full Charge Max", "${ref.fullChargeV} V", "${ref.chemistry.fullChargeCellV} V/cell")
                VoltageRow("Storage Target", "${ref.storageV} V", "${ref.chemistry.storageCellV} V/cell")
                VoltageRow("Nominal Rating", "${ref.nominalV} V", "${ref.chemistry.nominalCellV} V/cell")
                VoltageRow("Land Now Floor", "${ref.landNowV} V", "${ref.chemistry.landNowCellV} V/cell")
                VoltageRow("Damage Threshold", "${ref.damageFloorV} V", "${ref.chemistry.damageFloorCellV} V/cell")
                Spacer(modifier = Modifier.height(2.dp))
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
private fun VoltageRow(label: String, packValue: String, perCellValue: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium)
        Text(
            text = "$packValue ($perCellValue)",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary
        )
    }
}

@Composable
private fun PowerBudgetCalculatorCard(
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

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(
            modifier = Modifier.padding(OnboardSpacing.CardInnerPadding),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(text = "Power & Current Headroom Estimator", style = MaterialTheme.typography.titleMedium)
            Text(
                text = "Applies conservative 80% C-rating derating and 20% usable capacity reserve. Engineering estimate only — verify on real telemetry/wattmeter.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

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
                    label = { Text("C-Rating") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = drawInput,
                    onValueChange = onDrawChange,
                    label = { Text("Draw (A)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f)
                )
            }

            if (estimate == null) {
                Text(
                    text = "Enter valid values: 100-30000 mAh, 1-200 C, 0.1-500 A.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error
                )
            } else {
                val statusColor = when (estimate.status) {
                    PowerHeadroomStatus.SAFE -> OnboardColors.VerifiedEmerald
                    PowerHeadroomStatus.CAUTION -> OnboardColors.CautionAmber
                    PowerHeadroomStatus.OVERLOAD -> OnboardColors.SafetyCritical
                }
                Text(
                    text = estimate.status.label,
                    style = MaterialTheme.typography.titleSmall,
                    color = statusColor
                )
                Text(
                    text = "Conservative Continuous Limit (80% derated): ${estimate.safeContinuousAmps} A (Label max: ${estimate.theoreticalMaxAmps} A)",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = "Load Utilization: ${estimate.utilizationPercent}% • Est. Flight Time (80% usable): ~${estimate.estimatedMinutesAt80PercentUsable} min",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = estimate.guidance,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
