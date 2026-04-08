package com.handylab.ruto.ui.routine

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.handylab.ruto.R
import com.handylab.ruto.domain.routine.RoutineCadence
import com.handylab.ruto.domain.routine.RoutineRead
import com.handylab.ruto.ui.theme.Cream100
import com.handylab.ruto.ui.theme.Cream200
import com.handylab.ruto.ui.theme.DarkCardSurface
import com.handylab.ruto.ui.theme.DarkSurface
import com.handylab.ruto.ui.theme.DarkWarmBrown
import com.handylab.ruto.ui.theme.LightBlueGrey
import com.handylab.ruto.ui.theme.LightBlueGreyContainer
import com.handylab.ruto.ui.theme.RutoTheme
import com.handylab.ruto.ui.theme.WarmBrown400
import com.handylab.ruto.ui.theme.WarmBrown500
import com.handylab.ruto.ui.theme.WarmGrey200
import com.handylab.ruto.ui.theme.WarmGrey400
import com.handylab.ruto.ui.util.bounceClick
import kotlinx.coroutines.launch

// ─────────────────────────────────────────────
// Screen
// ─────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun RoutineListScreen(
    navController: NavHostController,
    vm: RoutineListViewModel = hiltViewModel()
) {
    val scope = rememberCoroutineScope()
    val ui by vm.uiState.collectAsStateWithLifecycle()

    val bgColor = if (isSystemInDarkTheme()) DarkSurface else Cream100

    Scaffold(
        containerColor = bgColor,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "내 루틴",
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 24.sp
                        ),
                        color = if (isSystemInDarkTheme()) DarkWarmBrown else WarmBrown500
                    )
                },
                actions = {
                    IconButton(onClick = { scope.launch { vm.refresh() } }) {
                        Icon(
                            Icons.Default.Refresh,
                            contentDescription = "새로고침",
                            tint = if (isSystemInDarkTheme()) DarkWarmBrown else WarmBrown400
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = bgColor
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { navController.navigate("tab/routineCreate") },
                shape = CircleShape,
                containerColor = LightBlueGrey,
                contentColor = Color.White,
                modifier = Modifier.shadow(6.dp, CircleShape)
            ) {
                Icon(Icons.Default.Add, contentDescription = "루틴 생성")
            }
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

            ui.error != null -> Box(
                Modifier
                    .fillMaxSize()
                    .padding(pad)
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "에러: ${ui.error}",
                    color = MaterialTheme.colorScheme.error
                )
            }

            else -> RoutineListContent(
                items = ui.items,
                contentPadding = pad,
                onToggleComplete = { vm.toggleComplete(it) },
                onEditClick = { navController.navigate("tab/routine/edit/${it.routine.id}") }
            )
        }
    }
}

// ─────────────────────────────────────────────
// Content (LazyColumn with progress card header)
// ─────────────────────────────────────────────

@Composable
private fun RoutineListContent(
    items: List<Item>,
    contentPadding: PaddingValues,
    onToggleComplete: (Item) -> Unit,
    onEditClick: (Item) -> Unit,
) {
    val completedCount = items.count { it.completedToday }
    val totalCount = items.size
    val overallProgress = if (totalCount > 0) completedCount.toFloat() / totalCount else 0f
    val step = progressToStep(overallProgress)

    // 단계별 이미지 매핑 — drawable 리소스를 준비한 뒤 아래 배열을 채워주세요.
    // 현재는 placeholder(ic_cat_room_placeholder)를 사용합니다.
    val stageImageRes = catRoomImageForStep(step)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(contentPadding),
        contentPadding = PaddingValues(bottom = 88.dp),
        verticalArrangement = Arrangement.spacedBy(0.dp)
    ) {
        // 메인 비주얼 카드
        item(key = "progress_card") {
            CatRoomProgressCard(
                progressStep = step,
                imageRes = stageImageRes,
                progress = overallProgress,
                modifier = Modifier
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .shadow(4.dp, RoundedCornerShape(20.dp))
            )
        }

        // 루틴 카드 리스트
        if (items.isEmpty()) {
            item(key = "empty") {
                EmptyRoutineHint(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 24.dp)
                )
            }
        } else {
            items(items, key = { it.routine.id }) { item ->
                RoutineCard(
                    item = item,
                    onToggleComplete = { onToggleComplete(item) },
                    onEditClick = { onEditClick(item) },
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 5.dp)
                )
            }
        }
    }
}

// ─────────────────────────────────────────────
// Routine Card
// ─────────────────────────────────────────────

