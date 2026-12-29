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
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.SwapHoriz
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.CurriculumCatalog
import com.example.data.local.QuizRecordEntity
import com.example.data.local.StudyTaskEntity
import com.example.data.model.BookCategory
import com.example.data.model.Major
import com.example.data.model.Textbook
import com.example.data.model.toPersianDigits
import com.example.ui.components.SectionHeader
import com.example.ui.components.StudyToolCard
import com.example.ui.components.TextbookCoverCard
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberWarm
import com.example.ui.theme.BlueContainer
import com.example.ui.theme.BlueInfo
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.OutlineSubtle
import com.example.ui.theme.PureWhite
import com.example.ui.theme.PurpleBorder
import com.example.ui.theme.PurpleContainer
import com.example.ui.theme.PurpleDark
import com.example.ui.theme.PurplePrimary
import com.example.ui.theme.SelectedRed
import com.example.ui.theme.SelectedRedContainer
import com.example.ui.theme.SoftLavenderBg
import com.example.ui.theme.TealContainer
import com.example.ui.theme.TealScience

@Composable
fun HomeScreen(
    gradeNumber: Int,
    major: Major,
    tasks: List<StudyTaskEntity>,
    quizRecords: List<QuizRecordEntity>,
    onChangeGrade: () -> Unit,
    onOpenAllBooks: () -> Unit,
    onBookClick: (Textbook) -> Unit,
    onOpenSampleExams: () -> Unit,
    onOpenQuiz: () -> Unit,
    onOpenStepByStep: () -> Unit,
    onOpenPlanner: () -> Unit,
    onOpenAiTutor: () -> Unit,
) {
    val gradeBooks = remember(gradeNumber, major) {
        CurriculumCatalog.getBooksFor(gradeNumber, major)
    }
    var selectedCategory by remember(gradeNumber, major) { mutableStateOf(BookCategory.ALL) }
    val filteredBooks = remember(gradeBooks, selectedCategory) {
        if (selectedCategory == BookCategory.ALL) gradeBooks
        else gradeBooks.filter { it.category == selectedCategory }
    }
    val gradeTitle = remember(gradeNumber, major) {
        CurriculumCatalog.formatGradeWithMajor(gradeNumber, major)
    }
    val categories = remember(gradeBooks) {
        val present = gradeBooks.map { it.category }.toSet()
        listOf(BookCategory.ALL) + BookCategory.entries.filter { it != BookCategory.ALL && it in present }
    }

    val pendingTasksCount = tasks.count { !it.isCompleted }
    val latestQuiz = quizRecords.firstOrNull()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(SoftLavenderBg),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Header showing user's grade + change grade button
        item {
            Surface(
                color = PureWhite,
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(PurplePrimary),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.School,
                            contentDescription = "درس‌یار",
                            tint = PureWhite,
                            modifier = Modifier.size(26.dp),
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "سلام به درس‌یار خوش آمدی",
                            style = MaterialTheme.typography.titleLarge,
                            color = InkPrimary,
                        )
                        Text(
                            text = gradeTitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = PurplePrimary,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                    Surface(
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(onClick = onChangeGrade)
                            .testTag("change_grade_button"),
                        shape = RoundedCornerShape(14.dp),
                        color = PurpleContainer,
                        border = BorderStroke(1.dp, PurpleBorder),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.SwapHoriz,
                                contentDescription = "تغییر پایه تحصیلی",
                                tint = PurplePrimary,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "تغییر پایه",
                                style = MaterialTheme.typography.labelMedium,
                                color = PurplePrimary,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }
        }

        // Featured AI Tutor Hero Banner using generated illustration
        item {
            AiTutorHeroCard(
                gradeTitle = gradeTitle,
                onClick = onOpenAiTutor,
                modifier = Modifier.padding(horizontal = 16.dp),
            )
        }

        // Quick Stats Strip
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                QuickStatCard(
                    label = "کتاب‌های پایه",
                    value = "${gradeBooks.size.toPersianDigits()} کتاب",
                    bgColor = PureWhite,
                    accentColor = PurplePrimary,
                    modifier = Modifier.weight(1f),
                    onClick = onOpenAllBooks,
                )
                QuickStatCard(
                    label = "برنامه امروز",
                    value = if (pendingTasksCount == 0) "تکمیل شد" else "${pendingTasksCount.toPersianDigits()} کار مانده",
                    bgColor = PureWhite,
                    accentColor = EmeraldSuccess,
                    modifier = Modifier.weight(1f),
                    onClick = onOpenPlanner,
                )
                QuickStatCard(
                    label = "آخرین آزمون",
                    value = if (latestQuiz == null) "شروع کن" else "${latestQuiz.score.toPersianDigits()}/${latestQuiz.totalQuestions.toPersianDigits()}",
                    bgColor = PureWhite,
                    accentColor = SelectedRed,
                    modifier = Modifier.weight(1f),
                    onClick = onOpenQuiz,
                )
            }
        }

        // Textbooks Section with Category Filter + View All button
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(
                    title = "کتاب‌های درسی شما",
                    actionText = "مشاهده همه",
                    onActionClick = onOpenAllBooks,
                    actionTag = "view_all_books_button",
                )

                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(categories) { category ->
                        val isSelected = selectedCategory == category
                        FilterChip(
                            selected = isSelected,
                            onClick = { selectedCategory = category },
                            label = {
                                Text(
                                    text = category.title,
                                    style = MaterialTheme.typography.labelMedium,
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = SelectedRed,
                                selectedLabelColor = PureWhite,
                                containerColor = PureWhite,
                                labelColor = InkSecondary,
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = isSelected,
                                borderColor = OutlineSubtle,
                                selectedBorderColor = SelectedRed,
                            ),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("home_category_${category.name.lowercase()}"),
                        )
                    }
                }

                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(filteredBooks, key = { it.id }) { book ->
                        TextbookCoverCard(
                            book = book,
                            onClick = { onBookClick(book) },
                            modifier = Modifier.width(146.dp),
                        )
                    }
                }
            }
        }

        // Study Tools Section
        item {
            SectionHeader(title = "ابزارهای مطالعه")
        }

        item {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                StudyToolCard(
                    title = "نمونه سوال امتحانی با جواب",
                    subtitle = "سوالات نوبت اول و دوم همراه با پاسخ تشریحی",
                    icon = Icons.Rounded.Description,
                    iconTint = PurplePrimary,
                    iconBackground = PurpleContainer,
                    onClick = onOpenSampleExams,
                    testTag = "tool_sample_exams",
                )
                StudyToolCard(
                    title = "آزمون چهارگزینه‌ای",
                    subtitle = "تست‌زنی هوشمند و آزمون اختصاصی با هوش مصنوعی",
                    icon = Icons.Rounded.Quiz,
                    iconTint = SelectedRed,
                    iconBackground = SelectedRedContainer,
                    badge = "هوشمند",
                    onClick = onOpenQuiz,
                    testTag = "tool_quiz",
                )
                StudyToolCard(
                    title = "گام‌به‌گام دروس",
                    subtitle = "حل مرحله‌به‌مرحله کار در کلاس و تمرین‌های کتاب",
                    icon = Icons.Rounded.MenuBook,
                    iconTint = TealScience,
                    iconBackground = TealContainer,
                    onClick = onOpenStepByStep,
                    testTag = "tool_step_by_step",
                )
                StudyToolCard(
                    title = "برنامه‌ریزی درسی",
                    subtitle = "چیدمان هفتگی مطالعه و پیگیری پیشرفت روزانه",
                    icon = Icons.Rounded.CalendarMonth,
                    iconTint = AmberWarm,
                    iconBackground = AmberContainer,
                    onClick = onOpenPlanner,
                    testTag = "tool_planner",
                )
                StudyToolCard(
                    title = "معلم هوش مصنوعی",
                    subtitle = "رفع اشکال، آموزش تشریحی و برگزاری امتحان آنلاین",
                    icon = Icons.Rounded.AutoAwesome,
                    iconTint = BlueInfo,
                    iconBackground = BlueContainer,
                    badge = "آنلاین",
                    onClick = onOpenAiTutor,
                    testTag = "tool_ai_tutor",
                )
            }
        }
    }
}

