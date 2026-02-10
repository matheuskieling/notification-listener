package com.notificationlistener.ui.screens.charts

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.notificationlistener.R
import com.notificationlistener.data.local.NotificationDao.AppNotificationCount

private val ChartColors = listOf(
    Color(0xFF6750A4),
    Color(0xFF4CAF50),
    Color(0xFFFF9800),
    Color(0xFFE91E63),
    Color(0xFF2196F3),
    Color(0xFFFF5722),
    Color(0xFF009688),
    Color(0xFF9C27B0),
    Color(0xFFCDDC39),
    Color(0xFF00BCD4),
    Color(0xFFFFC107),
    Color(0xFF3F51B5),
    Color(0xFF795548),
    Color(0xFF607D8B),
    Color(0xFF8BC34A),
)

@Composable
fun ChartsScreen(
    viewModel: ChartsViewModel = hiltViewModel()
) {
    val appCounts by viewModel.appCounts.collectAsStateWithLifecycle(initialValue = emptyList())

    if (appCounts.isEmpty()) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = stringResource(R.string.charts_empty),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        return
    }

    val total = remember(appCounts) { appCounts.sumOf { it.count } }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // Pie Chart Section
        Text(
            text = stringResource(R.string.chart_pie_title),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(16.dp))
        PieChart(
            data = appCounts,
            total = total,
            modifier = Modifier
                .fillMaxWidth()
                .height(280.dp)
        )
        Spacer(modifier = Modifier.height(12.dp))
        PieLegend(data = appCounts, total = total)

        Spacer(modifier = Modifier.height(32.dp))

        // Bar Chart Section
        Text(
            text = stringResource(R.string.chart_bar_title),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(16.dp))
        HorizontalBarChart(
            data = appCounts,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun PieChart(
    data: List<AppNotificationCount>,
    total: Int,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val diameter = minOf(size.width, size.height) * 0.85f
        val topLeft = Offset(
            (size.width - diameter) / 2f,
            (size.height - diameter) / 2f
        )
        val pieSize = Size(diameter, diameter)

        var startAngle = -90f
        data.forEachIndexed { index, item ->
            val sweep = (item.count.toFloat() / total) * 360f
            val color = ChartColors[index % ChartColors.size]
            drawArc(
                color = color,
                startAngle = startAngle,
                sweepAngle = sweep,
                useCenter = true,
                topLeft = topLeft,
                size = pieSize
            )
            startAngle += sweep
        }
    }
}

@Composable
private fun PieLegend(
    data: List<AppNotificationCount>,
    total: Int
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        data.forEachIndexed { index, item ->
            val percentage = (item.count.toFloat() / total * 100)
            val color = ChartColors[index % ChartColors.size]
            Row(verticalAlignment = Alignment.CenterVertically) {
                Canvas(modifier = Modifier.size(14.dp)) {
                    drawRect(color = color, size = size)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = item.app_label,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${item.count} (%.1f%%)".format(percentage),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun HorizontalBarChart(
    data: List<AppNotificationCount>,
    modifier: Modifier = Modifier
) {
    val maxCount = remember(data) { data.maxOf { it.count } }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        data.forEachIndexed { index, item ->
            val color = ChartColors[index % ChartColors.size]
            val fraction = item.count.toFloat() / maxCount

            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = item.app_label,
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "${item.count}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(24.dp)
                ) {
                    // Background
                    drawRoundRect(
                        color = color.copy(alpha = 0.15f),
                        size = size,
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(6.dp.toPx())
                    )
                    // Bar
                    drawRoundRect(
                        color = color,
                        size = Size(size.width * fraction, size.height),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(6.dp.toPx())
                    )
                }
            }
        }
    }
}
