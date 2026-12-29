package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AddComment
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.CurriculumCatalog
import com.example.data.local.ChatMessageEntity
import com.example.data.local.ChatSessionEntity
import com.example.data.model.Major
import com.example.data.model.Textbook
import com.example.data.model.toPersianDigits
import com.example.ui.components.ChatMarkdownText
import com.example.ui.components.DarsYarTopBar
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
import com.example.ui.theme.SurfaceLavender
import com.example.ui.theme.TealContainer
import com.example.ui.theme.TealScience
import com.example.viewmodel.TutorLessonContext
import com.example.viewmodel.TutorStreamState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiTutorScreen(
    contextState: TutorLessonContext,
    userMajor: Major,
    sessions: List<ChatSessionEntity>,
    currentSessionId: Long?,
    messages: List<ChatMessageEntity>,
    streamState: TutorStreamState,
    showBackButton: Boolean,
    onBack: () -> Unit,
    onStartNewChat: () -> Unit,
    onOpenSession: (ChatSessionEntity) -> Unit,
    onDeleteSession: (Long) -> Unit,
    onSelectGrade: (Int, Major) -> Unit,
    onSelectFreeMode: () -> Unit,
    onSelectBook: (Textbook) -> Unit,
    onSelectLesson: (Int) -> Unit,
    onSendMessage: (String) -> Unit,
    onDismissError: () -> Unit,
    onOpenAiPlanGenerator: () -> Unit,
    onLaunchInteractiveAiQuiz: (Textbook, Int) -> Unit,
) {
    val context = LocalContext.current
    val books = remember(contextState.gradeNumber, contextState.major) {
        CurriculumCatalog.getBooksFor(contextState.gradeNumber, contextState.major)
    }
    val selectedBook = remember(books, contextState.selectedBookId) {
        contextState.selectedBookId?.let { id -> books.firstOrNull { it.id == id } }
    }
    val lessonTitle = remember(selectedBook, contextState.lessonNumber) {
        selectedBook?.lessonTitles?.getOrElse((contextState.lessonNumber - 1).coerceAtLeast(0)) {
            "درس ${contextState.lessonNumber.toPersianDigits()}"
        }
    }

    var inputText by remember { mutableStateOf("") }
    var showGradeMenu by remember { mutableStateOf(false) }
    var showBookMenu by remember { mutableStateOf(false) }
    var showLessonMenu by remember { mutableStateOf(false) }
    var showHistorySheet by remember { mutableStateOf(false) }

    val listState = rememberLazyListState()
    val isBusy = streamState is TutorStreamState.Loading || streamState is TutorStreamState.Streaming

    val copyToClipboard: (String) -> Unit = { text ->
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("DarsYar AI", text))
        Toast.makeText(context, "متن پاسخ کپی شد", Toast.LENGTH_SHORT).show()
    }

    LaunchedEffect(messages.size, streamState) {
        val totalItems = messages.size + if (streamState is TutorStreamState.Streaming || streamState is TutorStreamState.Loading) 1 else 0
        if (totalItems > 0) {
            listState.animateScrollToItem(totalItems - 1)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PureWhite)
            .imePadding(),
    ) {
        DarsYarTopBar(
            title = "معلم هوش مصنوعی",
            subtitle = if (selectedBook != null) {
                "${selectedBook.title} • درس ${contextState.lessonNumber.toPersianDigits()}"
            } else {
                "گفت‌وگوی آزاد • پایه ${contextState.gradeNumber.toPersianDigits()}"
            },
            onBackClick = if (showBackButton) onBack else null,
            trailing = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { showHistorySheet = true },
                        modifier = Modifier.testTag("chat_history_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.History,
                            contentDescription = "تاریخچه گفت‌وگوها",
                            tint = InkSecondary,
                        )
                    }
                    IconButton(
                        onClick = onStartNewChat,
                        modifier = Modifier.testTag("new_chat_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AddComment,
                            contentDescription = "گفت‌وگوی جدید",
                            tint = PurplePrimary,
                        )
                    }
                }
            },
        )

        // Compact ChatGPT Context Bar: Grade | Mode/Book | Lesson (optional)
        Surface(
            color = SoftLavenderBg,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Box(modifier = Modifier.weight(0.9f)) {
                    CompactSelectorPill(
                        label = "پایه ${contextState.gradeNumber.toPersianDigits()}",
                        onClick = { showGradeMenu = true },
                        testTag = "tutor_grade_selector",
                    )
                    DropdownMenu(
                        expanded = showGradeMenu,
                        onDismissRequest = { showGradeMenu = false },
                        containerColor = PureWhite,
                    ) {
                        CurriculumCatalog.allGrades.forEach { g ->
                            DropdownMenuItem(
                                text = { Text(g.name) },
                                onClick = {
                                    showGradeMenu = false
                                    onSelectGrade(g.number, userMajor)
                                },
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1.35f)) {
                    CompactSelectorPill(
                        label = selectedBook?.title ?: "گفت‌وگوی آزاد",
                        highlighted = selectedBook == null,
                        onClick = { showBookMenu = true },
                        testTag = "tutor_book_selector",
                    )
                    DropdownMenu(
                        expanded = showBookMenu,
                        onDismissRequest = { showBookMenu = false },
                        containerColor = PureWhite,
                    ) {
                        DropdownMenuItem(
                            text = { Text("گفت‌وگوی آزاد (مثل ChatGPT)", fontWeight = FontWeight.Bold, color = PurplePrimary) },
                            onClick = {
                                showBookMenu = false
                                onSelectFreeMode()
                            },
                        )
                        books.forEach { book ->
                            DropdownMenuItem(
                                text = { Text(book.title) },
                                onClick = {
                                    showBookMenu = false
                                    onSelectBook(book)
                                },
                            )
                        }
                    }
                }

                AnimatedVisibility(visible = selectedBook != null) {
                    Box(modifier = Modifier.width(88.dp)) {
                        CompactSelectorPill(
                            label = "درس ${contextState.lessonNumber.toPersianDigits()}",
                            onClick = { showLessonMenu = true },
                            testTag = "tutor_lesson_selector",
                        )
                        DropdownMenu(
                            expanded = showLessonMenu,
                            onDismissRequest = { showLessonMenu = false },
                            containerColor = PureWhite,
                        ) {
                            val count = selectedBook?.lessonCount ?: 1
                            (1..count).forEach { lessonNum ->
                                val title = selectedBook?.lessonTitles?.getOrNull(lessonNum - 1).orEmpty()
                                DropdownMenuItem(
                                    text = { Text("درس ${lessonNum.toPersianDigits()}: $title", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                    onClick = {
                                        showLessonMenu = false
                                        onSelectLesson(lessonNum)
                                    },
                                )
                            }
                        }
                    }
                }
            }
        }

        // ChatGPT-style Conversation Stream
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .background(PureWhite),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            if (messages.isEmpty() && streamState is TutorStreamState.Idle) {
                item {
                    ChatWelcomeState(
                        selectedBook = selectedBook,
                        lessonNumber = contextState.lessonNumber,
                        lessonTitle = lessonTitle,
                        onOpenAiPlan = onOpenAiPlanGenerator,
                        onPromptClick = { onSendMessage(it) },
                        onLaunchQuiz = {
                            val targetBook = selectedBook ?: books.firstOrNull()
                            if (targetBook != null) {
                                onLaunchInteractiveAiQuiz(targetBook, contextState.lessonNumber)
                            }
                        },
                    )
                }
            }

            items(messages, key = { it.id }) { msg ->
                if (msg.role == "user") {
                    UserChatBubble(text = msg.text)
                } else {
                    AiEditorialMessage(
                        text = msg.text,
                        isStreaming = false,
                        onCopy = { copyToClipboard(msg.text) },
                        onOpenAiPlan = onOpenAiPlanGenerator,
                    )
                }
            }

            when (streamState) {
                is TutorStreamState.Loading -> item {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(vertical = 4.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(PurplePrimary),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = PureWhite,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                        CircularProgressIndicator(
                            color = PurplePrimary,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = "در حال نوشتن پاسخ...",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSecondary,
                        )
                    }
                }

                is TutorStreamState.Streaming -> item {
                    AiEditorialMessage(
                        text = streamState.partialText,
                        isStreaming = true,
                        onCopy = { copyToClipboard(streamState.partialText) },
                        onOpenAiPlan = onOpenAiPlanGenerator,
                    )
                }

                is TutorStreamState.Error -> item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = SelectedRedContainer,
                        border = BorderStroke(1.dp, SelectedRed),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = "خطا در دریافت پاسخ",
                                style = MaterialTheme.typography.titleSmall,
                                color = SelectedRed,
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = streamState.message,
                                style = MaterialTheme.typography.bodySmall,
                                color = InkPrimary,
                            )
                            TextButton(
                                onClick = onDismissError,
                                modifier = Modifier.heightIn(min = 48.dp),
                            ) {
                                Text("بستن", color = SelectedRed)
                            }
                        }
                    }
                }

                TutorStreamState.Idle -> Unit
            }
        }

        // Quick Action Shortcuts Bar right above input (compact)
        if (messages.isNotEmpty()) {
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(PureWhite)
                    .padding(top = 4.dp),
                contentPadding = PaddingValues(horizontal = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                item {
                    AssistChip(
                        onClick = onOpenAiPlanGenerator,
                        enabled = !isBusy,
                        leadingIcon = { Icon(Icons.Rounded.CalendarMonth, null, tint = PurplePrimary, modifier = Modifier.size(16.dp)) },
                        label = { Text("ساخت برنامه هفتگی") },
                        colors = AssistChipDefaults.assistChipColors(containerColor = PurpleContainer),
                        modifier = Modifier.heightIn(min = 48.dp),
                    )
                }
                item {
                    AssistChip(
                        onClick = { onSendMessage("لطفاً همین موضوع را ساده‌تر و با یک مثال روزمره توضیح بده.") },
                        enabled = !isBusy,
                        label = { Text("توضیح ساده‌تر") },
                        colors = AssistChipDefaults.assistChipColors(containerColor = SoftLavenderBg),
                        modifier = Modifier.heightIn(min = 48.dp),
                    )
                }
                item {
                    AssistChip(
                        onClick = { onSendMessage("از این مبحث یک امتحان کوتاه تشریحی با بارم‌بندی برگزار کن.") },
                        enabled = !isBusy,
                        label = { Text("برگزاری امتحان") },
                        colors = AssistChipDefaults.assistChipColors(containerColor = SelectedRedContainer),
                        modifier = Modifier.heightIn(min = 48.dp),
                    )
                }
            }
        }

        // ChatGPT-style Bottom Pill Input Bar
        Surface(
            color = PureWhite,
            shadowElevation = 4.dp,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.Bottom,
            ) {
                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    placeholder = { Text("هر سوالی داری بپرس...", color = InkMuted) },
                    maxLines = 4,
                    shape = RoundedCornerShape(24.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PurplePrimary,
                        unfocusedBorderColor = OutlineSubtle,
                        focusedContainerColor = SoftLavenderBg,
                        unfocusedContainerColor = SurfaceLavender.copy(alpha = 0.65f),
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("tutor_message_input"),
                )
                Spacer(Modifier.width(8.dp))
                Surface(
                    shape = CircleShape,
                    color = if (inputText.isNotBlank() && !isBusy) PurplePrimary else OutlineSubtle,
                    modifier = Modifier.size(48.dp),
                ) {
                    IconButton(
                        onClick = {
                            if (inputText.isNotBlank() && !isBusy) {
                                val toSend = inputText
                                inputText = ""
                                onSendMessage(toSend)
                            }
                        },
                        enabled = inputText.isNotBlank() && !isBusy,
                        modifier = Modifier.testTag("tutor_send_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Send,
                            contentDescription = "ارسال پیام",
                            tint = if (inputText.isNotBlank() && !isBusy) PureWhite else InkMuted,
                        )
                    }
                }
            }
        }
    }

    if (showHistorySheet) {
        ModalBottomSheet(
            onDismissRequest = { showHistorySheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = PureWhite,
        ) {
            ChatHistorySheetContent(
                sessions = sessions,
                currentSessionId = currentSessionId,
                onNewChat = {
                    showHistorySheet = false
                    onStartNewChat()
                },
                onSelectSession = { session ->
                    showHistorySheet = false
                    onOpenSession(session)
                },
                onDeleteSession = onDeleteSession,
            )
        }
    }
}

