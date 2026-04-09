package com.handylab.ruto.ui.auth

import android.annotation.SuppressLint
import android.app.Activity
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.handylab.ruto.R
import com.handylab.ruto.ui.event.UiEvent
import com.handylab.ruto.ui.theme.Cream100
import com.handylab.ruto.ui.theme.DarkSurface
import com.handylab.ruto.ui.theme.DarkWarmBrown
import com.handylab.ruto.ui.theme.WarmBrown400
import com.handylab.ruto.ui.theme.WarmBrown500
import com.handylab.ruto.ui.theme.WarmGrey400
import kotlinx.coroutines.flow.collectLatest

@SuppressLint("ContextCastToActivity")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    navController: NavHostController,
    vm: AuthViewModel = hiltViewModel()
) {
    val uiState by vm.uiState.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val activity = LocalContext.current as? Activity
    val isDark = isSystemInDarkTheme()

    val bgColor = if (isDark) DarkSurface else Cream100
    val titleColor = if (isDark) DarkWarmBrown else WarmBrown500

    LaunchedEffect(Unit) {
        vm.uiEvent.collectLatest { e ->
            if (e is UiEvent.ShowSnackbar) snackbar.showSnackbar(e.message)
        }
    }

    val providers = remember(vm) { vm.availableProviders() }

    Scaffold(
        containerColor = bgColor,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "로그인",
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 24.sp
                        ),
                        color = titleColor
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = bgColor)
            )
        },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { pad ->
        Box(
            Modifier
                .fillMaxSize()
                .padding(pad)
        ) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .align(Alignment.Center)
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "계정을 선택해 로그인하세요",
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (isDark) DarkWarmBrown else WarmBrown400
                )
                Spacer(Modifier.height(32.dp))

                providers.forEach { p ->
                    ProviderButton(
                        name = p.name,
                        enabled = !uiState.loading && activity != null,
                        onClick = { activity?.let { vm.signIn(it, p) } },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(12.dp))
                }

                uiState.error?.let {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "로그인 중 오류가 발생했습니다. 다시 시도해 주세요",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
            if (uiState.loading) {
                Box(
                    Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.3f))
                )
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center),
                    color = if (isDark) DarkWarmBrown else WarmBrown400
                )
            }
        }
    }
}

@Composable
private fun ProviderButton(
    name: String,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val (label, container, content, border, iconPainter) = when (name.lowercase()) {
        "google" -> ProviderUi(
            label = "Google로 시작하기",
            container = Color.White,
            content = Color(0xFF1F1F1F),
            border = BorderStroke(1.dp, Color(0xFFE0E0E0)),
            icon = painterResource(id = R.drawable.img_google_login)
        )

        "kakao" -> ProviderUi(
            label = "카카오로 시작하기",
            container = Color(0xFFFEE500),
            content = Color(0xFF191600),
            border = null,
            icon = painterResource(id = R.drawable.img_kakao_login)
        )

        else -> ProviderUi(
            label = "Sign in with $name",
            container = MaterialTheme.colorScheme.primary,
            content = MaterialTheme.colorScheme.onPrimary,
            border = null,
            icon = null
        )
    }

    val shape = RoundedCornerShape(12.dp)

    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.height(52.dp),
        shape = shape,
        border = border,
        colors = ButtonDefaults.buttonColors(
            containerColor = container,
            contentColor = content,
            disabledContainerColor = container.copy(alpha = 0.6f),
            disabledContentColor = content.copy(alpha = 0.6f),
        ),
        contentPadding = PaddingValues(horizontal = 16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (iconPainter != null) {
                Icon(
                    painter = iconPainter,
                    contentDescription = null,
                    tint = Color.Unspecified
                )
            } else {
                Text(text = label, style = MaterialTheme.typography.titleSmall)
            }
        }
    }
}

@Immutable
private data class ProviderUi(
    val label: String,
    val container: Color,
    val content: Color,
    val border: BorderStroke?,
    val icon: Painter?
)
