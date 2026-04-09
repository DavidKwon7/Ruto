package com.handylab.ruto.ui.setting.profile

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.handylab.ruto.auth.userIdOrNull
import com.handylab.ruto.ui.auth.AuthViewModel
import com.handylab.ruto.ui.setting.ProfileUiState
import com.handylab.ruto.ui.theme.Cream100
import com.handylab.ruto.ui.theme.Cream200
import com.handylab.ruto.ui.theme.DarkCardSurface
import com.handylab.ruto.ui.theme.DarkSurface
import com.handylab.ruto.ui.theme.DarkWarmBrown
import com.handylab.ruto.ui.theme.WarmBrown400
import com.handylab.ruto.ui.theme.WarmBrown500
import com.handylab.ruto.ui.theme.WarmGrey200
import com.handylab.ruto.ui.theme.WarmGrey400

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileEditScreen(
    navController: NavHostController,
    authViewModel: AuthViewModel = hiltViewModel(),
    viewModel: ProfileEditViewModel = hiltViewModel(),
) {
    val authState by authViewModel.authState.collectAsStateWithLifecycle()
    val ui by viewModel.uiState.collectAsStateWithLifecycle()
    val isDark = isSystemInDarkTheme()

    val bgColor = if (isDark) DarkSurface else Cream100
    val titleColor = if (isDark) DarkWarmBrown else WarmBrown500
    val accentColor = if (isDark) DarkWarmBrown else WarmBrown500

    LaunchedEffect(ui.saved) {
        if (ui.saved) navController.popBackStack()
    }

    val userId = authState.userIdOrNull
    val avatarCacheKey = remember(userId, ui.avatarVersion) {
        userId?.let { "avatar_${it}_v${ui.avatarVersion}" }
    }
    val imagePickerLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let { viewModel.onAvatarSelected(it) }
    }

    Scaffold(
        containerColor = bgColor,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "프로필 수정",
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 24.sp
                        ),
                        color = titleColor
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            Icons.Default.ArrowBack,
                            contentDescription = "뒤로가기",
                            tint = if (isDark) DarkWarmBrown else WarmBrown400
                        )
                    }
                },
                actions = {
                    TextButton(
                        onClick = { viewModel.onSave() },
                        enabled = !ui.saving && !ui.loading,
                        colors = ButtonDefaults.textButtonColors(
                            contentColor = accentColor,
                            disabledContentColor = WarmGrey400
                        )
                    ) {
                        Text("저장", fontWeight = FontWeight.SemiBold)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = bgColor)
            )
        }
    ) { pad ->
        ProfileEditContent(
            modifier = Modifier
                .padding(pad)
                .padding(16.dp),
            isDark = isDark,
            ui = ui,
            avatarCacheKey = avatarCacheKey,
            onAvatarClick = { imagePickerLauncher.launch("image/*") },
            onNicknameChange = viewModel::onNicknameChange,
            onClickSave = { viewModel.onSave() }
        )
    }
}

@Composable
private fun ProfileEditContent(
    modifier: Modifier = Modifier,
    isDark: Boolean,
    ui: ProfileUiState,
    avatarCacheKey: String?,
    onAvatarClick: () -> Unit,
    onNicknameChange: (String) -> Unit,
    onClickSave: () -> Unit,
) {
    val accentColor = if (isDark) DarkWarmBrown else WarmBrown500
    val fieldBorderColor = if (isDark) DarkWarmBrown else WarmBrown400

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(24.dp))

        Box(
            modifier = Modifier
                .clip(CircleShape)
                .clickable(onClick = onAvatarClick)
        ) {
            AvatarImage(
                avatarUrl = ui.avatarUrl,
                cacheKey = avatarCacheKey,
                size = 200.dp
            )
        }

        Spacer(Modifier.height(16.dp))

        OutlinedTextField(
            value = ui.nickname,
            onValueChange = onNicknameChange,
            label = { Text("닉네임") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = accentColor,
                unfocusedBorderColor = fieldBorderColor.copy(alpha = 0.5f),
                focusedLabelColor = accentColor,
                unfocusedLabelColor = WarmGrey400,
                cursorColor = accentColor,
                focusedTextColor = if (isDark) DarkWarmBrown else WarmBrown500,
                unfocusedTextColor = if (isDark) DarkWarmBrown else WarmBrown500,
            )
        )

        Spacer(Modifier.height(24.dp))

        Button(
            onClick = onClickSave,
            enabled = !ui.saving && !ui.loading,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (isDark) DarkWarmBrown else WarmBrown500,
                contentColor = Color.White,
                disabledContainerColor = WarmGrey200,
                disabledContentColor = WarmGrey400
            )
        ) {
            if (ui.saving) {
                CircularProgressIndicator(
                    modifier = Modifier
                        .size(16.dp)
                        .padding(end = 8.dp),
                    strokeWidth = 2.dp,
                    color = Color.White
                )
            }
            Text("저장하기")
        }

        if (ui.loading) {
            Spacer(Modifier.height(8.dp))
            LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth(),
                color = if (isDark) DarkWarmBrown else WarmBrown400,
                trackColor = if (isDark) DarkCardSurface else Cream200
            )
        }

        ui.error?.let { error ->
            Spacer(Modifier.height(8.dp))
            Text(
                text = error,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}
