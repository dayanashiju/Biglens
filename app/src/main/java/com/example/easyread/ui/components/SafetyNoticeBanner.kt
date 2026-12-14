package com.example.easyread.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LocalEasyReadColors

enum class NoticeSeverity {
    INFO,
    WARNING,
    MEDICINE
}

@Composable
fun SafetyNoticeBanner(
    title: String,
    body: String,
    severity: NoticeSeverity,
    modifier: Modifier = Modifier
) {
    val extended = LocalEasyReadColors.current

    val background: Color
    val foreground: Color
    val border: Color
    val icon: ImageVector

    when (severity) {
        NoticeSeverity.INFO -> {
            background = MaterialTheme.colorScheme.primaryContainer
            foreground = MaterialTheme.colorScheme.onPrimaryContainer
            border = if (extended.isHighContrast) extended.cardBorderColor else MaterialTheme.colorScheme.primary
            icon = Icons.Filled.Info
        }
        NoticeSeverity.WARNING -> {
            background = extended.warningBackground
            foreground = extended.warningForeground
            border = extended.warningBorder
            icon = Icons.Filled.Warning
        }
        NoticeSeverity.MEDICINE -> {
            background = extended.medicineBackground
            foreground = extended.medicineForeground
            border = extended.medicineBorder
            icon = Icons.Filled.HealthAndSafety
        }
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = background,
        border = BorderStroke(if (extended.isHighContrast) 2.dp else 1.5.dp, border)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = foreground,
                modifier = Modifier
                    .padding(top = 2.dp)
                    .size(26.dp)
            )
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = foreground
                )
                Text(
                    text = body,
                    style = MaterialTheme.typography.bodyMedium,
                    color = foreground
                )
            }
        }
    }
}
