package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.data.CurriculumContentProvider
import com.example.data.local.StudyTaskEntity
import com.example.data.model.toPersianDigits
import com.example.ui.components.DarsYarTopBar
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.OutlineSubtle
import com.example.ui.theme.PureWhite
import com.example.ui.theme.PurpleBright
import com.example.ui.theme.PurpleContainer
import com.example.ui.theme.PurpleDark
import com.example.ui.theme.PurplePrimary
import com.example.ui.theme.SelectedRed
import com.example.ui.theme.SoftLavenderBg

@Composable
fun StudyPlannerScreen(
    gradeNumber: Int,
    tasks: List<StudyTaskEntity>,
    showBackButton: Boolean,
    onBack: () -> Unit,
    onOpenAiPlanGenerator: () -> Unit,
    onAddTask: (title: String, subject: String, day: String, durationMinutes: Int) -> Unit,
    onToggleTask: (Long, Boolean) -> Unit,
    onDeleteTask: (Long) -> Unit,
) {
    var selectedDay by remember { mutableStateOf("همه روزها") }
    var showAddDialog by remember { mutableStateOf(false) }

    val days = remember { listOf("همه روزها") + CurriculumContentProvider.weekDays }
    val filteredTasks = remember(tasks, selectedDay) {
        if (selectedDay == "همه روزها") tasks else tasks.filter { it.dayOfWeek == selectedDay }
    }
    val completedCount = tasks.count { it.isCompleted }
    val progress = if (tasks.isEmpty()) 0f else completedCount.toFloat() / tasks.size

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SoftLavenderBg),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            DarsYarTopBar(
                title = "برنامه‌ریزی درسی",
                subtitle = "مدیریت زمان مطالعه پایه ${gradeNumber.toPersianDigits()}",
                onBackClick = if (showBackButton) onBack else null,
            )

            Surface(
                color = PureWhite,
                shadowElevation = 1.dp,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    // Featured AI Study Planner CTA Banner
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(PurpleDark, PurplePrimary, PurpleBright),
                                )
                            )
                            .clickable(onClick = onOpenAiPlanGenerator)
                            .padding(horizontal = 16.dp, vertical = 14.dp)
                            .testTag("planner_ai_generate_banner"),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(PureWhite.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = "برنامه‌ریزی هوشمند",
                                    tint = PureWhite,
                                    modifier = Modifier.size(24.dp),
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "برنامه‌ریزی هوشمند با هوش مصنوعی",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = PureWhite,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    text = "بگو روزی چند ساعت وقت داری تا برات برنامه هفتگی بچینم",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = PureWhite.copy(alpha = 0.9f),
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = PureWhite,
                            ) {
                                Text(
                                    text = "شروع",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = PurplePrimary,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = "پیشرفت کلی برنامه",
                            style = MaterialTheme.typography.titleSmall,
                            color = InkPrimary,
                        )
                        Text(
                            text = "${completedCount.toPersianDigits()} از ${tasks.size.toPersianDigits()} تکمیل شده",
                            style = MaterialTheme.typography.labelMedium,
                            color = PurplePrimary,
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { progress },
                        color = EmeraldSuccess,
                        trackColor = PurpleContainer,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(CircleShape),
                    )
                    Spacer(Modifier.height(12.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(days) { day ->
                            val isSelected = selectedDay == day
                            FilterChip(
                                selected = isSelected,
                                onClick = { selectedDay = day },
                                label = { Text(day) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = SelectedRed,
                                    selectedLabelColor = PureWhite,
                                ),
                                modifier = Modifier.heightIn(min = 48.dp),
                            )
                        }
                    }
                }
            }

            if (filteredTasks.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Rounded.CalendarMonth,
                            contentDescription = null,
                            tint = PurplePrimary.copy(alpha = 0.5f),
                            modifier = Modifier.size(64.dp),
                        )
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = "هنوز برنامه‌ای ثبت نکرده‌اید",
                            style = MaterialTheme.typography.titleMedium,
                            color = InkPrimary,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "روی دکمه بنفش بالا بزن تا هوش مصنوعی برات برنامه بچینه!",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSecondary,
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = 12.dp,
                        bottom = 88.dp,
                    ),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(filteredTasks, key = { it.id }) { task ->
                        StudyTaskCard(
                            task = task,
                            onToggle = { onToggleTask(task.id, !task.isCompleted) },
                            onDelete = { onDeleteTask(task.id) },
                        )
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = { showAddDialog = true },
            containerColor = PurplePrimary,
            contentColor = PureWhite,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(18.dp)
                .testTag("add_study_task_fab"),
        ) {
            Icon(Icons.Rounded.Add, contentDescription = "افزودن برنامه درسی")
        }
    }

    if (showAddDialog) {
        AddStudyTaskDialog(
            initialDay = if (selectedDay == "همه روزها") "شنبه" else selectedDay,
            onDismiss = { showAddDialog = false },
            onConfirm = { title, subject, day, duration ->
                onAddTask(title, subject, day, duration)
                showAddDialog = false
            },
        )
    }
}

