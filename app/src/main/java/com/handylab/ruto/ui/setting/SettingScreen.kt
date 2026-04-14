package com.handylab.ruto.ui.setting

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.handylab.ruto.auth.isGuest
import com.handylab.ruto.auth.userIdOrNull
import com.handylab.ruto.ui.auth.AuthViewModel
import com.handylab.ruto.ui.event.UiEvent
import com.handylab.ruto.ui.setting.profile.AvatarImage
import com.handylab.ruto.ui.state.UiState
import com.handylab.ruto.ui.theme.WarmGrey400
import com.handylab.ruto.util.getVersionName
import kotlinx.coroutines.flow.collectLatest

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingScreen(
    navController: NavHostController,
    authViewModel: AuthViewModel = hiltViewModel(),
    settingViewModel: SettingViewModel = hiltViewModel(),
) {
    val authUi by authViewModel.uiState.collectAsStateWithLifecycle()
    val settingUi by settingViewModel.uiState.collectAsStateWithLifecycle()
    val profileUi by settingViewModel.profileUi.collectAsStateWithLifecycle()
    val themeMode by settingViewModel.themeMode.collectAsStateWithLifecycle()

    val authState by authViewModel.authState.collectAsStateWithLifecycle()
    val isGuest = authState.isGuest
    val userId = authState.userIdOrNull
    val avatarCacheKey = remember(userId, profileUi.avatarVersion) {
        userId?.let { "avatar_${it}_v${profileUi.avatarVersion}" }
    }

    val bgColor = MaterialTheme.colorScheme.background
    val titleColor = MaterialTheme.colorScheme.primary

    val context = LocalContext.current
    val grantedNow = remember {
        mutableStateOf(
            if (Build.VERSION.SDK_INT >= 33)
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
            else true
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        grantedNow.value = granted
        settingViewModel.afterPermissionResult(granted)
    }

    LaunchedEffect(settingUi.needsPermission) {
        if (settingUi.needsPermission && Build.VERSION.SDK_INT >= 33) {
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    LaunchedEffect(Unit) {
        settingViewModel.uiEvent.collectLatest { e ->
            if (e is UiEvent.ShowToastMsg)
                Toast.makeText(context, e.message, Toast.LENGTH_SHORT).show()
        }
    }

    LaunchedEffect(isGuest) {
        if (!isGuest) {
            settingViewModel.loadProfile()
        }
    }

    fun navigateProfileEdit() {
        if (isGuest) {
            Toast.makeText(context, "게스트 유저는 해당 기능 사용이 불가능합니다.", Toast.LENGTH_SHORT).show()
        } else {
            navController.navigate("tab/profileEdit")
        }
    }

    Scaffold(
        containerColor = bgColor,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "내 정보",
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = androidx.compose.ui.unit.TextUnit(
                                24f,
                                androidx.compose.ui.unit.TextUnitType.Sp
                            )
                        ),
                        color = titleColor
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = bgColor)
            )
        }
    ) { pad ->
        SettingContent(
            modifier = Modifier
                .padding(paddingValues = pad)
                .padding(horizontal = 16.dp),
            authUi = authUi,
            pushUi = settingUi,
            themeMode = themeMode,
            profileUi = profileUi,
            avatarCacheKey = avatarCacheKey,
            isGuest = isGuest,
            onPushToggle = { want ->
                val granted = if (Build.VERSION.SDK_INT >= 33)
                    ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.POST_NOTIFICATIONS
                    ) == PackageManager.PERMISSION_GRANTED
                else true
                settingViewModel.onToggleRequest(wantEnabled = want, permissionGranted = granted)
            },
            onThemeChange = { mode -> settingViewModel.setThemeMode(mode) },
            onSignOut = { authViewModel.signOut() },
            appVersion = getVersionName(),
            onClickEditProfile = { navigateProfileEdit() }
        )
    }
}

