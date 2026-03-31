package com.example.weatherapp.ui.home

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.CloudQueue
import androidx.compose.material.icons.rounded.Nightlight
import androidx.compose.material.icons.rounded.WbSunny
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavBackStackEntry
import com.example.weatherapp.data.model.ForecastDay
import com.example.weatherapp.data.model.Weather
import com.example.weatherapp.data.model.WeatherCondition
import com.example.weatherapp.R
import com.example.weatherapp.ui.TestTags
import com.example.weatherapp.ui.navigation.NavResultKeys
import com.example.weatherapp.ui.theme.AppSpacing
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    backStackEntry: NavBackStackEntry,
    onSearchClick: () -> Unit,
    providedViewModel: HomeViewModel? = null
) {
    val context = LocalContext.current
    val actualViewModel: HomeViewModel = providedViewModel ?: viewModel(
        factory = HomeViewModelFactory(context.applicationContext)
    )
    val uiState by actualViewModel.uiState.collectAsState()
    val savedStateHandle = backStackEntry.savedStateHandle
    val snackbarHostState = remember { SnackbarHostState() }
    val pullToRefreshState = rememberPullToRefreshState()

    LaunchedEffect(savedStateHandle) {
        combine(
            savedStateHandle.getStateFlow<Double?>(NavResultKeys.CITY_LAT, null),
            savedStateHandle.getStateFlow<Double?>(NavResultKeys.CITY_LON, null),
            savedStateHandle.getStateFlow<String?>(NavResultKeys.CITY_NAME, null)
        ) { lat, lon, city ->
            Triple(lat, lon, city)
        }.collect { (lat, lon, city) ->
            if (lat != null && lon != null && city != null) {
                actualViewModel.fetchWeather(lat = lat, lon = lon, city = city)
                savedStateHandle.remove<Double>(NavResultKeys.CITY_LAT)
                savedStateHandle.remove<Double>(NavResultKeys.CITY_LON)
                savedStateHandle.remove<String>(NavResultKeys.CITY_NAME)
            }
        }
    }

    LaunchedEffect(uiState.offlineWarning) {
        val warning = uiState.offlineWarning ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(warning)
        actualViewModel.consumeOfflineWarning()
    }

    Scaffold(
        containerColor = Color.Transparent,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color(0xCC0A0E14),
                                Color(0x990A0E14),
                                Color.Transparent
                            )
                        )
                    )
                    .border(
                        width = 1.dp,
                        color = Color.White.copy(alpha = 0.08f)
                    )
            ) {
                TopAppBar(
                    title = { Text(text = uiState.cityName) },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.White.copy(alpha = 0.05f),
                        scrolledContainerColor = Color.White.copy(alpha = 0.10f)
                    ),
                    actions = {
                        IconButton(onClick = onSearchClick) {
                            Icon(
                                painter = painterResource(id = android.R.drawable.ic_menu_search),
                                contentDescription = stringResource(R.string.cd_search_city)
                            )
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        val byTime = timeOfDayColor()
        val atmosphericBase by animateColorAsState(
            targetValue = conditionColor(uiState.weather?.condition ?: WeatherCondition.NIGHT)
                .copy(alpha = 0.7f)
                .compositeOver(byTime),
            label = "atmospheric_base"
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF0A0E14),
                            atmosphericBase.copy(alpha = 0.35f),
                            Color(0xFF0F141A)
                        )
                    )
                )
        ) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color(0x331B2028),
                                Color.Transparent
                            ),
                            radius = 700f
                        )
                    )
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color(0x220F141A),
                                Color.Transparent
                            ),
                            center = androidx.compose.ui.geometry.Offset(1000f, 1700f),
                            radius = 900f
                        )
                    )
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = AppSpacing.s4)
            ) {
            PullToRefreshBox(
                modifier = Modifier.fillMaxSize(),
                isRefreshing = uiState.isLoading,
                onRefresh = {
                    actualViewModel.fetchWeather(
                        lat = uiState.latitude,
                        lon = uiState.longitude,
                        city = uiState.cityName
                    )
                },
                state = pullToRefreshState,
                indicator = {
                    PullToRefreshDefaults.Indicator(
                        modifier = Modifier.align(Alignment.TopCenter),
                        isRefreshing = uiState.isLoading,
                        state = pullToRefreshState
                    )
                }
            ) {
            when {
                uiState.isLoading && uiState.weather == null -> {
                    CircularProgressIndicator(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .testTag(TestTags.LOADING_INDICATOR)
                    )
                }

                uiState.error != null -> {
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(AppSpacing.s3)
                    ) {
                        Text(
                            text = uiState.error.orEmpty(),
                            color = MaterialTheme.colorScheme.error
                        )
                        Button(
                            onClick = {
                                actualViewModel.fetchWeather(
                                    lat = 55.75,
                                    lon = 37.61,
                                    city = "Москва"
                                )
                            }
                        ) {
                            Text(text = stringResource(R.string.retry))
                        }
                    }
                }

                uiState.weather != null -> {
                    uiState.weather?.let { weather ->
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .testTag(TestTags.FORECAST_LIST)
                                .padding(top = AppSpacing.s3, bottom = AppSpacing.s3),
                            verticalArrangement = Arrangement.spacedBy(AppSpacing.s3)
                        ) {
                            item {
                                WeatherCard(weather = weather, hourTheme = byTime)
                            }
                            item {
                                Text(
                                    text = stringResource(R.string.forecast_5_days),
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color.White
                                )
                            }
                            items(weather.forecast) { day ->
                                ForecastRow(day = day)
                            }
                        }
                    }
                }
            }
            }
            }
        }
    }
}