@Composable
private fun StudyTaskCard(
    task: StudyTaskEntity,
    onToggle: () -> Unit,
    onDelete: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = PureWhite,
        border = BorderStroke(1.dp, if (task.isCompleted) EmeraldSuccess.copy(alpha = 0.4f) else OutlineSubtle),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Checkbox(
                checked = task.isCompleted,
                onCheckedChange = { onToggle() },
                colors = CheckboxDefaults.colors(checkedColor = EmeraldSuccess),
                modifier = Modifier.testTag("task_checkbox_${task.id}"),
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = task.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = if (task.isCompleted) InkMuted else InkPrimary,
                    textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                )
                Spacer(Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "${task.subject} • ${task.dayOfWeek}",
                        style = MaterialTheme.typography.bodySmall,
                        color = PurplePrimary,
                    )
                    Spacer(Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.Rounded.Schedule,
                        contentDescription = null,
                        tint = InkMuted,
                        modifier = Modifier.size(13.dp),
                    )
                    Spacer(Modifier.width(3.dp))
                    Text(
                        text = "${task.durationMinutes.toPersianDigits()} دقیقه",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkMuted,
                    )
                }
            }
            IconButton(
                onClick = onDelete,
                modifier = Modifier.testTag("task_delete_${task.id}"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = "حذف برنامه",
                    tint = SelectedRed,
                )
            }
        }
    }
}

@Composable
private fun AddStudyTaskDialog(
    initialDay: String,
    onDismiss: () -> Unit,
    onConfirm: (title: String, subject: String, day: String, duration: Int) -> Unit,
) {
    var title by remember { mutableStateOf("") }
    var subject by remember { mutableStateOf("") }
    var day by remember { mutableStateOf(initialDay) }
    var duration by remember { mutableIntStateOf(45) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PureWhite,
        title = { Text("افزودن برنامه جدید", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("عنوان مطالعه (مثلاً مرور فصل ۲)") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("task_title_input"),
                )
                OutlinedTextField(
                    value = subject,
                    onValueChange = { subject = it },
                    label = { Text("نام درس (مثلاً ریاضی)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Text("روز هفته:", style = MaterialTheme.typography.labelLarge)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(CurriculumContentProvider.weekDays) { d ->
                        FilterChip(
                            selected = day == d,
                            onClick = { day = d },
                            label = { Text(d) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = SelectedRed,
                                selectedLabelColor = PureWhite,
                            ),
                            modifier = Modifier.heightIn(min = 48.dp),
                        )
                    }
                }
                Text("مدت زمان: ${duration.toPersianDigits()} دقیقه", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(30, 45, 60, 90).forEach { mins ->
                        FilterChip(
                            selected = duration == mins,
                            onClick = { duration = mins },
                            label = { Text("${mins.toPersianDigits()}′") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = PurplePrimary,
                                selectedLabelColor = PureWhite,
                            ),
                            modifier = Modifier.heightIn(min = 48.dp),
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { if (title.isNotBlank()) onConfirm(title, subject, day, duration) },
                enabled = title.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = PurplePrimary),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("save_task_button"),
            ) {
                Text("ذخیره")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = 48.dp),
            ) {
                Text("انصراف", color = InkSecondary)
            }
        },
    )
}
