package com.handylab.ruto.ui.routine

import android.os.Build
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.handylab.ruto.domain.routine.RoutineCadence
import com.handylab.ruto.ui.event.UiEvent
import com.handylab.ruto.ui.theme.Cream100
import com.handylab.ruto.ui.theme.DarkSurface
import com.handylab.ruto.ui.theme.DarkWarmBrown

import com.handylab.ruto.ui.theme.WarmBrown400
import com.handylab.ruto.ui.theme.WarmBrown500
import com.handylab.ruto.ui.theme.WarmGrey200
import com.handylab.ruto.ui.theme.WarmGrey400
import com.handylab.ruto.ui.util.DatePickerDialogM3
import com.handylab.ruto.ui.util.TimePickerDialogM3
import com.handylab.ruto.ui.util.pad2
import com.handylab.ruto.ui.util.parseHHmm
import com.handylab.ruto.util.millisToLocalDate
import com.handylab.ruto.util.toEpochMillis
import kotlinx.coroutines.flow.collectLatest

@OptIn(ExperimentalMaterial3Api::class)
@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun RoutineCreateScreen(
    navController: NavHostController,
    vm: RoutineCreateViewModel = hiltViewModel(),
    onSaved: (String) -> Unit = {}
) {
    val uiState by vm.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val isDark = isSystemInDarkTheme()

    val bgColor = if (isDark) DarkSurface else Cream100
    val titleColor = if (isDark) DarkWarmBrown else WarmBrown500
    val accentColor = if (isDark) DarkWarmBrown else WarmBrown500
    val fieldBorderColor = if (isDark) DarkWarmBrown else WarmBrown400
    val labelColor = if (isDark) WarmGrey400 else WarmGrey400

    LaunchedEffect(uiState.savedId) {
        uiState.savedId?.let {
            onSaved(it)
            navController.popBackStack()
        }
    }

    LaunchedEffect(Unit) {
        vm.uiEvent.collectLatest { e ->
            if (e is UiEvent.ShowToastMsg)
                Toast.makeText(context, e.message, Toast.LENGTH_SHORT).show()
        }
    }

    Scaffold(
        containerColor = bgColor,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "루틴 등록",
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 24.sp
                        ),
                        color = titleColor
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = bgColor)
            )
        }
    ) { pad ->
        Box(
            Modifier
                .fillMaxSize()
                .padding(pad)
        ) {
            if (uiState.loading) {
                CircularProgressIndicator(
                    Modifier
                        .padding(24.dp)
                        .align(Alignment.Center),
                    color = WarmBrown400
                )
            } else {
                Column(
                    Modifier
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp)
                ) {
                    val textFieldColors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = accentColor,
                        unfocusedBorderColor = fieldBorderColor.copy(alpha = 0.5f),
                        focusedLabelColor = accentColor,
                        unfocusedLabelColor = labelColor,
                        cursorColor = accentColor,
                        focusedTextColor = if (isDark) DarkWarmBrown else WarmBrown500,
                        unfocusedTextColor = if (isDark) DarkWarmBrown else WarmBrown500,
                    )

                    OutlinedTextField(
                        value = uiState.name,
                        onValueChange = vm::updateName,
                        label = { Text("루틴 명칭") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = textFieldColors,
                        shape = RoundedCornerShape(12.dp)
                    )
                    Spacer(Modifier.height(12.dp))

                    var expanded by remember { mutableStateOf(false) }
                    ExposedDropdownMenuBox(
                        expanded = expanded,
                        onExpandedChange = { expanded = !expanded }) {
                        OutlinedTextField(
                            modifier = Modifier
                                .menuAnchor()
                                .fillMaxWidth(),
                            value = uiState.cadence.name,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("주기") },
                            colors = textFieldColors,
                            shape = RoundedCornerShape(12.dp)
                        )
                        ExposedDropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false }) {
                            RoutineCadence.entries.forEach { c ->
                                DropdownMenuItem(
                                    text = { Text(c.name) },
                                    onClick = { vm.updateCadence(c); expanded = false }
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    RoutineDateSelectPicker(ui = uiState, vm = vm, textFieldColors = textFieldColors)
                    Spacer(Modifier.height(12.dp))

                    // 알림 토글
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "알림 사용",
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (isDark) DarkWarmBrown else WarmBrown500,
                            modifier = Modifier.weight(1f)
                        )
                        Switch(
                            checked = uiState.notifyEnabled,
                            onCheckedChange = vm::toggleNotify,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = MaterialTheme.colorScheme.onTertiary,
                                checkedTrackColor = MaterialTheme.colorScheme.tertiary,
                                uncheckedThumbColor = Color.White,
                                uncheckedTrackColor = MaterialTheme.colorScheme.outline,
                                uncheckedBorderColor = MaterialTheme.colorScheme.outline
                            )
                        )
                    }

                    if (uiState.notifyEnabled) {
                        val (initHour, initMinute) = remember(uiState.notifyTime) {
                            parseHHmm(uiState.notifyTime)
                        }
                        var showPicker by remember { mutableStateOf(false) }

                        Spacer(Modifier.height(8.dp))
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = uiState.notifyTime.orEmpty(),
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("알림 시각(HH:mm)") },
                                modifier = Modifier.weight(1f),
                                colors = textFieldColors,
                                shape = RoundedCornerShape(12.dp),
                                trailingIcon = {
                                    IconButton(onClick = { showPicker = true }) {
                                        Icon(
                                            imageVector = Icons.Default.DateRange,
                                            contentDescription = "시간 선택",
                                            tint = if (isDark) DarkWarmBrown else WarmBrown400
                                        )
                                    }
                                }
                            )
                            Button(
                                onClick = { showPicker = true },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.tertiary,
                                    contentColor = MaterialTheme.colorScheme.onTertiary
                                ),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("시간 선택")
                            }
                        }

                        if (showPicker) {
                            TimePickerDialogM3(
                                initialHour = initHour,
                                initialMinute = initMinute,
                                onDismiss = { showPicker = false },
                                onConfirm = { h, m ->
                                    vm.updateNotifyTime("${pad2(h)}:${pad2(m)}")
                                    showPicker = false
                                }
                            )
                        }
                    }

                    Spacer(Modifier.height(20.dp))

                    Button(
                        enabled = !uiState.loading,
                        onClick = vm::submit,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isDark) DarkWarmBrown else WarmBrown500,
                            contentColor = Color.White,
                            disabledContainerColor = WarmGrey200,
                            disabledContentColor = WarmGrey400
                        )
                    ) {
                        Text(if (uiState.loading) "저장 중..." else "저장")
                    }

                    uiState.error?.let {
                        Spacer(Modifier.height(8.dp))
                        Text(it, color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun RoutineDateSelectPicker(
    ui: RoutineFormState,
    vm: RoutineCreateViewModel,
    textFieldColors: androidx.compose.material3.TextFieldColors = OutlinedTextFieldDefaults.colors()
) {
    var showStartPicker by remember { mutableStateOf(false) }
    var showEndPicker by remember { mutableStateOf(false) }

    val startInitialMillis = remember(ui.startDate) { ui.startDate.toEpochMillis() }
    val endInitialMillis = remember(ui.endDate) { ui.endDate.toEpochMillis() }

    val isDark = isSystemInDarkTheme()

    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        OutlinedTextField(
            value = ui.startDate.toString(),
            onValueChange = {},
            readOnly = true,
            label = { Text("시작일(YYYY-MM-DD)") },
            modifier = Modifier.weight(1f),
            colors = textFieldColors,
            shape = RoundedCornerShape(12.dp),
            trailingIcon = {
                IconButton(onClick = { showStartPicker = true }) {
                    Icon(
                        Icons.Default.DateRange,
                        contentDescription = "시작일 선택",
                        tint = if (isDark) DarkWarmBrown else WarmBrown400
                    )
                }
            }
        )
        OutlinedTextField(
            value = ui.endDate.toString(),
            onValueChange = {},
            readOnly = true,
            label = { Text("종료일(YYYY-MM-DD)") },
            modifier = Modifier.weight(1f),
            colors = textFieldColors,
            shape = RoundedCornerShape(12.dp),
            trailingIcon = {
                IconButton(onClick = { showEndPicker = true }) {
                    Icon(
                        Icons.Default.DateRange,
                        contentDescription = "종료일 선택",
                        tint = if (isDark) DarkWarmBrown else WarmBrown400
                    )
                }
            }
        )
    }

    if (showStartPicker) {
        DatePickerDialogM3(
            initialDateMillis = startInitialMillis,
            onDismiss = { showStartPicker = false },
            onConfirm = { millis ->
                vm.updateStartDate(millisToLocalDate(millis))
                showStartPicker = false
            }
        )
    }
    if (showEndPicker) {
        DatePickerDialogM3(
            initialDateMillis = endInitialMillis,
            onDismiss = { showEndPicker = false },
            onConfirm = { millis ->
                vm.updateEndDate(millisToLocalDate(millis))
                showEndPicker = false
            }
        )
    }
}
