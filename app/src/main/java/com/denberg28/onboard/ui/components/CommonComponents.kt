package com.denberg28.onboard.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.denberg28.onboard.domain.ModuleStatus
import com.denberg28.onboard.model.CalloutKind
import com.denberg28.onboard.model.SafetyLevel
import com.denberg28.onboard.model.SourceReference
import com.denberg28.onboard.ui.theme.OnboardColors
import com.denberg28.onboard.ui.theme.OnboardSpacing

// UI — Minimal hairline card border shared across screens
@Composable
fun subtleBorder(): BorderStroke = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)

// UI — Compact semantic status pill
@Composable
fun StatusPill(
    text: String,
    containerColor: Color,
    contentColor: Color,
    icon: ImageVector? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(999.dp))
            .background(containerColor)
            .padding(horizontal = 8.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(13.dp)
            )
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = contentColor
        )
    }
}

// UI — Safety criticality badge (by default only shown for Caution/Critical to reduce visual noise)
@Composable
fun SafetyLevelBadge(
    level: SafetyLevel,
    modifier: Modifier = Modifier,
    showStandard: Boolean = false
) {
    if (level == SafetyLevel.STANDARD && !showStandard) return
    val dark = isSystemInDarkTheme()
    val (label, bg, fg) = when (level) {
        SafetyLevel.CRITICAL -> Triple(
            "Safety Critical",
            if (dark) OnboardColors.SafetyCriticalBgDark else OnboardColors.SafetyCriticalBgLight,
            if (dark) OnboardColors.SafetyCriticalDark else OnboardColors.SafetyCritical
        )
        SafetyLevel.CAUTION -> Triple(
            "Caution",
            if (dark) OnboardColors.CautionAmberBgDark else OnboardColors.CautionAmberBgLight,
            if (dark) OnboardColors.CautionAmberDark else OnboardColors.CautionAmber
        )
        SafetyLevel.STANDARD -> Triple(
            "Standard",
            MaterialTheme.colorScheme.surfaceVariant,
            MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
    StatusPill(
        text = label,
        containerColor = bg,
        contentColor = fg,
        icon = if (level == SafetyLevel.STANDARD) null else Icons.Default.Warning,
        modifier = modifier
    )
}

@Composable
fun ModuleStatusBadge(status: ModuleStatus, modifier: Modifier = Modifier) {
    val dark = isSystemInDarkTheme()
    val (bg, fg, icon) = when (status) {
        ModuleStatus.MASTERED -> Triple(
            if (dark) OnboardColors.VerifiedEmeraldBgDark else OnboardColors.VerifiedEmeraldBgLight,
            if (dark) OnboardColors.VerifiedEmeraldDark else OnboardColors.VerifiedEmerald,
            Icons.Default.CheckCircle
        )
        ModuleStatus.IN_PROGRESS, ModuleStatus.AVAILABLE -> Triple(
            MaterialTheme.colorScheme.primaryContainer,
            MaterialTheme.colorScheme.onPrimaryContainer,
            Icons.Default.PlayArrow
        )
        ModuleStatus.LOCKED -> Triple(
            MaterialTheme.colorScheme.surfaceVariant,
            MaterialTheme.colorScheme.onSurfaceVariant,
            Icons.Default.Lock
        )
    }
    StatusPill(text = status.label, containerColor = bg, contentColor = fg, icon = icon, modifier = modifier)
}

// UI — Minimal left-accented callout block (Safety / Mistake / Tip)
@Composable
fun LessonCalloutBox(kind: CalloutKind, text: String, modifier: Modifier = Modifier) {
    val dark = isSystemInDarkTheme()
    val (bg, accent, shortTitle) = when (kind) {
        CalloutKind.SAFETY -> Triple(
            if (dark) OnboardColors.SafetyCriticalBgDark else OnboardColors.SafetyCriticalBgLight,
            if (dark) OnboardColors.SafetyCriticalDark else OnboardColors.SafetyCritical,
            "SAFETY"
        )
        CalloutKind.COMMON_MISTAKE -> Triple(
            if (dark) OnboardColors.CautionAmberBgDark else OnboardColors.CautionAmberBgLight,
            if (dark) OnboardColors.CautionAmberDark else OnboardColors.CautionAmber,
            "WATCH OUT"
        )
        CalloutKind.FIELD_TIP -> Triple(
            MaterialTheme.colorScheme.primaryContainer,
            MaterialTheme.colorScheme.primary,
            "TIP"
        )
    }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(bg)
            .padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .width(3.dp)
                .height(36.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(accent)
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = shortTitle,
                style = MaterialTheme.typography.labelSmall,
                color = accent
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

// UI — Collapsible verified source provenance row (clean by default, expandable for full auditability)
@Composable
fun SourceProvenanceCard(
    lastReviewedDate: String,
    sources: List<SourceReference>,
    modifier: Modifier = Modifier
) {
    var expanded by rememberSaveable(lastReviewedDate, sources.size) { mutableStateOf(false) }

    OutlinedCard(
        modifier = modifier
            .fillMaxWidth()
            .clickable { expanded = !expanded },
        shape = RoundedCornerShape(OnboardSpacing.CardCornerRadius),
        border = subtleBorder()
    ) {
        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Verified,
                        contentDescription = null,
                        tint = OnboardColors.VerifiedEmerald,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Sources (${sources.size}) · Reviewed $lastReviewedDate",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Icon(
                    imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = if (expanded) "Collapse sources" else "Expand sources",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }

            if (expanded) {
                Spacer(modifier = Modifier.height(8.dp))
                sources.forEach { source ->
                    Text(
                        text = "• ${source.title} — ${source.publisher} [${source.referenceId}]",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                }
            }
        }
    }
}

// UI — Compact non-blocking recovery/status notice banner
@Composable
fun NoticeBanner(
    message: String,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dark = isSystemInDarkTheme()
    val bg = if (dark) OnboardColors.CautionAmberBgDark else OnboardColors.CautionAmberBgLight
    val fg = if (dark) Color(0xFFFCD34D) else Color(0xFF92400E)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = OnboardSpacing.ScreenHorizontalPadding, vertical = 6.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(bg)
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = fg,
                modifier = Modifier.weight(1f)
            )
            TextButton(onClick = onDismiss) {
                Text("OK", color = fg)
            }
        }
    }
}