@Composable
private fun SettingContent(
    modifier: Modifier = Modifier,
    authUi: UiState,
    pushUi: PushUiState,
    themeMode: ThemeMode,
    profileUi: ProfileUiState,
    avatarCacheKey: String?,
    isGuest: Boolean,
    onPushToggle: (Boolean) -> Unit,
    onThemeChange: (ThemeMode) -> Unit,
    onSignOut: () -> Unit,
    appVersion: String,
    onClickEditProfile: () -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        Spacer(Modifier.height(8.dp))

        ProfileSummarySection(
            ui = profileUi,
            avatarCacheKey = avatarCacheKey,
            isGuest = isGuest,
            onClickEdit = onClickEditProfile
        )
        Spacer(Modifier.height(12.dp))

        PushSettingSection(ui = pushUi, onToggle = onPushToggle)
        Spacer(Modifier.height(12.dp))

        ThemeSettingSection(themeMode = themeMode, onThemeChange = onThemeChange)
        Spacer(Modifier.height(12.dp))

        AppVersionSection(appVersion = appVersion)
        Spacer(Modifier.height(12.dp))

        LogoutSection(loading = authUi.loading, onSignOut = onSignOut)
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun ProfileSummarySection(
    ui: ProfileUiState,
    avatarCacheKey: String?,
    isGuest: Boolean,
    onClickEdit: () -> Unit,
) {
    SettingCard {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            SectionTitle(text = "프로필")
            Spacer(Modifier.height(12.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    AvatarImage(avatarUrl = ui.avatarUrl, cacheKey = avatarCacheKey, size = 52.dp)
                }

                Spacer(Modifier.width(16.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = ui.nickname,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = MaterialTheme.colorScheme.primary
                    )
                    if (isGuest) {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "게스트 모드에서는 프로필 수정이 불가능합니다.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }

                Spacer(Modifier.width(8.dp))

                OutlinedButton(
                    onClick = onClickEdit,
                    enabled = !isGuest,
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.primary
                    ),
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        MaterialTheme.colorScheme.primary
                    )
                ) {
                    Text("수정하기")
                }
            }

            if (ui.loading) {
                Spacer(Modifier.height(8.dp))
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.secondaryContainer
                )
            }

            ui.error?.let { error ->
                Spacer(Modifier.height(4.dp))
                Text(
                    text = error,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

@Composable
private fun PushSettingSection(
    ui: PushUiState,
    onToggle: (Boolean) -> Unit,
) {
    SettingCard {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                SectionTitle(text = "알림")
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "푸시 알림 설정",
                    style = MaterialTheme.typography.bodySmall,
                    color = WarmGrey400
                )
            }
            Switch(
                checked = ui.enabled,
                enabled = !ui.loading,
                onCheckedChange = { want -> onToggle(want) },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = MaterialTheme.colorScheme.onTertiary,
                    checkedTrackColor = MaterialTheme.colorScheme.tertiary,
                    uncheckedThumbColor = Color.White,
                    uncheckedTrackColor = MaterialTheme.colorScheme.outline,
                    uncheckedBorderColor = MaterialTheme.colorScheme.outline
                )
            )
        }
    }
}

@Composable
private fun ThemeSettingSection(
    themeMode: ThemeMode,
    onThemeChange: (ThemeMode) -> Unit,
) {
    val accentColor = MaterialTheme.colorScheme.primary

    SettingCard {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            SectionTitle(text = "테마")
            Spacer(Modifier.height(2.dp))
            Text(
                text = "앱 화면의 밝기 모드를 설정합니다.",
                style = MaterialTheme.typography.bodySmall,
                color = WarmGrey400
            )
            Spacer(Modifier.height(8.dp))

            listOf(
                ThemeMode.SYSTEM to "시스템 설정",
                ThemeMode.LIGHT to "라이트 모드",
                ThemeMode.DARK to "다크 모드"
            ).forEach { (mode, label) ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    RadioButton(
                        selected = themeMode == mode,
                        onClick = { onThemeChange(mode) },
                        colors = RadioButtonDefaults.colors(
                            selectedColor = accentColor,
                            unselectedColor = WarmGrey400
                        )
                    )
                    Text(
                        text = label,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

@Composable
private fun AppVersionSection(appVersion: String) {
    SettingCard {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            SectionTitle(text = "앱 버전")
            Text(
                text = "v $appVersion",
                style = MaterialTheme.typography.bodyMedium,
                color = WarmGrey400
            )
        }
    }
}

@Composable
private fun LogoutSection(loading: Boolean, onSignOut: () -> Unit) {
    val accentColor = MaterialTheme.colorScheme.primary
    OutlinedButton(
        modifier = Modifier.fillMaxWidth(),
        enabled = !loading,
        onClick = onSignOut,
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.outlinedButtonColors(
            contentColor = accentColor
        ),
        border = androidx.compose.foundation.BorderStroke(1.dp, accentColor)
    ) {
        Text("로그아웃")
    }
}

// ─── 섹션 카드 컨테이너 ─────────────────────────────────────────────────────────

@Composable
fun SettingCard(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val cardBg = MaterialTheme.colorScheme.surfaceVariant
    Box(
        modifier = modifier
            .fillMaxWidth()
            .shadow(2.dp, RoundedCornerShape(16.dp))
            .clip(RoundedCornerShape(16.dp))
            .background(cardBg)
    ) {
        content()
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
        color = MaterialTheme.colorScheme.primary
    )
}

// 하위 호환성을 위해 기존 WrappedContent 유지
@Composable
fun WrappedContent(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    SettingCard(modifier = modifier) { content() }
}
