package app.dsm.fitai.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.fleeys.heatmap.HeatMap
import com.fleeys.heatmap.model.Heat
import com.fleeys.heatmap.style.HeatColor
import com.fleeys.heatmap.style.HeatMapStyle
import com.fleeys.heatmap.style.HeatStyle
import kotlinx.datetime.LocalDate
import app.dsm.fitai.ui.components.ChartCard

@Composable
fun TrainingHeatmap(
    data: List<Heat<Unit>>,
    modifier: Modifier = Modifier
) {
    ChartCard(
        title = "Actividad de Entrenamiento",
        description = "Frecuencia de sesiones en las últimas 4 semanas"
    ) {
        val primaryColor = MaterialTheme.colorScheme.primary
        val containerColor = MaterialTheme.colorScheme.surfaceVariant

        HeatMap(
            data = data,
            style = HeatMapStyle(
                heatStyle = HeatStyle(
                    heatColor = HeatColor(
                        inactiveColor = containerColor,
                        activeLowestColor = primaryColor.copy(alpha = 0.3f),
                        activeHighestColor = primaryColor
                    )
                )
            ),
            modifier = Modifier.fillMaxWidth().height(180.dp),
            onHeatClick = { /* Opcional: manejar click */ }
        )
    }
}