@Composable
fun RoutineCard(
    item: Item,
    onToggleComplete: () -> Unit,
    onEditClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isDark = isSystemInDarkTheme()
    val r = item.routine
    val completed = item.completedToday

    val cardBg = when {
        completed && isDark -> Color(0xFF2E3B2E)
        completed && !isDark -> Color(0xFFEAF3E8)
        isDark -> DarkCardSurface
        else -> Color(0xFFFAF5EE)
    }
    val accentColor = if (isDark) LightBlueGrey else LightBlueGrey
    val titleColor = when {
        completed && isDark -> Color(0xFF9ECFA0)
        completed && !isDark -> Color(0xFF4A7A4C)
        isDark -> Color(0xFFECE0D4)
        else -> WarmBrown500
    }
    val subColor = if (isDark) WarmGrey400 else WarmGrey400

    Box(
        modifier = modifier
            .fillMaxWidth()
            .shadow(2.dp, RoundedCornerShape(16.dp))
            .clip(RoundedCornerShape(16.dp))
            .background(cardBg)
            .bounceClick(onClick = onToggleComplete)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 완료 인디케이터 dot
            CompletionDot(completed = completed, accentColor = accentColor)

            Spacer(Modifier.width(12.dp))

            // 루틴 정보
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = r.name,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp
                        ),
                        color = titleColor
                    )
                    if (completed) {
                        Spacer(Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = "완료",
                            tint = if (isDark) Color(0xFF9ECFA0) else Color(0xFF5A9E5C),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                Spacer(Modifier.height(3.dp))
                Text(
                    text = "${r.cadence} | ${r.startDate} ~ ${r.endDate}",
                    style = MaterialTheme.typography.bodySmall,
                    color = subColor
                )
                if (r.notifyEnabled) {
                    Text(
                        text = "알림: ${r.notifyTime ?: "-"} (${r.timezone})",
                        style = MaterialTheme.typography.bodySmall,
                        color = subColor
                    )
                }
                if (r.tags.isNotEmpty()) {
                    Spacer(Modifier.height(4.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        r.tags.take(3).forEach { tag ->
                            TagChip(label = tag, isDark = isDark)
                        }
                    }
                }
            }

            // 설정 버튼
            IconButton(onClick = onEditClick, modifier = Modifier.size(36.dp)) {
                Icon(
                    Icons.Outlined.Settings,
                    contentDescription = "루틴 수정",
                    tint = if (isDark) WarmGrey400 else WarmGrey400,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun CompletionDot(completed: Boolean, accentColor: Color) {
    val dotColor = if (completed) accentColor else WarmGrey200
    Box(
        modifier = Modifier
            .size(10.dp)
            .clip(CircleShape)
            .background(dotColor)
    )
}

@Composable
private fun TagChip(label: String, isDark: Boolean) {
    val bgColor = if (isDark) Color(0xFF3A3228) else Cream200
    val textColor = if (isDark) WarmGrey400 else WarmBrown400
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(bgColor)
            .padding(horizontal = 8.dp, vertical = 2.dp)
    ) {
        Text(
            text = "#$label",
            style = MaterialTheme.typography.labelSmall,
            color = textColor,
            fontSize = 10.sp
        )
    }
}

// ─────────────────────────────────────────────
// Empty state hint
// ─────────────────────────────────────────────

@Composable
private fun EmptyRoutineHint(modifier: Modifier = Modifier) {
    val isDark = isSystemInDarkTheme()
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(if (isDark) DarkCardSurface else Color(0xFFFAF5EE))
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "아직 루틴이 없어요.\n+ 버튼으로 첫 루틴을 만들어보세요!",
            style = MaterialTheme.typography.bodyMedium,
            color = if (isDark) WarmGrey400 else WarmGrey400,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
    }
}

// ─────────────────────────────────────────────
// 단계별 이미지 리소스 매핑
// drawable 에 아래 이름으로 이미지를 추가하면 자동 적용됩니다:
//   ic_cat_room_stage0 ~ ic_cat_room_stage5
// 없을 경우 기본 placeholder 를 사용합니다.
// ─────────────────────────────────────────────

fun catRoomImageForStep(step: Int): Int {
    return when (step) {
        0 -> R.drawable.ic_cat_room_stage0
        1 -> R.drawable.ic_cat_room_stage1
        2 -> R.drawable.ic_cat_room_stage2
        3 -> R.drawable.ic_cat_room_stage3
        4 -> R.drawable.ic_cat_room_stage4
        5 -> R.drawable.ic_cat_room_stage5
        else -> R.drawable.ic_cat_room_stage0
    }
}

// ─────────────────────────────────────────────
// Previews
// ─────────────────────────────────────────────

@RequiresApi(Build.VERSION_CODES.O)
@Preview(name = "RoutineList – Light", showBackground = true, backgroundColor = 0xFFFFF8F0)
@Composable
private fun PreviewRoutineListLight() {
    RutoTheme(darkTheme = false) {
        RoutineListContentPreview(darkTheme = false)
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Preview(name = "RoutineList – Dark", showBackground = true, backgroundColor = 0xFF1C1814)
@Composable
private fun PreviewRoutineListDark() {
    RutoTheme(darkTheme = true) {
        RoutineListContentPreview(darkTheme = true)
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
private fun RoutineListContentPreview(darkTheme: Boolean) {
    val bgColor = if (darkTheme) DarkSurface else Cream100
    val sampleItems = listOf(
        Item(
            routine = RoutineRead(
                id = "1", name = "아침 스트레칭", cadence = RoutineCadence.DAILY,
                startDate = "2026-03-31", endDate = "2026-04-30",
                notifyEnabled = true, notifyTime = "07:00:00", timezone = "Asia/Seoul",
                tags = listOf("건강", "아침")
            ),
            completedToday = false
        ),
        Item(
            routine = RoutineRead(
                id = "2", name = "독서 30분", cadence = RoutineCadence.DAILY,
                startDate = "2026-03-31", endDate = "2026-04-30",
                notifyEnabled = false, notifyTime = null, timezone = "Asia/Seoul",
                tags = listOf("자기계발")
            ),
            completedToday = false
        ),
        Item(
            routine = RoutineRead(
                id = "3", name = "물 2L 마시기", cadence = RoutineCadence.DAILY,
                startDate = "2026-03-31", endDate = "2026-04-30",
                notifyEnabled = true, notifyTime = "12:00:00", timezone = "Asia/Seoul",
                tags = emptyList()
            ),
            completedToday = false
        ),
    )

    Surface(color = bgColor) {
        RoutineListContent(
            items = sampleItems,
            contentPadding = PaddingValues(top = 0.dp),
            onToggleComplete = {},
            onEditClick = {}
        )
    }
}