@Composable
private fun ChatWelcomeState(
    selectedBook: Textbook?,
    lessonNumber: Int,
    lessonTitle: String?,
    onOpenAiPlan: () -> Unit,
    onPromptClick: (String) -> Unit,
    onLaunchQuiz: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 18.dp, bottom = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .size(62.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(PurpleContainer),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Rounded.AutoAwesome,
                contentDescription = null,
                tint = PurplePrimary,
                modifier = Modifier.size(34.dp),
            )
        }
        Text(
            text = "چطور می‌توانم کمکت کنم؟",
            style = MaterialTheme.typography.headlineSmall,
            color = InkPrimary,
            textAlign = TextAlign.Center,
        )
        Text(
            text = if (selectedBook != null) {
                "متمرکز روی ${selectedBook.title} • درس ${lessonNumber.toPersianDigits()} (${lessonTitle.orEmpty()})"
            } else {
                "دقیقاً مثل ChatGPT هر سوال درسی، علمی یا مشاوره‌ای بپرس یا بخواه برات برنامه بریزم!"
            },
            style = MaterialTheme.typography.bodySmall,
            color = InkSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 16.dp),
        )

        Spacer(Modifier.height(6.dp))

        StarterPromptCard(
            title = "برام برنامه هفتگی درسی بچین",
            subtitle = "تنظیم ساعت روزانه، درس‌های اولویت‌دار و ذخیره در برنامه‌ریزی",
            icon = Icons.Rounded.CalendarMonth,
            iconTint = PurplePrimary,
            iconBg = PurpleContainer,
            onClick = onOpenAiPlan,
            testTag = "starter_ai_plan",
        )
        StarterPromptCard(
            title = if (selectedBook != null) {
                "توضیح کامل و ساده درس ${lessonNumber.toPersianDigits()} (${lessonTitle.orEmpty()})"
            } else {
                "بهترین روش درس خواندن و مرور شب امتحان چیه؟"
            },
            subtitle = "پاسخ روان، ساختاریافته و مرحله‌به‌مرحله",
            icon = Icons.Rounded.MenuBook,
            iconTint = TealScience,
            iconBg = TealContainer,
            onClick = {
                if (selectedBook != null) {
                    onPromptClick("لطفاً درس ${lessonNumber.toPersianDigits()} (${lessonTitle.orEmpty()}) از کتاب ${selectedBook.title} را به زبان ساده، کامل و ساختاریافته آموزش بده.")
                } else {
                    onPromptClick("بهترین روش درس خواندن، خلاصه‌نویسی و مرور شب امتحان برای دانش‌آموزان ایرانی چیه؟")
                }
            },
            testTag = "starter_explain",
        )
        StarterPromptCard(
            title = "از من یک آزمون چهارگزینه‌ای بگیر",
            subtitle = "طراحی سوالات هوشمند و محاسبه نمره نهایی",
            icon = Icons.Rounded.Quiz,
            iconTint = SelectedRed,
            iconBg = SelectedRedContainer,
            onClick = onLaunchQuiz,
            testTag = "starter_quiz",
        )
    }
}

