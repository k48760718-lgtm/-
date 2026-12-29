package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.CurriculumCatalog
import com.example.data.CurriculumContentProvider
import com.example.data.model.Major
import com.example.data.model.Textbook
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
fun StepByStepScreen(
    gradeNumber: Int,
    major: Major,
    initialBookId: String? = null,
    initialLesson: Int = 1,
    onBack: () -> Unit,
    onAskAiTutor: (Textbook, Int) -> Unit,
) {
    val books = remember(gradeNumber, major) {
        CurriculumCatalog.getBooksFor(gradeNumber, major)
    }
    var selectedBookId by remember(books, initialBookId) {
        mutableStateOf(
            books.firstOrNull { it.id == initialBookId }?.id ?: books.firstOrNull()?.id.orEmpty()
        )
    }
    val selectedBook = remember(books, selectedBookId) {
        books.firstOrNull { it.id == selectedBookId } ?: books.firstOrNull()
    }
    var selectedLesson by remember(selectedBookId, initialLesson) {
        mutableIntStateOf(initialLesson.coerceIn(1, (selectedBook?.lessonCount ?: 1).coerceAtLeast(1)))
    }
    val exercises = remember(selectedBook, selectedLesson) {
        if (selectedBook != null) CurriculumContentProvider.stepByStepFor(selectedBook, selectedLesson)
        else emptyList()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SoftLavenderBg),
    ) {
        DarsYarTopBar(
            title = "گام‌به‌گام دروس",
            subtitle = CurriculumCatalog.formatGradeWithMajor(gradeNumber, major),
            onBackClick = onBack,
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(PureWhite)
                .padding(vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(books, key = { it.id }) { book ->
                    val isSelected = selectedBookId == book.id
                    FilterChip(
                        selected = isSelected,
                        onClick = {
                            selectedBookId = book.id
                            selectedLesson = 1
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

            if (selectedBook != null) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items((1..selectedBook.lessonCount).toList()) { lessonNum ->
                        val isSelected = selectedLesson == lessonNum
                        FilterChip(
                            selected = isSelected,
                            onClick = { selectedLesson = lessonNum },
                            label = { Text("درس ${lessonNum.toPersianDigits()}") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = PurplePrimary,
                                selectedLabelColor = PureWhite,
                            ),
                            modifier = Modifier.heightIn(min = 48.dp),
                        )
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            selectedBook?.let { book ->
                val lessonTitle = book.lessonTitles.getOrElse(selectedLesson - 1) { "درس ${selectedLesson.toPersianDigits()}" }
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = PurpleContainer,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = "${book.title} — درس ${selectedLesson.toPersianDigits()}",
                                style = MaterialTheme.typography.titleMedium,
                                color = PurplePrimary,
                            )
                            Text(
                                text = lessonTitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = InkPrimary,
                            )
                        }
                    }
                }
            }

            items(exercises, key = { it.id }) { ex ->
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = PureWhite,
                    border = BorderStroke(1.dp, OutlineSubtle),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            text = ex.exerciseTitle,
                            style = MaterialTheme.typography.labelLarge,
                            color = SelectedRed,
                        )
                        Text(
                            text = ex.question,
                            style = MaterialTheme.typography.titleSmall,
                            color = InkPrimary,
                        )
                        ex.steps.forEach { stepText ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = SoftLavenderBg,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    text = stepText,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = InkSecondary,
                                    modifier = Modifier.padding(10.dp),
                                )
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = EmeraldContainer,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = "پاسخ نهایی",
                                    tint = EmeraldSuccess,
                                    modifier = Modifier.size(20.dp),
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = ex.finalAnswer,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkPrimary,
                                    fontWeight = FontWeight.Medium,
                                )
                            }
                        }
                    }
                }
            }

            selectedBook?.let { book ->
                item {
                    Spacer(Modifier.height(4.dp))
                    Button(
                        onClick = { onAskAiTutor(book, selectedLesson) },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PurplePrimary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("حل تمرین دلخواه با معلم هوش مصنوعی")
                    }
                }
            }
        }
    }
}