@Composable
private fun AiTutorHeroCard(
    gradeTitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_ai_tutor_banner)
    } else {
        null
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
            .testTag("ai_hero_banner"),
        shape = RoundedCornerShape(22.dp),
        color = PureWhite,
        border = BorderStroke(1.dp, PurpleBorder),
        shadowElevation = 3.dp,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 7.8f),
        ) {
            AsyncImage(
                model = R.drawable.img_ai_tutor_banner,
                contentDescription = "معلم هوش مصنوعی درس‌یار",
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            // Soft RTL right-side scrim for sharp Persian text legibility
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                PureWhite.copy(alpha = 0.05f),
                                PureWhite.copy(alpha = 0.88f),
                            )
                        )
                    ),
            )
            Column(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .fillMaxWidth(0.58f)
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.Center,
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = PurpleContainer,
                ) {
                    Text(
                        text = "معلم خصوصی ۲۴ ساعته",
                        style = MaterialTheme.typography.labelSmall,
                        color = PurpleDark,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "معلم هوش مصنوعی",
                    style = MaterialTheme.typography.titleLarge,
                    color = InkPrimary,
                )
                Text(
                    text = "همراه درسی $gradeTitle",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSecondary,
                )
                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = onClick,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PurplePrimary,
                        contentColor = PureWhite,
                    ),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "شروع گفت‌وگو",
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickStatCard(
    label: String,
    value: String,
    bgColor: androidx.compose.ui.graphics.Color,
    accentColor: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = bgColor,
        border = BorderStroke(1.dp, OutlineSubtle),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                color = accentColor,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = InkSecondary,
                maxLines = 1,
            )
        }
    }
}
