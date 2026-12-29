package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.CurriculumCatalog
import com.example.data.CurriculumContentProvider
import com.example.data.model.Major
import com.example.data.model.SampleExam
import com.example.data.model.toPersianDigits
import com.example.ui.components.DarsYarTopBar
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.OutlineSubtle
import com.example.ui.theme.PureWhite
import com.example.ui.theme.PurpleContainer
import com.example.ui.theme.PurplePrimary
import com.example.ui.theme.SelectedRed
import com.example.ui.theme.SoftLavenderBg

@Composable
fun SampleExamsScreen(
    gradeNumber: Int,
    major: Major,
    onBack: () -> Unit,
    onAskAiAboutExam: (bookId: String) -> Unit,
) {
    val exams = remember(gradeNumber, major) {
        CurriculumContentProvider.sampleExamsFor(gradeNumber, major)
    }
    var selectedTerm by remember { mutableStateOf("همه") }
    val filteredExams = remember(exams, selectedTerm) {
        when (selectedTerm) {
            "نوبت اول" -> exams.filter { it.termLabel.contains("نوبت اول") }
            "نوبت دوم" -> exams.filter { it.termLabel.contains("نوبت دوم") }
            else -> exams
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SoftLavenderBg),
    ) {
        DarsYarTopBar(
            title = "نمونه سوال امتحانی با جواب",
            subtitle = CurriculumCatalog.formatGradeWithMajor(gradeNumber, major),
            onBackClick = onBack,
        )

        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .background(PureWhite)
                .padding(vertical = 8.dp),
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(listOf("همه", "نوبت اول", "نوبت دوم")) { term ->
                val isSelected = selectedTerm == term
                FilterChip(
                    selected = isSelected,
                    onClick = { selectedTerm = term },
                    label = { Text(term) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = SelectedRed,
                        selectedLabelColor = PureWhite,
                    ),
                    modifier = Modifier.heightIn(min = 48.dp),
                )
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(filteredExams, key = { it.id }) { exam ->
                SampleExamCard(
                    exam = exam,
                    onAskAi = { onAskAiAboutExam(exam.textbookId) },
                )
            }
        }
    }
}

@Composable
private fun SampleExamCard(
    exam: SampleExam,
    onAskAi: () -> Unit,
) {
    var expanded by remember(exam.id) { mutableStateOf(false) }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = PureWhite,
        border = BorderStroke(1.dp, if (expanded) PurplePrimary else OutlineSubtle),
        shadowElevation = 2.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { expanded = !expanded }
                    .padding(vertical = 4.dp)
                    .testTag("exam_card_${exam.id}"),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = PurpleContainer,
                    ) {
                        Text(
                            text = exam.termLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = PurplePrimary,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = exam.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = InkPrimary,
                    )
                    Spacer(Modifier.height(2.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Schedule,
                            contentDescription = null,
                            tint = InkSecondary,
                            modifier = Modifier.size(14.dp),
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "${exam.durationMinutes.toPersianDigits()} دقیقه • ${exam.questions.size.toPersianDigits()} سوال تشریحی",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSecondary,
                        )
                    }
                }
                Icon(
                    imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = if (expanded) "بستن سوالات" else "مشاهده سوالات و جواب",
                    tint = PurplePrimary,
                    modifier = Modifier.size(28.dp),
                )
            }

            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier.padding(top = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    exam.questions.forEach { q ->
                        var showAnswer by remember(exam.id, q.number) { mutableStateOf(false) }
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = SoftLavenderBg,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(
                                        text = "سوال ${q.number.toPersianDigits()}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = PurplePrimary,
                                    )
                                    Text(
                                        text = q.score,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = SelectedRed,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = q.question,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = InkPrimary,
                                )
                                TextButton(
                                    onClick = { showAnswer = !showAnswer },
                                    modifier = Modifier.heightIn(min = 48.dp),
                                ) {
                                    Text(
                                        text = if (showAnswer) "مخفی کردن پاسخ تشریحی" else "مشاهده پاسخ تشریحی",
                                        color = EmeraldSuccess,
                                        style = MaterialTheme.typography.labelLarge,
                                    )
                                }
                                AnimatedVisibility(visible = showAnswer) {
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = EmeraldContainer,
                                        modifier = Modifier.fillMaxWidth(),
                                    ) {
                                        Text(
                                            text = "پاسخ: ${q.answer}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = InkPrimary,
                                            modifier = Modifier.padding(10.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }

                    TextButton(
                        onClick = onAskAi,
                        modifier = Modifier
                            .align(Alignment.End)
                            .heightIn(min = 48.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = PurplePrimary,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("سوال مشابه از معلم هوش مصنوعی", color = PurplePrimary)
                    }
                }
            }
        }
    }
}
