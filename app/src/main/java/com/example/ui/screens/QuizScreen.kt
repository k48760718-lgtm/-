package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.CurriculumCatalog
import com.example.data.local.QuizRecordEntity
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
import com.example.ui.theme.SelectedRedContainer
import com.example.ui.theme.SoftLavenderBg
import com.example.viewmodel.QuizUiState

@Composable
fun QuizScreen(
    gradeNumber: Int,
    major: Major,
    quizState: QuizUiState,
    records: List<QuizRecordEntity>,
    onBack: () -> Unit,
    onStartBuiltInQuiz: (Textbook) -> Unit,
    onStartAiQuiz: (Textbook, Int) -> Unit,
    onSelectOption: (Int) -> Unit,
    onNextQuestion: () -> Unit,
    onResetQuiz: () -> Unit,
) {
    val books = remember(gradeNumber, major) {
        CurriculumCatalog.getBooksFor(gradeNumber, major)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SoftLavenderBg),
    ) {
        DarsYarTopBar(
            title = "آزمون چهارگزینه‌ای",
            subtitle = CurriculumCatalog.formatGradeWithMajor(gradeNumber, major),
            onBackClick = {
                if (quizState !is QuizUiState.Idle) onResetQuiz() else onBack()
            },
        )

        when (quizState) {
            is QuizUiState.Idle -> QuizPickerContent(
                books = books,
                records = records,
                onStartBuiltIn = onStartBuiltInQuiz,
                onStartAi = { book -> onStartAiQuiz(book, 1) },
            )

            is QuizUiState.LoadingAi -> Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = PurplePrimary)
                    Spacer(Modifier.height(16.dp))
                    Text(
                        text = "معلم هوش مصنوعی در حال طراحی سوالات استاندارد است...",
                        style = MaterialTheme.typography.titleMedium,
                        color = InkPrimary,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "لطفاً چند لحظه صبر کنید",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSecondary,
                    )
                }
            }

            is QuizUiState.Error -> Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center,
            ) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = SelectedRedContainer,
                    border = BorderStroke(1.dp, SelectedRed),
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = "خطا در طراحی آزمون",
                            style = MaterialTheme.typography.titleLarge,
                            color = SelectedRed,
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = quizState.message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkPrimary,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(Modifier.height(16.dp))
                        Button(
                            onClick = onResetQuiz,
                            colors = ButtonDefaults.buttonColors(containerColor = PurplePrimary),
                            modifier = Modifier.heightIn(min = 48.dp),
                        ) {
                            Text("بازگشت به لیست درس‌ها")
                        }
                    }
                }
            }

            is QuizUiState.Active -> ActiveQuizContent(
                state = quizState,
                onSelectOption = onSelectOption,
                onNextQuestion = onNextQuestion,
            )

            is QuizUiState.Finished -> QuizResultContent(
                state = quizState,
                onReset = onResetQuiz,
            )
        }
    }
}