@Composable
private fun StarterPromptCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    iconTint: Color,
    iconBg: Color,
    onClick: () -> Unit,
    testTag: String,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(16.dp),
        color = SoftLavenderBg,
        border = BorderStroke(1.dp, OutlineSubtle),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(iconBg),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = InkPrimary,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSecondary,
                )
            }
        }
    }
}

@Composable
private fun UserChatBubble(text: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Start,
    ) {
        Surface(
            shape = RoundedCornerShape(
                topStart = 20.dp,
                topEnd = 20.dp,
                bottomStart = 6.dp,
                bottomEnd = 20.dp,
            ),
            color = PurplePrimary,
            modifier = Modifier.widthIn(max = 300.dp),
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium,
                color = PureWhite,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            )
        }
    }
}

@Composable
private fun AiEditorialMessage(
    text: String,
    isStreaming: Boolean,
    onCopy: () -> Unit,
    onOpenAiPlan: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(PurplePrimary),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = "درس‌یار هوشمند",
                    tint = PureWhite,
                    modifier = Modifier.size(16.dp),
                )
            }
            Spacer(Modifier.width(8.dp))
            Text(
                text = "درس‌یار هوشمند",
                style = MaterialTheme.typography.labelLarge,
                color = InkPrimary,
                fontWeight = FontWeight.Bold,
            )
            if (isStreaming) {
                Spacer(Modifier.width(8.dp))
                CircularProgressIndicator(
                    color = PurplePrimary,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(12.dp),
                )
            }
        }

        ChatMarkdownText(
            markdown = text,
            textColor = InkPrimary,
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 4.dp, end = 4.dp),
        )

        if (!isStreaming) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TextButton(
                    onClick = onCopy,
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ContentCopy,
                        contentDescription = "کپی پاسخ",
                        tint = InkSecondary,
                        modifier = Modifier.size(15.dp),
                    )
                    Spacer(Modifier.width(4.dp))
                    Text("کپی", style = MaterialTheme.typography.labelSmall, color = InkSecondary)
                }

                if (text.contains("برنامه") || text.contains("شنبه")) {
                    TextButton(
                        onClick = onOpenAiPlan,
                        modifier = Modifier.heightIn(min = 48.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CalendarMonth,
                            contentDescription = "ثبت برنامه هفتگی",
                            tint = PurplePrimary,
                            modifier = Modifier.size(15.dp),
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            "ثبت در برنامه‌ریزی",
                            style = MaterialTheme.typography.labelSmall,
                            color = PurplePrimary,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CompactSelectorPill(
    label: String,
    highlighted: Boolean = false,
    onClick: () -> Unit,
    testTag: String,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = if (highlighted) PurpleContainer else PureWhite,
        border = BorderStroke(1.dp, if (highlighted) PurplePrimary else PurpleBorder),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .testTag(testTag),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = PurplePrimary,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Icon(
                imageVector = Icons.Rounded.ExpandMore,
                contentDescription = null,
                tint = PurplePrimary,
                modifier = Modifier.size(16.dp),
            )
        }
    }
}

@Composable
private fun ChatHistorySheetContent(
    sessions: List<ChatSessionEntity>,
    currentSessionId: Long?,
    onNewChat: () -> Unit,
    onSelectSession: (ChatSessionEntity) -> Unit,
    onDeleteSession: (Long) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "تاریخچه گفت‌وگوها",
                style = MaterialTheme.typography.titleLarge,
                color = InkPrimary,
            )
            TextButton(
                onClick = onNewChat,
                modifier = Modifier.heightIn(min = 48.dp),
            ) {
                Icon(Icons.Rounded.AddComment, null, tint = PurplePrimary, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text("گفت‌وگوی جدید", color = PurplePrimary)
            }
        }

        if (sessions.isEmpty()) {
            Text(
                text = "هنوز گفت‌وگویی ذخیره نشده است.",
                style = MaterialTheme.typography.bodyMedium,
                color = InkSecondary,
                modifier = Modifier.padding(vertical = 24.dp),
            )
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 24.dp),
                modifier = Modifier.heightIn(max = 380.dp),
            ) {
                items(sessions, key = { it.id }) { session ->
                    val isActive = session.id == currentSessionId
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onSelectSession(session) },
                        shape = RoundedCornerShape(14.dp),
                        color = if (isActive) PurpleContainer else SoftLavenderBg,
                        border = BorderStroke(1.dp, if (isActive) PurplePrimary else OutlineSubtle),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ChatBubbleOutline,
                                contentDescription = null,
                                tint = PurplePrimary,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = session.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = InkPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = "پایه ${session.gradeNumber.toPersianDigits()} • ${session.subjectTitle}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = InkSecondary,
                                )
                            }
                            IconButton(onClick = { onDeleteSession(session.id) }) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = "حذف گفت‌وگو",
                                    tint = SelectedRed,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
