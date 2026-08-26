package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentRose
import com.example.ui.theme.TertiaryEmerald

@Composable
fun RiskCostCard(
    risks: List<String>,
    opportunities: List<String>,
    hiddenCosts: List<String>,
    assumptions: List<String>,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {

        if (opportunities.isNotEmpty()) {
            ItemBlock(
                title = "Opportunities",
                icon = Icons.Default.Lightbulb,
                color = TertiaryEmerald,
                items = opportunities
            )
            Spacer(modifier = Modifier.height(12.dp))
        }

        if (risks.isNotEmpty()) {
            ItemBlock(
                title = "Identified Risks",
                icon = Icons.Default.Warning,
                color = AccentRose,
                items = risks
            )
            Spacer(modifier = Modifier.height(12.dp))
        }

        if (hiddenCosts.isNotEmpty()) {
            ItemBlock(
                title = "Hidden Costs",
                icon = Icons.Default.VisibilityOff,
                color = AccentAmber,
                items = hiddenCosts
            )
            Spacer(modifier = Modifier.height(12.dp))
        }

        if (assumptions.isNotEmpty()) {
            ItemBlock(
                title = "Explicit Assumptions",
                icon = Icons.Default.Lightbulb,
                color = MaterialTheme.colorScheme.primary,
                items = assumptions
            )
        }
    }
}

@Composable
private fun ItemBlock(
    title: String,
    icon: ImageVector,
    color: Color,
    items: List<String>
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(16.dp)
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(color.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = color,
                        modifier = Modifier.size(16.dp)
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            items.forEach { item ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 3.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Text(
                        text = "•",
                        color = color,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(end = 8.dp)
                    )
                    Text(
                        text = item,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}
