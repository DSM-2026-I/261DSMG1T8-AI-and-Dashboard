package app.dsm.fitai.ui.screens.statistics

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import app.dsm.fitai.data.StatisticsMockData
import app.dsm.fitai.ui.components.ChartCard
import app.dsm.fitai.ui.components.TrainingHeatmap
import app.dsm.fitai.ui.theme.FitAITheme
import com.github.tehras.charts.line.LineChart
import com.github.tehras.charts.line.LineChartData
import com.github.tehras.charts.line.renderer.line.SolidLineDrawer
import com.github.tehras.charts.line.renderer.point.FilledCircularPointDrawer

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatisticsScreen(
    onBack: () -> Unit
) {
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Resumen Estadístico", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // 1. Gráfico de Líneas: Evolución de Peso
            ChartCard(
                title = "Evolución de Carga (kg)",
                description = "Progreso en Press de Banca - Últimas 12 semanas"
            ) {
                LineChart(
                    linesChartData = listOf(
                        LineChartData(
                            points = StatisticsMockData.weightEvolutionData,
                            lineDrawer = SolidLineDrawer(
                                color = MaterialTheme.colorScheme.primary,
                                thickness = 3.dp
                            )
                        )
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp),
                    pointDrawer = FilledCircularPointDrawer(
                        color = MaterialTheme.colorScheme.secondary,
                        diameter = 8.dp
                    )
                )
            }

            // 2. Gráfico Circular: Distribución por Grupo Muscular
            ChartCard(
                title = "Esfuerzo por Grupo Muscular",
                description = "Distribución porcentual del volumen de entrenamiento"
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    SimplePieChart(
                        data = StatisticsMockData.muscleDistributionData,
                        modifier = Modifier.size(150.dp)
                    )
                    
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        StatisticsMockData.muscleDistributionData.forEach { effort ->
                            LegendItem(effort.label, effort.color, effort.value)
                        }
                    }
                }
            }

            // 3. Mapa de Calor: Actividad Diaria
            TrainingHeatmap(
                data = StatisticsMockData.generateHeatmapData()
            )

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun LegendItem(label: String, color: Color, value: Float) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Surface(
            modifier = Modifier.size(12.dp),
            shape = MaterialTheme.shapes.small,
            color = color
        ) {}
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = "$label (${value.toInt()}%)",
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
fun SimplePieChart(
    data: List<app.dsm.fitai.data.MuscleEffort>,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val total = data.sumOf { it.value.toDouble() }.toFloat()
        var startAngle = -90f
        
        data.forEach { effort ->
            val sweepAngle = (effort.value / total) * 360f
            drawArc(
                color = effort.color,
                startAngle = startAngle,
                sweepAngle = sweepAngle,
                useCenter = true,
                size = Size(size.width, size.height)
            )
            // Separadores blancos
            drawArc(
                color = Color.White,
                startAngle = startAngle,
                sweepAngle = sweepAngle,
                useCenter = true,
                style = Stroke(width = 2f),
                size = Size(size.width, size.height)
            )
            startAngle += sweepAngle
        }
    }
}

@Preview(showBackground = true)
@Composable
fun StatisticsScreenPreview() {
    FitAITheme {
        StatisticsScreen(onBack = {})
    }
}
