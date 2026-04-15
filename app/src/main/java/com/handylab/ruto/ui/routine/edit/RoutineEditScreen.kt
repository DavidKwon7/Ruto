package com.handylab.ruto.ui.routine.edit

import android.os.Build
import androidx.annotation.RequiresApi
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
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
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.handylab.ruto.domain.routine.RoutineCadence
import com.handylab.ruto.ui.theme.WarmBrown400
import com.handylab.ruto.ui.theme.WarmGrey200
import com.handylab.ruto.ui.theme.WarmGrey400
import com.handylab.ruto.ui.util.DatePickerDialogM3
import com.handylab.ruto.ui.util.TimePickerDialogM3
import com.handylab.ruto.ui.util.pad2
import com.handylab.ruto.ui.util.parseHHmm
import com.handylab.ruto.util.epochMillisToYYYYMMDD
import com.handylab.ruto.util.parseYYYYMMDD
import com.handylab.ruto.util.toEpochMillis

@OptIn(ExperimentalMaterial3Api::class)
@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun RoutineEditScreen(
    navController: NavHostController,
    vm: RoutineEditViewModel = hiltViewModel()
) {
    val ui by vm.uiState.collectAsStateWithLifecycle()
    var showDeleteDialog by remember { mutableStateOf(false) }
    val bgColor = MaterialTheme.colorScheme.background
    val titleColor = MaterialTheme.colorScheme.primary
    val accentColor = MaterialTheme.colorScheme.primary
    val fieldBorderColor = MaterialTheme.colorScheme.secondary

    val textFieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = accentColor,
        unfocusedBorderColor = fieldBorderColor.copy(alpha = 0.5f),
        focusedLabelColor = accentColor,
        unfocusedLabelColor = WarmGrey400,
        cursorColor = accentColor,
        focusedTextColor = MaterialTheme.colorScheme.primary,
        unfocusedTextColor = MaterialTheme.colorScheme.primary,
    )

    LaunchedEffect(ui.saved) {
        if (ui.saved) navController.popBackStack()
    }

    Scaffold(
        containerColor = bgColor,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "루틴 편집",
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 24.sp
                        ),
                        color = titleColor
                    )
                },
                actions = {
                    IconButton(
                        onClick = { showDeleteDialog = true },
                        enabled = !ui.saving
                    ) {
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = "삭제",
                            tint = MaterialTheme.colorScheme.secondary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = bgColor)
            )
        },
    ) { pad ->
        if (showDeleteDialog) {
            AlertDialog(
                onDismissRequest = { showDeleteDialog = false },
                title = { Text("루틴 삭제") },
                text = { Text("삭제 시 해당 루틴 기록은 모두 삭제됩니다.") },
                confirmButton = {
                    TextButton(
                        onClick = {
                            showDeleteDialog = false
                            vm.delete { navController.popBackStack() }
                        }
                    ) {
                        Text("삭제", color = MaterialTheme.colorScheme.error)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDeleteDialog = false }) {
                        Text("취소")
                    }
                }
            )
        }

        Box(Modifier.fillMaxSize().padding(pad)) {
            if (ui.loading) {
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
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    OutlinedTextField(
                        value = ui.name,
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
                        onExpandedChange = { expanded = !expanded }
                    ) {
                        OutlinedTextField(
                            modifier = Modifier.menuAnchor().fillMaxWidth(),
                            value = ui.cadence.name,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("주기") },
                            colors = textFieldColors,
                            shape = RoundedCornerShape(12.dp)
                        )
                        ExposedDropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false }
                        ) {
                            RoutineCadence.entries.forEach { c ->
                                DropdownMenuItem(
                                    text = { Text(c.name) },
                                    onClick = { vm.updateCadence(c); expanded = false }
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(12.dp))

                    var showStartPicker by remember { mutableStateOf(false) }
                    var showEndPicker by remember { mutableStateOf(false) }

                    val startInitialMillis = remember(ui.startDate) {
                        parseYYYYMMDD(ui.startDate)?.toEpochMillis()
                    }
                    val endInitialMillis = remember(ui.endDate) {
                        parseYYYYMMDD(ui.endDate)?.toEpochMillis()
                    }

                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = ui.startDate,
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
                                        tint = MaterialTheme.colorScheme.secondary
                                    )
                                }
                            }
                        )
                        OutlinedTextField(
                            value = ui.endDate,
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
                                        tint = MaterialTheme.colorScheme.secondary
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
                                vm.updateStartDate(epochMillisToYYYYMMDD(millis))
                                showStartPicker = false
                            }
                        )
                    }
                    if (showEndPicker) {
                        DatePickerDialogM3(
                            initialDateMillis = endInitialMillis,
                            onDismiss = { showEndPicker = false },
                            onConfirm = { millis ->
                                vm.updateEndDate(epochMillisToYYYYMMDD(millis))
                                showEndPicker = false
                            }
                        )
                    }

                    Spacer(Modifier.height(12.dp))

                    // 알림 Checkbox → 일관성을 위해 Switch로 교체
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "알림 사용",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.weight(1f)
                        )
                        Checkbox(
                            checked = ui.notifyEnabled,
                            onCheckedChange = vm::updateNotifyEnabled,
                            colors = CheckboxDefaults.colors(
                                checkedColor = MaterialTheme.colorScheme.tertiary,
                                uncheckedColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                checkmarkColor = MaterialTheme.colorScheme.onTertiary
                            )
                        )
                    }

                    if (ui.notifyEnabled) {
                        val (initHour, initMinute) = remember(ui.notifyTime) {
                            parseHHmm(ui.notifyTime)
                        }
                        var showPicker by remember { mutableStateOf(false) }

                        Spacer(Modifier.height(8.dp))
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = ui.notifyTime.orEmpty(),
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
                                            tint = MaterialTheme.colorScheme.secondary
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

                    Spacer(Modifier.height(12.dp))

                    if (ui.error != null) {
                        Spacer(Modifier.height(8.dp))
                        Text(ui.error ?: "", color = MaterialTheme.colorScheme.error)
                    }

                    Spacer(Modifier.height(16.dp))
                    Button(
                        enabled = !ui.saving,
                        onClick = { vm.save() },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            disabledContainerColor = WarmGrey200,
                            disabledContentColor = WarmGrey400
                        )
                    ) {
                        if (ui.saving) {
                            CircularProgressIndicator(
                                Modifier.size(18.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text("저장")
                        }
                    }
                }
            }
        }
    }
}