@Composable
private fun QuizPickerContent(
    books: List<Textbook>,
    records: List<QuizRecordEntity>,
    onStartBuiltIn: (Textbook) -> Unit,
    onStartAi: (Textbook) -> Unit,
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (records.isNotEmpty()) {
            item {
                val best = records.maxOf { (it.score * 100) / it.totalQuestions.coerceAtLeast(1) }
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = PurplePrimary,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.EmojiEvents,
                            contentDescription = null,
                            tint = PureWhite,
                            modifier = Modifier.size(34.dp),
                        )
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "بهترین نتیجه شما: ${best.toPersianDigits()}٪",
                                style = MaterialTheme.typography.titleMedium,
                                color = PureWhite,
                            )
                            Text(
                                text = "تعداد آزمون‌های انجام‌شده: ${records.size.toPersianDigits()}",
                                style = MaterialTheme.typography.bodySmall,
                                color = PureWhite.copy(alpha = 0.85f),
                            )
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = "کتاب مورد نظر را برای شروع آزمون انتخاب کنید:",
                style = MaterialTheme.typography.titleMedium,
                color = InkPrimary,
            )
        }

        items(books, key = { it.id }) { book ->
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = PureWhite,
                border = BorderStroke(1.dp, OutlineSubtle),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(PurpleContainer),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Quiz,
                                contentDescription = null,
                                tint = PurplePrimary,
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = book.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = InkPrimary,
                            )
                            Text(
                                text = "${book.lessonCount.toPersianDigits()} درس • ${book.category.title}",
                                style = MaterialTheme.typography.bodySmall,
                                color = InkSecondary,
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { onStartBuiltIn(book) },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, PurplePrimary),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("quiz_builtin_${book.id}"),
                        ) {
                            Text("آزمون سریع", color = PurplePrimary)
                        }
                        Button(
                            onClick = { onStartAi(book) },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = PurplePrimary),
                            modifier = Modifier
                                .weight(1.2f)
                                .heightIn(min = 48.dp)
                                .testTag("quiz_ai_${book.id}"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(Modifier.width(6.dp))
                            Text("آزمون هوشمند")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ActiveQuizContent(
    state: QuizUiState.Active,
    onSelectOption: (Int) -> Unit,
    onNextQuestion: () -> Unit,
) {
    val question = state.questions[state.currentIndex]
    val progress = (state.currentIndex + 1).toFloat() / state.questions.size.coerceAtLeast(1)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "سوال ${(state.currentIndex + 1).toPersianDigits()} از ${state.questions.size.toPersianDigits()}",
                style = MaterialTheme.typography.titleMedium,
                color = PurplePrimary,
            )
            if (state.isAiGenerated) {
                Surface(
                    shape = CircleShape,
                    color = PurpleContainer,
                ) {
                    Text(
                        text = "طراحی‌شده با هوش مصنوعی",
                        style = MaterialTheme.typography.labelSmall,
                        color = PurplePrimary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }
        }

        LinearProgressIndicator(
            progress = { progress },
            color = PurplePrimary,
            trackColor = PurpleContainer,
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(CircleShape),
        )

        Surface(
            shape = RoundedCornerShape(20.dp),
            color = PureWhite,
            border = BorderStroke(1.dp, OutlineSubtle),
            shadowElevation = 2.dp,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                text = question.question,
                style = MaterialTheme.typography.titleMedium,
                color = InkPrimary,
                modifier = Modifier.padding(18.dp),
            )
        }

        question.options.forEachIndexed { index, optionText ->
            val answered = state.selectedOption != null
            val isChosen = state.selectedOption == index
            val isCorrect = index == question.correctIndex

            val bgColor = when {
                !answered -> PureWhite
                isCorrect -> EmeraldContainer
                isChosen && !isCorrect -> SelectedRedContainer
                else -> PureWhite
            }
            val borderColor = when {
                !answered -> OutlineSubtle
                isCorrect -> EmeraldSuccess
                isChosen && !isCorrect -> SelectedRed
                else -> OutlineSubtle
            }

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 54.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .clickable(enabled = !answered) { onSelectOption(index) }
                    .testTag("quiz_option_$index"),
                shape = RoundedCornerShape(16.dp),
                color = bgColor,
                border = BorderStroke(if (answered && (isCorrect || isChosen)) 2.dp else 1.dp, borderColor),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "${(index + 1).toPersianDigits()})",
                        style = MaterialTheme.typography.labelLarge,
                        color = PurplePrimary,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = optionText,
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkPrimary,
                        modifier = Modifier.weight(1f),
                    )
                    if (answered && isCorrect) {
                        Icon(Icons.Rounded.CheckCircle, "صحیح", tint = EmeraldSuccess)
                    } else if (answered && isChosen && !isCorrect) {
                        Icon(Icons.Rounded.Cancel, "نادرست", tint = SelectedRed)
                    }
                }
            }
        }

        AnimatedVisibility(visible = state.selectedOption != null && question.explanation.isNotBlank()) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = PurpleContainer,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = "پاسخ تشریحی: ${question.explanation}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkPrimary,
                    modifier = Modifier.padding(14.dp),
                )
            }
        }

        if (state.selectedOption != null) {
            Button(
                onClick = onNextQuestion,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PurplePrimary),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .testTag("quiz_next_button"),
            ) {
                Text(
                    text = if (state.currentIndex + 1 < state.questions.size) "سوال بعدی" else "مشاهده نتیجه آزمون",
                    style = MaterialTheme.typography.titleMedium,
                )
            }
        }
    }
}

@Composable
private fun QuizResultContent(
    state: QuizUiState.Finished,
    onReset: () -> Unit,
) {
    val percent = if (state.total > 0) (state.score * 100) / state.total else 0
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = PureWhite,
            border = BorderStroke(1.dp, OutlineSubtle),
            shadowElevation = 4.dp,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Icon(
                    imageVector = Icons.Rounded.EmojiEvents,
                    contentDescription = "نتیجه آزمون",
                    tint = if (percent >= 60) EmeraldSuccess else SelectedRed,
                    modifier = Modifier.size(64.dp),
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    text = "آفرین! آزمون ${state.bookTitle} پایان یافت",
                    style = MaterialTheme.typography.titleLarge,
                    color = InkPrimary,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "${state.score.toPersianDigits()} پاسخ صحیح از ${state.total.toPersianDigits()} سوال (${percent.toPersianDigits()}٪)",
                    style = MaterialTheme.typography.headlineSmall,
                    color = PurplePrimary,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(Modifier.height(20.dp))
                Button(
                    onClick = onReset,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PurplePrimary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 50.dp),
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("شروع آزمون جدید")
                }
            }
        }
    }
}
