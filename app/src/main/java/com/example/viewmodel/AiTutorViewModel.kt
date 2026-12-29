package com.example.viewmodel

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CurriculumCatalog
import com.example.data.ai.AiTutorRepository
import com.example.data.local.AppDatabase
import com.example.data.local.ChatMessageEntity
import com.example.data.local.ChatSessionEntity
import com.example.data.local.StudyRepository
import com.example.data.model.Major
import com.example.data.model.Textbook
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val TAG = "AiTutorViewModel"

data class TutorLessonContext(
    val gradeNumber: Int = 7,
    val major: Major = Major.NONE,
    val selectedBookId: String? = null, // null = Free ChatGPT-like mode
    val lessonNumber: Int = 1,
)

sealed interface TutorStreamState {
    data object Idle : TutorStreamState
    data object Loading : TutorStreamState
    data class Streaming(val partialText: String) : TutorStreamState
    data class Error(val message: String) : TutorStreamState
}

@OptIn(ExperimentalCoroutinesApi::class)
class AiTutorViewModel(application: Application) : AndroidViewModel(application) {

    private val studyRepo = StudyRepository(AppDatabase.getInstance(application).studyDao())
    private val aiRepo = AiTutorRepository()

    private val _contextState = MutableStateFlow(TutorLessonContext())
    val contextState: StateFlow<TutorLessonContext> = _contextState.asStateFlow()

    private val _currentSessionId = MutableStateFlow<Long?>(null)
    val currentSessionId: StateFlow<Long?> = _currentSessionId.asStateFlow()

    private val _streamState = MutableStateFlow<TutorStreamState>(TutorStreamState.Idle)
    val streamState: StateFlow<TutorStreamState> = _streamState.asStateFlow()