@Composable
fun WeatherCard(weather: Weather, hourTheme: Color) {
    val animatedTint by animateColorAsState(
        targetValue = conditionColor(weather.condition).compositeOver(hourTheme),
        label = "weather_card_tint"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                brush = Brush.radialGradient(
                    colors = listOf(
                        animatedTint.copy(alpha = 0.35f),
                        Color.White.copy(alpha = 0.08f)
                    )
                ),
                shape = MaterialTheme.shapes.large
            )
            .border(
                width = 1.dp,
                color = Color.White.copy(alpha = 0.15f),
                shape = MaterialTheme.shapes.large
            )
            .testTag(TestTags.WEATHER_CARD)
            .padding(AppSpacing.s4)
    ) {
        WeatherCanvasAnimation(
            condition = weather.condition,
            modifier = Modifier.matchParentSize()
        )
        Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.s2)) {
            Text(
                text = stringResource(R.string.today),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.85f)
            )

            AnimatedContent(
                targetState = weather.condition,
                label = "weather_icon_animation"
            ) { condition ->
                Text(
                    text = conditionEmoji(condition),
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            AnimatedVisibility(visible = true) {
                Text(
                    text = "${weather.currentTemperature.toInt()}°",
                    style = MaterialTheme.typography.displayLarge.copy(
                        brush = Brush.linearGradient(
                            colors = listOf(Color.White, MaterialTheme.colorScheme.primary)
                        ),
                        lineHeight = MaterialTheme.typography.displayLarge.lineHeight
                    )
                )
            }

            Text(
                text = weather.description,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.s2),
                verticalAlignment = Alignment.CenterVertically
            ) {
                MetaPill(label = stringResource(R.string.wind), value = "12 км/ч")
                MetaPill(label = stringResource(R.string.humidity), value = "48%")
                MetaPill(label = stringResource(R.string.uv_index), value = "7")
            }
        }
    }
}

@Composable
private fun MetaPill(label: String, value: String) {
    Column(
        modifier = Modifier
            .background(
                color = Color.White.copy(alpha = 0.06f),
                shape = MaterialTheme.shapes.medium
            )
            .padding(horizontal = AppSpacing.s3, vertical = AppSpacing.s2)
    ) {
        Text(text = label, style = MaterialTheme.typography.labelLarge, color = Color.White.copy(alpha = 0.7f))
        Text(text = value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun ForecastRow(day: ForecastDay) {
    val dayTempProgress by animateFloatAsState(
        targetValue = (day.maxTemperature.toFloat() / 40f).coerceIn(0f, 1f),
        label = "day_temp_progress"
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.78f),
                shape = RoundedCornerShape(16.dp)
            )
            .padding(horizontal = 20.dp, vertical = 20.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = formatDayLabel(day.date),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.width(64.dp),
            color = Color.White
        )
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = forecastConditionIcon(day.condition),
                contentDescription = day.description,
                tint = forecastConditionTint(day.condition),
                modifier = Modifier.size(20.dp + (4.dp * dayTempProgress))
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = day.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f)
            )
        }
        Row(
            modifier = Modifier.width(80.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.End
        ) {
            Text(
                text = "${day.maxTemperature.toInt()}°",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = Color.White
            )
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                text = "${day.minTemperature.toInt()}°",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.45f)
            )
        }
    }
}

