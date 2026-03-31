package com.example.weatherapp.widget

import android.content.Context
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.Composable
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Column
import androidx.glance.layout.padding
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.example.weatherapp.data.local.WeatherDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class WeatherGlanceWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val latest = withContext(Dispatchers.IO) {
            WeatherDatabase.getInstance(context).weatherDao().getLatestSync()
        }
        provideContent {
            WeatherWidgetContent(
                icon = conditionEmoji(latest?.condition),
                temperature = latest?.currentTemperature?.toInt()?.let { "$it°" } ?: "--",
                description = latest?.description ?: "Нет данных"
            )
        }
    }
}

@Composable
private fun WeatherWidgetContent(icon: String, temperature: String, description: String) {
    Column(
        modifier = GlanceModifier
            .background(ColorProvider(Color(0xFF0A0E14)))
            .padding(12.dp)
    ) {
        Text("Погода", style = TextStyle(color = ColorProvider(Color.White)))
        Text(icon, style = TextStyle(color = ColorProvider(Color.White)))
        Text(temperature, style = TextStyle(color = ColorProvider(Color.White)))
        Text(description, style = TextStyle(color = ColorProvider(Color(0xFF81D4FA))))
    }
}

private fun conditionEmoji(condition: String?): String = when (condition) {
    "SUNNY" -> "\u2600\uFE0F"
    "CLOUDY" -> "\u2601\uFE0F"
    "RAINY" -> "\uD83C\uDF27\uFE0F"
    "NIGHT" -> "\uD83C\uDF19"
    else -> "\u2601\uFE0F"
}

class WeatherGlanceWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = WeatherGlanceWidget()
}
