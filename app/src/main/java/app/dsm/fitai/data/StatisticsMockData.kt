package app.dsm.fitai.data

import androidx.compose.ui.graphics.Color
import com.github.tehras.charts.line.LineChartData
import com.fleeys.heatmap.model.Heat
import kotlinx.datetime.*

data class MuscleEffort(val label: String, val value: Float, val color: Color)

object StatisticsMockData {
    val weightEvolutionData = listOf(
        LineChartData.Point(55f, "Sem 1"),
        LineChartData.Point(57.5f, "Sem 2"),
        LineChartData.Point(58.3f, "Sem 3"),
        LineChartData.Point(59.5f, "Sem 4"),
    )

    val muscleDistributionData = listOf(
        MuscleEffort("Pecho", 35f, Color(0xFF4285F4)),
        MuscleEffort("Espalda", 25f, Color(0xFFEA4335)),
        MuscleEffort("Piernas", 20f, Color(0xFFFBBC05)),
        MuscleEffort("Hombros", 10f, Color(0xFF34A853)),
        MuscleEffort("Brazos", 10f, Color(0xFF9C27B0))
    )

    fun generateHeatmapData(): List<Heat<Unit>> {
        val today = Clock.System.todayIn(TimeZone.currentSystemDefault())
        val data = mutableListOf<Heat<Unit>>()

        // Simular actividad de las últimas 4 semanas (28 días)
        for (i in 0..27) {
            val date = today.minus(i, DateTimeUnit.DAY)
            // Simular actividad aleatoria: entrena aproximadamente 4-5 días a la semana
            val activityLevel = if ((1..10).random() > 3) (1..4).random() else 0
            
            if (activityLevel > 0) {
                data.add(Heat(date, activityLevel.toDouble(), Unit))
            }
        }
        return data
    }
}