private fun conditionEmoji(condition: WeatherCondition): String {
    return when (condition) {
        WeatherCondition.SUNNY -> "\u2600\uFE0F"
        WeatherCondition.CLOUDY -> "\u2601\uFE0F"
        WeatherCondition.RAINY -> "\uD83C\uDF27\uFE0F"
        WeatherCondition.NIGHT -> "\uD83C\uDF19"
    }
}

private fun conditionColor(condition: WeatherCondition): Color {
    return when (condition) {
        WeatherCondition.SUNNY -> Color(0xFFFFEB3B)
        WeatherCondition.CLOUDY -> Color(0xFFB0BEC5)
        WeatherCondition.RAINY -> Color(0xFF81D4FA)
        WeatherCondition.NIGHT -> Color(0xFF1A237E)
    }
}

private fun timeOfDayColor(now: LocalTime = LocalTime.now()): Color {
    val hour = now.hour
    return when {
        hour in 0..4 -> Color(0xFF1A237E)
        hour in 5..8 -> Color(0xFFFFA726)
        else -> Color(0xFFB3E5FC)
    }
}

private fun formatDayLabel(date: String): String {
    return runCatching {
        val localDate = LocalDate.parse(date, DateTimeFormatter.ISO_DATE)
        localDate.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale("ru"))
            .replace(".", "")
            .replaceFirstChar { it.uppercase() }
    }.getOrDefault(date)
}

private fun forecastConditionIcon(condition: WeatherCondition) = when (condition) {
    WeatherCondition.SUNNY -> Icons.Rounded.WbSunny
    WeatherCondition.CLOUDY -> Icons.Rounded.CloudQueue
    WeatherCondition.RAINY -> Icons.Rounded.Cloud
    WeatherCondition.NIGHT -> Icons.Rounded.Nightlight
}

@Composable
private fun forecastConditionTint(condition: WeatherCondition): Color = when (condition) {
    WeatherCondition.SUNNY -> MaterialTheme.colorScheme.primary
    WeatherCondition.CLOUDY -> MaterialTheme.colorScheme.primary.copy(alpha = 0.9f)
    WeatherCondition.RAINY -> MaterialTheme.colorScheme.secondary
    WeatherCondition.NIGHT -> MaterialTheme.colorScheme.secondary.copy(alpha = 0.85f)
}

@Composable
private fun WeatherCanvasAnimation(condition: WeatherCondition, modifier: Modifier = Modifier) {
    when (condition) {
        WeatherCondition.RAINY -> RainAnimation(modifier)
        WeatherCondition.SUNNY -> SunAnimation(modifier)
        else -> Unit
    }
}

@Composable
private fun RainAnimation(modifier: Modifier) {
    val progress = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        while (true) {
            progress.animateTo(1f, animationSpec = tween(1200))
            progress.snapTo(0f)
            delay(60L)
        }
    }
    Canvas(modifier = modifier) {
        val step = size.width / 10f
        for (i in 0..9) {
            val x = i * step + step * 0.5f
            val y = (progress.value * size.height + i * 8f) % size.height
            drawLine(
                color = Color.White.copy(alpha = 0.35f),
                start = Offset(x, y),
                end = Offset(x - 6f, y + 18f),
                strokeWidth = 2f
            )
        }
    }
}

@Composable
private fun SunAnimation(modifier: Modifier) {
    val rotation = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        while (true) {
            rotation.animateTo(rotation.value + 360f, animationSpec = tween(4000))
        }
    }
    Canvas(modifier = modifier) {
        val center = Offset(size.width / 2f, size.height / 2f)
        drawCircle(
            color = Color(0xFFFFF59D).copy(alpha = 0.45f),
            radius = 18f,
            center = center
        )
        rotate(rotation.value, center) {
            repeat(8) { idx ->
                rotate(idx * 45f, center) {
                    drawLine(
                        color = Color(0xFFFFF176).copy(alpha = 0.5f),
                        start = Offset(center.x, center.y - 22f),
                        end = Offset(center.x, center.y - 34f),
                        strokeWidth = 2f
                    )
                }
            }
        }
    }
}
