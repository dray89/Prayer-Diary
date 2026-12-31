package com.example.diary.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.diary.data.DiaryStats
import com.example.diary.data.PrayerCategory
import com.example.diary.data.PrayerStatus
import com.example.diary.ui.theme.Blush
import com.example.diary.ui.theme.BlushSoft
import com.example.diary.ui.theme.BohoTeal
import com.example.diary.ui.theme.BohoTealSoft
import com.example.diary.ui.theme.Ochre
import com.example.diary.ui.theme.OchreSoft
import com.example.diary.ui.theme.Sage
import com.example.diary.ui.theme.SageSoft
import com.example.diary.ui.theme.Terracotta
import com.example.diary.ui.theme.TerracottaSoft

data class BadgeColors(val background: Color, val content: Color)

fun categoryColors(category: PrayerCategory): BadgeColors = when (category) {
    PrayerCategory.GRATITUDE -> BadgeColors(OchreSoft, Color(0xFF7B5618))
    PrayerCategory.FAMILY -> BadgeColors(BlushSoft, Color(0xFF834B3E))
    PrayerCategory.GUIDANCE -> BadgeColors(BohoTealSoft, Color(0xFF1F4E51))
    PrayerCategory.PERSONAL -> BadgeColors(TerracottaSoft, Color(0xFF8C412A))
    PrayerCategory.FRIENDS -> BadgeColors(SageSoft, Color(0xFF34523A))
    PrayerCategory.OTHER -> BadgeColors(Color(0xFFEDE6DE), Color(0xFF5A5049))
}

fun statusColors(status: PrayerStatus): BadgeColors = when (status) {
    PrayerStatus.ACTIVE -> BadgeColors(TerracottaSoft, Terracotta)
    PrayerStatus.ANSWERED -> BadgeColors(SageSoft, Sage)
    PrayerStatus.ARCHIVED -> BadgeColors(Color(0xFFE7E0D8), Color(0xFF6B6058))
}

@Composable
fun PillBadge(
    text: String,
    colors: BadgeColors,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(colors.background)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text = text,
            color = colors.content,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
fun StatsSummaryCard(
    stats: DiaryStats,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            StatColumn(value = stats.activeCount, label = "Active", accent = Terracotta)
            StatDivider()
            StatColumn(value = stats.answeredCount, label = "Answered", accent = Sage)
            StatDivider()
            StatColumn(value = stats.archivedCount, label = "Archived", accent = BohoTeal)
        }
    }
}

@Composable
private fun StatColumn(
    value: Int,
    label: String,
    accent: Color
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value.toString(),
            style = MaterialTheme.typography.headlineSmall,
            color = accent,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun StatDivider() {
    Box(
        modifier = Modifier
            .padding(horizontal = 4.dp)
            .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
            .padding(start = 1.dp, top = 28.dp)
    )
}

@Composable
fun EmptyDiaryState(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 32.dp, vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

val AccentSwatchNote: List<Color> = listOf(Terracotta, Sage, Ochre, Blush, BohoTeal)
