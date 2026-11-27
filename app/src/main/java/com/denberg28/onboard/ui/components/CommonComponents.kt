package com.denberg28.onboard.ui.components

import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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

// UI — Reusable semantic pill badge
// Used for safety level, module status, and verified reliability labels.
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
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(14.dp)
            )
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = contentColor
        )
    }
}

@Composable
fun SafetyLevelBadge(level: SafetyLevel, modifier: Modifier = Modifier) {
    val dark = isSystemInDarkTheme()
    val (bg, fg, icon) = when (level) {
        SafetyLevel.CRITICAL -> Triple(
            if (dark) OnboardColors.SafetyCriticalBgDark else OnboardColors.SafetyCriticalBgLight,
            if (dark) Color(0xFFFCA5A5) else OnboardColors.SafetyCritical,
            Icons.Default.Warning
        )
        SafetyLevel.CAUTION -> Triple(
            if (dark) OnboardColors.CautionAmberBgDark else OnboardColors.CautionAmberBgLight,
            if (dark) Color(0xFFFCD34D) else Color(0xFFB45309),
            Icons.Default.Warning
        )
        SafetyLevel.STANDARD -> Triple(
            MaterialTheme.colorScheme.surfaceVariant,
            MaterialTheme.colorScheme.onSurfaceVariant,
            Icons.Default.Info
        )
    }
    StatusPill(text = level.label, containerColor = bg, contentColor = fg, icon = icon, modifier = modifier)
}

@Composable
fun ModuleStatusBadge(status: ModuleStatus, modifier: Modifier = Modifier) {
    val dark = isSystemInDarkTheme()
    val (bg, fg, icon) = when (status) {
        ModuleStatus.MASTERED -> Triple(
            if (dark) OnboardColors.VerifiedEmeraldBgDark else OnboardColors.VerifiedEmeraldBgLight,
            if (dark) Color(0xFF6EE7B7) else OnboardColors.VerifiedEmerald,
            Icons.Default.CheckCircle
        )
        ModuleStatus.IN_PROGRESS -> Triple(
            MaterialTheme.colorScheme.primaryContainer,
            MaterialTheme.colorScheme.onPrimaryContainer,
            Icons.Default.PlayArrow
        )
        ModuleStatus.AVAILABLE -> Triple(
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

@Composable
fun VerifiedDateBadge(lastReviewedDate: String, modifier: Modifier = Modifier) {
    val dark = isSystemInDarkTheme()
    StatusPill(
        text = "Verified $lastReviewedDate",
        containerColor = if (dark) OnboardColors.VerifiedEmeraldBgDark else OnboardColors.VerifiedEmeraldBgLight,
        contentColor = if (dark) Color(0xFF6EE7B7) else OnboardColors.VerifiedEmerald,
        icon = Icons.Default.Verified,
        modifier = modifier
    )
}

// UI — Lesson callout block (Safety Rule / Common Mistake / Club Field Tip)
@Composable
fun LessonCalloutBox(kind: CalloutKind, text: String, modifier: Modifier = Modifier) {
    val dark = isSystemInDarkTheme()
    val (bg, accent) = when (kind) {
        CalloutKind.SAFETY -> (if (dark) OnboardColors.SafetyCriticalBgDark else OnboardColors.SafetyCriticalBgLight) to
            (if (dark) Color(0xFFFCA5A5) else OnboardColors.SafetyCritical)
        CalloutKind.COMMON_MISTAKE -> (if (dark) OnboardColors.CautionAmberBgDark else OnboardColors.CautionAmberBgLight) to
            (if (dark) Color(0xFFFCD34D) else Color(0xFFB45309))
        CalloutKind.FIELD_TIP -> MaterialTheme.colorScheme.primaryContainer to
            MaterialTheme.colorScheme.onPrimaryContainer
    }
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = bg
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = kind.label.uppercase(),
                style = MaterialTheme.typography.labelMedium,
                color = accent
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

// UI — Authoritative source citations block for content reliability transparency
@Composable
fun SourceProvenanceCard(
    lastReviewedDate: String,
    sources: List<SourceReference>,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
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
                    text = "Verified Reference Sources (Reviewed $lastReviewedDate)",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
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

// UI — Non-blocking persistence recovery notice banner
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
            .clip(RoundedCornerShape(12.dp))
            .background(bg)
            .padding(horizontal = 12.dp, vertical = 8.dp)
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
                Text("Dismiss", color = fg)
            }
        }
    }
}