    val sessions: StateFlow<List<ChatSessionEntity>> = studyRepo.allSessions
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList(),
        )

    val messages: StateFlow<List<ChatMessageEntity>> = _currentSessionId
        .flatMapLatest { sessionId ->
            if (sessionId == null) flowOf(emptyList())
            else studyRepo.messagesForSession(sessionId)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList(),
        )

    fun syncInitialContext(
        gradeNumber: Int,
        major: Major,
        preferredBookId: String? = null,
        lesson: Int = 1,
    ) {
        val books = CurriculumCatalog.getBooksFor(gradeNumber, major)
        val matchedBook = preferredBookId?.let { id -> books.firstOrNull { it.id == id } }
        _contextState.value = TutorLessonContext(
            gradeNumber = gradeNumber,
            major = if (gradeNumber >= 10) major else Major.NONE,
            selectedBookId = matchedBook?.id,
            lessonNumber = if (matchedBook != null) lesson.coerceIn(1, matchedBook.lessonCount.coerceAtLeast(1)) else 1,
        )
        if (preferredBookId != null) {
            // Start a fresh focused chat when user jumps from a specific textbook
            _currentSessionId.value = null
            _streamState.value = TutorStreamState.Idle
        }
    }

    fun startNewChat() {
        _currentSessionId.value = null
        _streamState.value = TutorStreamState.Idle
    }

    fun openSession(session: ChatSessionEntity, userMajor: Major) {
        val books = CurriculumCatalog.getBooksFor(session.gradeNumber, userMajor)
        val matchedBook = books.firstOrNull { it.title == session.subjectTitle }
        _contextState.value = TutorLessonContext(
            gradeNumber = session.gradeNumber,
            major = if (session.gradeNumber >= 10) userMajor else Major.NONE,
            selectedBookId = matchedBook?.id,
            lessonNumber = session.lessonNumber.coerceAtLeast(1),
        )
        _currentSessionId.value = session.id
        _streamState.value = TutorStreamState.Idle
    }

    fun deleteSession(sessionId: Long) {
        viewModelScope.launch {
            studyRepo.deleteSession(sessionId)
            if (_currentSessionId.value == sessionId) {
                _currentSessionId.value = null
                _streamState.value = TutorStreamState.Idle
            }
        }
    }

    fun selectGrade(gradeNumber: Int, fallbackMajor: Major) {
        val majorToUse = if (gradeNumber >= 10) {
            if (fallbackMajor == Major.NONE) Major.MATH else fallbackMajor
        } else {
            Major.NONE
        }
        _contextState.value = TutorLessonContext(
            gradeNumber = gradeNumber,
            major = majorToUse,
            selectedBookId = null,
            lessonNumber = 1,
        )
        _streamState.value = TutorStreamState.Idle
    }

    fun selectFreeMode() {
        _contextState.value = _contextState.value.copy(
            selectedBookId = null,
            lessonNumber = 1,
        )
        _streamState.value = TutorStreamState.Idle
    }

    fun selectBook(book: Textbook) {
        _contextState.value = _contextState.value.copy(
            selectedBookId = book.id,
            lessonNumber = 1,
        )
        _streamState.value = TutorStreamState.Idle
    }

    fun selectLesson(lessonNumber: Int) {
        val book = currentBook() ?: return
        _contextState.value = _contextState.value.copy(
            lessonNumber = lessonNumber.coerceIn(1, book.lessonCount.coerceAtLeast(1)),
        )
        _streamState.value = TutorStreamState.Idle
    }

    fun currentBook(): Textbook? {
        val ctx = _contextState.value
        val bookId = ctx.selectedBookId ?: return null
        val books = CurriculumCatalog.getBooksFor(ctx.gradeNumber, ctx.major)
        return books.firstOrNull { it.id == bookId }
    }

    fun clearCurrentChat() {
        val sessionId = _currentSessionId.value ?: return
        viewModelScope.launch {
            studyRepo.clearMessagesForSession(sessionId)
            _streamState.value = TutorStreamState.Idle
        }
    }

    fun dismissError() {
        if (_streamState.value is TutorStreamState.Error) {
            _streamState.value = TutorStreamState.Idle
        }
    }

    fun sendMessage(rawText: String) {
        val text = rawText.trim()
        if (text.isEmpty()) return
        if (_streamState.value is TutorStreamState.Loading || _streamState.value is TutorStreamState.Streaming) return

        val ctx = _contextState.value
        val book = currentBook()
        val gradeInfo = CurriculumCatalog.gradeInfo(ctx.gradeNumber)
        val lessonTitle = book?.lessonTitles?.getOrElse((ctx.lessonNumber - 1).coerceAtLeast(0)) {
            "درس ${ctx.lessonNumber}"
        }
        val subjectLabel = book?.title ?: "گفت‌وگوی آزاد"
        val historySnapshot = messages.value.map { it.role to it.text }

        viewModelScope.launch {
            _streamState.value = TutorStreamState.Loading

            val activeSessionId = _currentSessionId.value ?: run {
                val shortTitle = text.replace("\n", " ").take(36).let {
                    if (text.length > 36) "$it…" else it
                }
                val newId = studyRepo.createSession(
                    title = shortTitle,
                    gradeNumber = ctx.gradeNumber,
                    subjectTitle = subjectLabel,
                    lessonNumber = ctx.lessonNumber,
                )
                _currentSessionId.value = newId
                newId
            }

            if (messages.value.isEmpty()) {
                val shortTitle = text.replace("\n", " ").take(36).let {
                    if (text.length > 36) "$it…" else it
                }
                studyRepo.updateSessionTitle(activeSessionId, shortTitle)
            }

            studyRepo.saveChatMessage(
                sessionId = activeSessionId,
                role = "user",
                text = text,
                grade = ctx.gradeNumber,
                subject = subjectLabel,
                lesson = ctx.lessonNumber,
            )

            try {
                val reply = aiRepo.sendTutorMessageStream(
                    gradeName = gradeInfo.name,
                    major = ctx.major,
                    subjectTitle = book?.title,
                    lessonNumber = ctx.lessonNumber,
                    lessonTitle = lessonTitle,
                    history = historySnapshot,
                    userMessage = text,
                    onPartialText = { partial ->
                        _streamState.value = TutorStreamState.Streaming(partial)
                    },
                )

                if (reply.isNotBlank()) {
                    studyRepo.saveChatMessage(
                        sessionId = activeSessionId,
                        role = "model",
                        text = reply,
                        grade = ctx.gradeNumber,
                        subject = subjectLabel,
                        lesson = ctx.lessonNumber,
                    )
                    _streamState.value = TutorStreamState.Idle
                } else {
                    _streamState.value = TutorStreamState.Error("پاسخ هوش مصنوعی خالی بود. لطفاً دوباره بپرسید.")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI tutor timed out", e)
                _streamState.value = TutorStreamState.Error("زمان پاسخ‌گویی به پایان رسید. لطفاً دوباره تلاش کنید.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI tutor call failed", e)
                _streamState.value = TutorStreamState.Error(
                    e.localizedMessage ?: "خطا در ارتباط با هوش مصنوعی. لطفاً اتصال اینترنت را بررسی کنید."
                )
            }
        }
    }
}
