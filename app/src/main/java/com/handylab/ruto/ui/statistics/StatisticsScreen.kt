package com.handylab.ruto.ui.statistics

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredHeight
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.times
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.handylab.ruto.domain.routine.HeatmapDay
import com.handylab.ruto.ui.theme.Cream100
import com.handylab.ruto.ui.theme.Cream200
import com.handylab.ruto.ui.theme.DarkCardSurface
import com.handylab.ruto.ui.theme.DarkSurface
import com.handylab.ruto.ui.theme.DarkWarmBrown
import com.handylab.ruto.ui.theme.WarmBrown400
import com.handylab.ruto.ui.theme.WarmBrown500
import com.handylab.ruto.ui.theme.WarmGrey200
import com.handylab.ruto.ui.theme.WarmGrey400
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId

@OptIn(ExperimentalMaterial3Api::class)
@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun StatisticsScreen(
    navController: NavHostController,
    vm: StatisticsViewModel = hiltViewModel(),
    month: String = LocalDate.now().toString().substring(0, 7) // "YYYY-MM"
) {
    val ui by vm.ui.collectAsStateWithLifecycle()
    val tz = remember { ZoneId.systemDefault().id }
    val isDark = isSystemInDarkTheme()

    val bgColor = if (isDark) DarkSurface else Cream100
    val titleColor = if (isDark) DarkWarmBrown else WarmBrown500
    val dividerColor = if (isDark) Color(0xFF3A3228) else WarmGrey200

    val currentMonth = remember { YearMonth.now() }
    var displayedMonth by remember { mutableStateOf(YearMonth.parse(month)) }
    val canGoNext = displayedMonth < currentMonth

    LaunchedEffect(displayedMonth, tz) {
        vm.startObserving(displayedMonth.toString(), tz)
    }

    Scaffold(
        containerColor = bgColor,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = displayedMonth.toString(),
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 24.sp
                        ),
                        color = titleColor
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { displayedMonth = displayedMonth.minusMonths(1) }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "이전 달",
                            tint = titleColor
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = { displayedMonth = displayedMonth.plusMonths(1) },
                        enabled = canGoNext
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "다음 달",
                            tint = if (canGoNext) titleColor else titleColor.copy(alpha = 0.3f)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = bgColor
                )
            )
        }
    ) { pad ->
        when {
            ui.loading -> Box(
                Modifier
                    .fillMaxSize()
                    .padding(pad),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = WarmBrown400)
            }

            ui.error != null -> Text(
                "에러: ${ui.error}",
                modifier = Modifier.padding(pad).padding(24.dp),
                color = MaterialTheme.colorScheme.error
            )

            else -> {
                val listState = rememberLazyListState()
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(pad),
                    contentPadding = PaddingValues(16.dp)
                ) {
                    item(key = "heatmap") {
                        HeatmapGrid(
                            heatmap = ui.heatmap,
                            isDark = isDark,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 140.dp, max = 240.dp)
                        )
                        Spacer(Modifier.height(12.dp))
                        HorizontalDivider(color = dividerColor)
                        Spacer(Modifier.height(8.dp))
                    }

                    items(
                        items = ui.routineDays,
                        key = { it.routineId }
                    ) { rd ->
                        RoutineRowItem(
                            title = rd.name.ifBlank { "제목 없음" },
                            monthDays = ui.heatmap.size,
                            days = rd.days,
                            isDark = isDark,
                            dividerColor = dividerColor
                        )
                    }

                    item { Spacer(Modifier.height(24.dp)) }
                }
            }
        }
    }
}

@Composable
private fun HeatmapGrid(
    heatmap: List<HeatmapDay>,
    isDark: Boolean,
    modifier: Modifier = Modifier
) {
    val columns = 7
    val rows = if (heatmap.isEmpty()) 0 else (heatmap.size + columns - 1) / columns
    val cell = 40.dp
    val gap = 8.dp
    val gridHeight = if (rows <= 0) 140.dp else rows * cell + (maxOf(rows - 1, 0)) * gap

    LazyVerticalGrid(
        columns = GridCells.Fixed(columns),
        modifier = modifier
            .fillMaxWidth()
            .requiredHeight(gridHeight),
        verticalArrangement = Arrangement.spacedBy(gap),
        horizontalArrangement = Arrangement.spacedBy(gap),
        userScrollEnabled = false
    ) {
        items(heatmap.size) { idx ->
            DayBox(heatmap[idx], isDark = isDark)
        }
        val remain = maxOf(rows * columns - heatmap.size, 0)
        if (remain > 0) {
            items(remain) { Box(Modifier.size(40.dp)) }
        }
    }
}

@Composable
private fun DayBox(day: HeatmapDay, isDark: Boolean) {
    val emptyBg = if (isDark) DarkCardSurface else Cream200
    val tertiary = MaterialTheme.colorScheme.tertiary
    val fill = heatmapColorForPercent(day.safePercent, baseColor = tertiary, emptyColor = emptyBg)
    val textColor = if (isDark) WarmGrey400 else WarmBrown400

    Column(
        modifier = Modifier
            .size(40.dp)
            .background(fill, shape = RoundedCornerShape(6.dp))
            .padding(2.dp)
    ) {
        Text(
            text = day.date.takeLast(2),
            style = MaterialTheme.typography.labelSmall,
            textAlign = TextAlign.Center,
            color = textColor,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = "${day.safePercent}%",
            style = MaterialTheme.typography.labelSmall,
            textAlign = TextAlign.Center,
            color = textColor,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun RoutineRowItem(
    title: String,
    monthDays: Int,
    days: List<Int>,
    isDark: Boolean,
    dividerColor: Color
) {
    val titleColor = if (isDark) DarkWarmBrown else WarmBrown500
    val completedDotColor = MaterialTheme.colorScheme.tertiary
    val emptyDotColor = if (isDark) DarkCardSurface else WarmGrey200

    Column(Modifier.fillMaxWidth()) {
        Text(
            title,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
            color = titleColor
        )
        Spacer(Modifier.height(6.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            days.take(monthDays).forEach { v ->
                Box(
                    Modifier
                        .size(12.dp)
                        .background(
                            if (v == 1) completedDotColor else emptyDotColor,
                            shape = CircleShape
                        )
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        HorizontalDivider(color = dividerColor)
        Spacer(Modifier.height(8.dp))
    }
}

private fun heatmapColorForPercent(p: Int, baseColor: Color, emptyColor: Color): Color {
    return when {
        p >= 80 -> baseColor
        p >= 50 -> baseColor.copy(alpha = 0.75f)
        p >= 20 -> baseColor.copy(alpha = 0.55f)
        p > 0 -> baseColor.copy(alpha = 0.35f)
        else -> emptyColor
    }
}
