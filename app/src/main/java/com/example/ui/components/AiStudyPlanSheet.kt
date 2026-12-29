package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.CurriculumCatalog
import com.example.data.model.Major
import com.example.data.model.toPersianDigits
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.OutlineSubtle
import com.example.ui.theme.PureWhite
import com.example.ui.theme.PurpleBorder
import com.example.ui.theme.PurpleContainer
import com.example.ui.theme.PurplePrimary
import com.example.ui.theme.SelectedRed
import com.example.ui.theme.SelectedRedContainer
import com.example.ui.theme.SoftLavenderBg
import com.example.viewmodel.AiPlanUiState

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AiStudyPlanSheet(
    gradeNumber: Int,
    major: Major,
    planState: AiPlanUiState,
    onDismiss: () -> Unit,
    onGenerate: (dailyHours: Int, goal: String, prioritySubjects: List<String>, extraNotes: String) -> Unit,
    onApply: (replacePending: Boolean) -> Unit,
    onReset: () -> Unit,
) {
    val books = remember(gradeNumber, major) {
        CurriculumCatalog.getBooksFor(gradeNumber, major)
    }
    var dailyHours by remember { mutableIntStateOf(3) }
    var selectedGoal by remember { mutableStateOf("آمادگی امتحانات") }
    var selectedSubjects by remember(books) {
        mutableStateOf(books.take(3).map { it.title }.toSet())
    }
    var extraNotes by remember { mutableStateOf("") }
    var replacePending by remember { mutableStateOf(false) }

    val goals = listOf(
        "آمادگی امتحانات",
        "مرور و تثبیت هفتگی",
        "تقویت درس‌های ضعیف",
        "جمع‌بندی و تست‌زنی",
    )

    ModalBottomSheet(
        onDismissRequest = {
            onReset()
            onDismiss()
        },
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = PureWhite,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(PurpleContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = PurplePrimary,
                        modifier = Modifier.size(24.dp),
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(
                        text = "برنامه‌ریزی هوشمند با هوش مصنوعی",
                        style = MaterialTheme.typography.titleLarge,
                        color = InkPrimary,
                    )
                    Text(
                        text = CurriculumCatalog.formatGradeWithMajor(gradeNumber, major),
                        style = MaterialTheme.typography.bodySmall,
                        color = PurplePrimary,
                    )
                }
            }

            when (planState) {
                is AiPlanUiState.Idle -> {
                    Text(
                        text = "روزی چند ساعت می‌توانید مطالعه کنید؟",
                        style = MaterialTheme.typography.titleSmall,
                        color = InkPrimary,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(2, 3, 4, 6).forEach { hrs ->
                            val isSelected = dailyHours == hrs
                            FilterChip(
                                selected = isSelected,
                                onClick = { dailyHours = hrs },
                                label = { Text("${hrs.toPersianDigits()} ساعت") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = SelectedRed,
                                    selectedLabelColor = PureWhite,
                                ),
                                modifier = Modifier.heightIn(min = 48.dp),
                            )
                        }
                    }

                    Text(
                        text = "هدف اصلی شما چیست؟",
                        style = MaterialTheme.typography.titleSmall,
                        color = InkPrimary,
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        goals.forEach { goal ->
                            val isSelected = selectedGoal == goal
                            FilterChip(
                                selected = isSelected,
                                onClick = { selectedGoal = goal },
                                label = { Text(goal) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = PurplePrimary,
                                    selectedLabelColor = PureWhite,
                                ),
                                modifier = Modifier.heightIn(min = 48.dp),
                            )
                        }
                    }

                    Text(
                        text = "درس‌های اولویت‌دار (چند مورد انتخاب کنید):",
                        style = MaterialTheme.typography.titleSmall,
                        color = InkPrimary,
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        books.forEach { book ->
                            val isSelected = book.title in selectedSubjects
                            FilterChip(
                                selected = isSelected,
                                onClick = {
                                    selectedSubjects = if (isSelected) {
                                        selectedSubjects - book.title
                                    } else {
                                        selectedSubjects + book.title
                                    }
                                },
                                label = { Text(book.title) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = SelectedRed,
                                    selectedLabelColor = PureWhite,
                                ),
                                modifier = Modifier.heightIn(min = 48.dp),
                            )
                        }
                    }

                    OutlinedTextField(
                        value = extraNotes,
                        onValueChange = { extraNotes = it },
                        label = { Text("توضیح اضافه (اختیاری)") },
                        placeholder = { Text("مثلاً سه‌شنبه کلاس زبان دارم یا روی فصل ۲ تمرکز کن") },
                        maxLines = 2,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PurplePrimary,
                            unfocusedBorderColor = OutlineSubtle,
                            focusedContainerColor = SoftLavenderBg,
                            unfocusedContainerColor = SoftLavenderBg,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("ai_plan_notes_input"),
                    )

                    Button(
                        onClick = {
                            onGenerate(
                                dailyHours,
                                selectedGoal,
                                selectedSubjects.toList(),
                                extraNotes.trim(),
                            )
                        },
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PurplePrimary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .testTag("ai_plan_generate_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("ساخت برنامه هفتگی هوشمند")
                    }
                }

                is AiPlanUiState.Generating -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 36.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        CircularProgressIndicator(color = PurplePrimary)
                        Spacer(Modifier.height(16.dp))
                        Text(
                            text = "در حال طراحی برنامه هفتگی متعادل برای شما...",
                            style = MaterialTheme.typography.titleMedium,
                            color = InkPrimary,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "هوش مصنوعی درس‌های سخت و عمومی را با زمان استراحت می‌چیند",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSecondary,
                            textAlign = TextAlign.Center,
                        )
                    }
                }

                is AiPlanUiState.Error -> {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = SelectedRedContainer,
                        border = BorderStroke(1.dp, SelectedRed),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(
                                text = "خطا در ساخت برنامه",
                                style = MaterialTheme.typography.titleMedium,
                                color = SelectedRed,
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = planState.message,
                                style = MaterialTheme.typography.bodySmall,
                                color = InkPrimary,
                                textAlign = TextAlign.Center,
                            )
                            Spacer(Modifier.height(12.dp))
                            Button(
                                onClick = onReset,
                                colors = ButtonDefaults.buttonColors(containerColor = PurplePrimary),
                                modifier = Modifier.heightIn(min = 48.dp),
                            ) {
                                Text("تلاش دوباره")
                            }
                        }
                    }
                }

                is AiPlanUiState.Preview -> {
                    val plan = planState.plan
                    val totalMinutes = plan.tasks.sumOf { it.durationMinutes }

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = PurpleContainer,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = plan.planTitle,
                                style = MaterialTheme.typography.titleMedium,
                                color = PurplePrimary,
                                fontWeight = FontWeight.Bold,
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "${plan.tasks.size.toPersianDigits()} جلسه • مجموع ${(totalMinutes / 60).toPersianDigits()} ساعت و ${(totalMinutes % 60).toPersianDigits()} دقیقه",
                                style = MaterialTheme.typography.labelMedium,
                                color = InkPrimary,
                            )
                            if (plan.advice.isNotBlank()) {
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = plan.advice,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkSecondary,
                                )
                            }
                        }
                    }

                    plan.tasks.forEach { task ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = SoftLavenderBg,
                            border = BorderStroke(1.dp, OutlineSubtle),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = PureWhite,
                                    border = BorderStroke(1.dp, PurpleBorder),
                                ) {
                                    Text(
                                        text = task.dayOfWeek,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = PurplePrimary,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    )
                                }
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = task.title,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = InkPrimary,
                                        fontWeight = FontWeight.Medium,
                                    )
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = task.subject,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = SelectedRed,
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Icon(
                                            imageVector = Icons.Rounded.Schedule,
                                            contentDescription = null,
                                            tint = InkSecondary,
                                            modifier = Modifier.size(12.dp),
                                        )
                                        Spacer(Modifier.width(2.dp))
                                        Text(
                                            text = "${task.durationMinutes.toPersianDigits()} دقیقه",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = InkSecondary,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = EmeraldContainer,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = "جایگزین کردن کارهای انجام‌نشده قبلی",
                                style = MaterialTheme.typography.labelMedium,
                                color = InkPrimary,
                                modifier = Modifier.weight(1f),
                            )
                            Switch(
                                checked = replacePending,
                                onCheckedChange = { replacePending = it },
                                colors = SwitchDefaults.colors(checkedTrackColor = EmeraldSuccess),
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OutlinedButton(
                            onClick = onReset,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, PurplePrimary),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 50.dp),
                        ) {
                            Icon(Icons.Rounded.Refresh, null, tint = PurplePrimary, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("ساخت مجدد", color = PurplePrimary)
                        }
                        Button(
                            onClick = { onApply(replacePending) },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = PurplePrimary),
                            modifier = Modifier
                                .weight(1.4f)
                                .heightIn(min = 50.dp)
                                .testTag("ai_plan_apply_button"),
                        ) {
                            Icon(Icons.Rounded.CheckCircle, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("افزودن به برنامه من")
                        }
                    }
                }
            }

            Spacer(Modifier.height(22.dp))
        }
    }
}
