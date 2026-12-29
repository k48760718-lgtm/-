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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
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
import com.example.data.model.BookCategory
import com.example.data.model.Major
import com.example.data.model.Textbook
import com.example.data.model.toPersianDigits
import com.example.ui.components.DarsYarTopBar
import com.example.ui.components.TextbookCoverCard
import com.example.ui.theme.InkMuted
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
import com.example.ui.theme.TealContainer
import com.example.ui.theme.TealScience

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BooksCatalogScreen(
    gradeNumber: Int,
    major: Major,
    showBackButton: Boolean,
    onBack: () -> Unit,
    onOpenStepByStep: (Textbook, Int) -> Unit,
    onOpenSampleExams: () -> Unit,
    onOpenQuizForBook: (Textbook) -> Unit,
    onAskAiTutor: (Textbook, Int) -> Unit,
) {
    var searchQuery by remember { mutableStateOf("") }
    var showOnlyMyGrade by remember { mutableStateOf(true) }
    var selectedCategory by remember { mutableStateOf(BookCategory.ALL) }
    var selectedBook by remember { mutableStateOf<Textbook?>(null) }

    val baseBooks = remember(showOnlyMyGrade, gradeNumber, major) {
        if (showOnlyMyGrade) CurriculumCatalog.getBooksFor(gradeNumber, major)
        else CurriculumCatalog.getAllBooks()
    }

    val displayedBooks = remember(baseBooks, searchQuery, selectedCategory) {
        baseBooks.filter { book ->
            (selectedCategory == BookCategory.ALL || book.category == selectedCategory) &&
                (searchQuery.isBlank() || book.title.contains(searchQuery.trim(), ignoreCase = true))
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SoftLavenderBg),
    ) {
        DarsYarTopBar(
            title = "کتاب‌های درسی",
            subtitle = if (showOnlyMyGrade) CurriculumCatalog.formatGradeWithMajor(gradeNumber, major) else "تمام پایه‌های اول تا دوازدهم",
            onBackClick = if (showBackButton) onBack else null,
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(PureWhite)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("جست‌وجوی نام کتاب...") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = "جستجو",
                        tint = PurplePrimary,
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "پاک کردن",
                                tint = InkMuted,
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PurplePrimary,
                    unfocusedBorderColor = OutlineSubtle,
                    focusedContainerColor = SoftLavenderBg,
                    unfocusedContainerColor = SoftLavenderBg,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("books_search_input"),
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = showOnlyMyGrade,
                    onClick = { showOnlyMyGrade = true },
                    label = { Text("پایه من (${gradeNumber.toPersianDigits()})") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = PurplePrimary,
                        selectedLabelColor = PureWhite,
                    ),
                    modifier = Modifier.heightIn(min = 48.dp),
                )
                FilterChip(
                    selected = !showOnlyMyGrade,
                    onClick = { showOnlyMyGrade = false },
                    label = { Text("همه پایه‌ها (۱ تا ۱۲)") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = PurplePrimary,
                        selectedLabelColor = PureWhite,
                    ),
                    modifier = Modifier.heightIn(min = 48.dp),
                )
            }

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(BookCategory.entries) { category ->
                    val isSelected = selectedCategory == category
                    FilterChip(
                        selected = isSelected,
                        onClick = { selectedCategory = category },
                        label = { Text(category.title, style = MaterialTheme.typography.labelMedium) },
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
                        modifier = Modifier.heightIn(min = 48.dp),
                    )
                }
            }
        }

        if (displayedBooks.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "کتابی با این فیلتر پیدا نشد.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = InkSecondary,
                )
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 152.dp),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f),
            ) {
                items(displayedBooks, key = { it.id }) { book ->
                    TextbookCoverCard(
                        book = book,
                        onClick = { selectedBook = book },
                    )
                }
            }
        }
    }

    selectedBook?.let { book ->
        ModalBottomSheet(
            onDismissRequest = { selectedBook = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = PureWhite,
        ) {
            BookDetailSheetContent(
                book = book,
                onOpenStepByStep = { lesson ->
                    selectedBook = null
                    onOpenStepByStep(book, lesson)
                },
                onOpenSampleExams = {
                    selectedBook = null
                    onOpenSampleExams()
                },
                onOpenQuiz = {
                    selectedBook = null
                    onOpenQuizForBook(book)
                },
                onAskAi = { lesson ->
                    selectedBook = null
                    onAskAiTutor(book, lesson)
                },
            )
        }
    }
}

@Composable
fun BookDetailSheetContent(
    book: Textbook,
    onOpenStepByStep: (Int) -> Unit,
    onOpenSampleExams: () -> Unit,
    onOpenQuiz: () -> Unit,
    onAskAi: (Int) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = book.title,
            style = MaterialTheme.typography.headlineSmall,
            color = InkPrimary,
        )
        Text(
            text = "پایه ${book.gradeNumber.toPersianDigits()} • ${book.category.title} • ${book.lessonCount.toPersianDigits()} درس",
            style = MaterialTheme.typography.labelLarge,
            color = PurplePrimary,
        )
        Text(
            text = book.summary,
            style = MaterialTheme.typography.bodyMedium,
            color = InkSecondary,
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            QuickActionButton(
                label = "گام‌به‌گام",
                icon = Icons.Rounded.MenuBook,
                bgColor = TealContainer,
                tint = TealScience,
                onClick = { onOpenStepByStep(1) },
                modifier = Modifier.weight(1f),
            )
            QuickActionButton(
                label = "نمونه سوال",
                icon = Icons.Rounded.Description,
                bgColor = PurpleContainer,
                tint = PurplePrimary,
                onClick = onOpenSampleExams,
                modifier = Modifier.weight(1f),
            )
            QuickActionButton(
                label = "آزمون",
                icon = Icons.Rounded.Quiz,
                bgColor = SelectedRedContainer,
                tint = SelectedRed,
                onClick = onOpenQuiz,
                modifier = Modifier.weight(1f),
            )
        }

        Button(
            onClick = { onAskAi(1) },
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = PurplePrimary),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 50.dp)
                .testTag("sheet_ask_ai_button"),
        ) {
            Icon(
                imageVector = Icons.Rounded.AutoAwesome,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(8.dp))
            Text("پرسش از معلم هوش مصنوعی درباره این کتاب")
        }

        Spacer(Modifier.height(4.dp))
        Text(
            text = "فهرست درس‌ها (برای شروع سریع روی هر درس بزنید)",
            style = MaterialTheme.typography.titleSmall,
            color = InkPrimary,
        )

        book.lessonTitles.forEachIndexed { index, lessonTitle ->
            val lessonNum = index + 1
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onAskAi(lessonNum) },
                shape = RoundedCornerShape(12.dp),
                color = SoftLavenderBg,
                border = BorderStroke(1.dp, OutlineSubtle),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = PurplePrimary,
                    ) {
                        Text(
                            text = lessonNum.toPersianDigits(),
                            style = MaterialTheme.typography.labelMedium,
                            color = PureWhite,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = lessonTitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkPrimary,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = "پرسش",
                        style = MaterialTheme.typography.labelSmall,
                        color = PurplePrimary,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
        Spacer(Modifier.height(20.dp))
    }
}

@Composable
private fun QuickActionButton(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    bgColor: androidx.compose.ui.graphics.Color,
    tint: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .heightIn(min = 60.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = bgColor,
        border = BorderStroke(1.dp, PurpleBorder.copy(alpha = 0.5f)),
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = tint,
                modifier = Modifier.size(20.dp),
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = InkPrimary,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
            )
        }
    }
}
