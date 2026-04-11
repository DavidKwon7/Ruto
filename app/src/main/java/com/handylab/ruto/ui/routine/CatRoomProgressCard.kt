package com.handylab.ruto.ui.routine

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * 고양이 방 진행도를 보여주는 메인 비주얼 카드.
 *
 * @param progressStep 0..5 (0%/20%/40%/60%/80%/100% 에 대응)
 * @param imageRes     현재 단계에 맞는 일러스트 리소스 ID
 * @param progress     0.0f ~ 1.0f 실수값 (진행바 표시용)
 * @param modifier     외부 Modifier
 */
@Stable
data class CatRoomStage(
    val step: Int,                       // 0 ~ 5
    @param:DrawableRes val imageRes: Int,
    val label: String                    // e.g. "Dim & Messy"
)

@Composable
fun CatRoomProgressCard(
    progressStep: Int,
    @DrawableRes imageRes: Int,
    progress: Float,
    modifier: Modifier = Modifier,
    stageLabel: String = catRoomStageLabel(progressStep),
) {
    val clampedProgress = progress.coerceIn(0f, 1f)
    val progressPercent = (clampedProgress * 100).toInt()

    val cardShape = RoundedCornerShape(20.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(220.dp)
            .clip(cardShape)
    ) {
        // 배경 일러스트
        Image(
            painter = painterResource(id = imageRes),
            contentDescription = "고양이 방 단계 $progressStep - $stageLabel",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // 하단 그라디언트 오버레이
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.0f to Color.Transparent,
                            0.45f to Color.Transparent,
                            1.0f to Color(0xCC3B2A1A)
                        )
                    )
                )
        )

        // 텍스트 + 진행바 (카드 하단)
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Text(
                text = "고양이 방 상태",
                color = Color(0xFFFFF8F0),
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.2.sp
            )
            Spacer(Modifier.height(6.dp))
            LinearProgressIndicator(
                progress = { clampedProgress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(50)),
                color = MaterialTheme.colorScheme.tertiary,
                trackColor = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.33f),
                strokeCap = StrokeCap.Round,
            )
            Spacer(Modifier.height(5.dp))
            Text(
                text = "$progressPercent% 진행 중",
                color = Color(0xFFE8D8C4),
                fontSize = 12.sp,
                fontWeight = FontWeight.Normal
            )
        }
    }
}

/** step(0..5) → 단계 라벨 */
fun catRoomStageLabel(step: Int): String = when (step) {
    0 -> "Dim & Messy"
    1 -> "Clearing Up"
    2 -> "Getting Tidier"
    3 -> "Cozy Vibes"
    4 -> "Warm & Inviting"
    5 -> "Thriving Paradise"
    else -> ""
}

/** 루틴 진행률(0f~1f)을 0..5 단계로 변환 */
fun progressToStep(progress: Float): Int =
    (progress.coerceIn(0f, 1f) * 5).toInt().coerceAtMost(5)
