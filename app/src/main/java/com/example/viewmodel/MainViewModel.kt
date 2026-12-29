package com.example.viewmodel

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CurriculumCatalog
import com.example.data.CurriculumContentProvider
import com.example.data.ai.AiTutorRepository
import com.example.data.ai.GeneratedStudyPlan
import com.example.data.local.AppDatabase
import com.example.data.local.QuizRecordEntity
import com.example.data.local.StudyRepository
import com.example.data.local.StudyTaskEntity
import com.example.data.local.UserPreferencesRepository
import com.example.data.local.UserProfileState
import com.example.data.model.Major
import com.example.data.model.QuizQuestion
import com.example.data.model.Textbook
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val TAG = "MainViewModel"

sealed interface QuizUiState {
    data object Idle : QuizUiState
    data object LoadingAi : QuizUiState
    data class Active(
        val bookTitle: String,
        val lessonNumber: Int?,
        val questions: List<QuizQuestion>,
        val isAiGenerated: Boolean,
        val currentIndex: Int = 0,
        val selectedOption: Int? = null,
        val correctCount: Int = 0,
    ) : QuizUiState

    data class Finished(
        val bookTitle: String,
        val score: Int,
        val total: Int,
        val isAiGenerated: Boolean,
    ) : QuizUiState

    data class Error(val message: String) : QuizUiState
}

sealed interface AiPlanUiState {
    data object Idle : AiPlanUiState
    data object Generating : AiPlanUiState
    data class Preview(val plan: GeneratedStudyPlan) : AiPlanUiState
    data class Error(val message: String) : AiPlanUiState
}

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val prefsRepo = UserPreferencesRepository(application)
    private val studyRepo = StudyRepository(AppDatabase.getInstance(application).studyDao())
    private val aiRepo = AiTutorRepository()

    val userProfile: StateFlow<UserProfileState?> = prefsRepo.userProfile
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = null,
        )

    val studyTasks: StateFlow<List<StudyTaskEntity>> = studyRepo.allTasks
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList(),
        )

    val quizRecords: StateFlow<List<QuizRecordEntity>> = studyRepo.quizRecords
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList(),
        )

    private val _quizState = MutableStateFlow<QuizUiState>(QuizUiState.Idle)
    val quizState: StateFlow<QuizUiState> = _quizState.asStateFlow()

    private val _aiPlanState = MutableStateFlow<AiPlanUiState>(AiPlanUiState.Idle)
    val aiPlanState: StateFlow<AiPlanUiState> = _aiPlanState.asStateFlow()

    fun saveGradeSelection(gradeNumber: Int, major: Major, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            prefsRepo.saveGradeSelection(gradeNumber, major)
            onDone()
        }
    }

    fun addStudyTask(
        title: String,
        subject: String,
        dayOfWeek: String,
        durationMinutes: Int,
        gradeNumber: Int,
    ) {
        if (title.isBlank()) return
        viewModelScope.launch {
            studyRepo.addTask(
                title = title,
                subject = subject.ifBlank { "مطالعه عمومی" },
                dayOfWeek = dayOfWeek,
                durationMinutes = durationMinutes,
                gradeNumber = gradeNumber,
            )
        }
    }

    fun generateAiStudyPlan(
        gradeNumber: Int,
        major: Major,
        dailyHours: Int,
        goal: String,
        prioritySubjects: List<String>,
        extraNotes: String,
    ) {
        val gradeName = CurriculumCatalog.gradeInfo(gradeNumber).name
        val allSubjects = CurriculumCatalog.getBooksFor(gradeNumber, major).map { it.title }
        viewModelScope.launch {
            _aiPlanState.value = AiPlanUiState.Generating
            try {
                val plan = aiRepo.generateWeeklyStudyPlan(
                    gradeName = gradeName,
                    major = major,
                    dailyHours = dailyHours,
                    goal = goal,
                    prioritySubjects = prioritySubjects,
                    allAvailableSubjects = allSubjects,
                    extraNotes = extraNotes,
                )
                if (plan.tasks.isEmpty()) {
                    _aiPlanState.value = AiPlanUiState.Error("برنامه‌ای ساخته نشد. لطفاً دوباره تلاش کنید.")
                } else {
                    _aiPlanState.value = AiPlanUiState.Preview(plan)
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI study plan timed out", e)
                _aiPlanState.value = AiPlanUiState.Error("زمان ساخت برنامه به پایان رسید. لطفاً دوباره تلاش کنید.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Failed to generate AI study plan", e)
                _aiPlanState.value = AiPlanUiState.Error(
                    e.localizedMessage ?: "خطا در ارتباط با هوش مصنوعی. لطفاً اتصال اینترنت را بررسی کنید."
                )
            }
        }
    }

    fun applyGeneratedStudyPlan(
        gradeNumber: Int,
        replacePending: Boolean,
        onApplied: () -> Unit = {},
    ) {
        val preview = _aiPlanState.value as? AiPlanUiState.Preview ?: return
        viewModelScope.launch {
            val entities = preview.plan.tasks.map { draft ->
                StudyTaskEntity(
                    title = draft.title,
                    subject = draft.subject,
                    dayOfWeek = draft.dayOfWeek,
                    durationMinutes = draft.durationMinutes,
                    gradeNumber = gradeNumber,
                )
            }
            studyRepo.addTasksBatch(
                tasks = entities,
                replacePendingForGrade = if (replacePending) gradeNumber else null,
            )
            _aiPlanState.value = AiPlanUiState.Idle
            onApplied()
        }
    }

    fun resetAiPlanState() {
        _aiPlanState.value = AiPlanUiState.Idle
    }

    fun toggleStudyTask(id: Long, completed: Boolean) {
        viewModelScope.launch {
            studyRepo.toggleTask(id, completed)
        }
    }

    fun deleteStudyTask(id: Long) {
        viewModelScope.launch {
            studyRepo.deleteTask(id)
        }
    }

    fun startBuiltInQuiz(book: Textbook) {
        val questions = CurriculumContentProvider.builtInQuizFor(book)
        _quizState.value = QuizUiState.Active(
            bookTitle = book.title,
            lessonNumber = null,
            questions = questions,
            isAiGenerated = false,
        )
    }

    fun startAiQuiz(
        gradeNumber: Int,
        major: Major,
        book: Textbook,
        lessonNumber: Int,
        questionCount: Int = 5,
    ) {
        val gradeName = CurriculumCatalog.gradeInfo(gradeNumber).name
        val lessonTitle = book.lessonTitles.getOrElse((lessonNumber - 1).coerceAtLeast(0)) { "درس $lessonNumber" }
        viewModelScope.launch {
            _quizState.value = QuizUiState.LoadingAi
            try {
                val questions = aiRepo.generateStructuredQuiz(
                    gradeName = gradeName,
                    major = major,
                    subjectTitle = book.title,
                    lessonNumber = lessonNumber,
                    lessonTitle = lessonTitle,
                    questionCount = questionCount,
                )
                if (questions.isEmpty()) {
                    _quizState.value = QuizUiState.Error("آزمون مناسبی تولید نشد. لطفاً دوباره تلاش کنید.")
                } else {
                    _quizState.value = QuizUiState.Active(
                        bookTitle = book.title,
                        lessonNumber = lessonNumber,
                        questions = questions,
                        isAiGenerated = true,
                    )
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI quiz generation timed out", e)
                _quizState.value = QuizUiState.Error("زمان تولید آزمون به پایان رسید. لطفاً دوباره تلاش کنید.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Failed to generate AI quiz", e)
                _quizState.value = QuizUiState.Error(
                    e.localizedMessage ?: "خطا در ارتباط با معلم هوش مصنوعی."
                )
            }
        }
    }

    fun selectQuizOption(optionIndex: Int) {
        val active = _quizState.value as? QuizUiState.Active ?: return
        if (active.selectedOption != null) return
        val currentQuestion = active.questions.getOrNull(active.currentIndex) ?: return
        val isCorrect = optionIndex == currentQuestion.correctIndex
        _quizState.value = active.copy(
            selectedOption = optionIndex,
            correctCount = if (isCorrect) active.correctCount + 1 else active.correctCount,
        )
    }

    fun nextQuizQuestion(gradeNumber: Int) {
        val active = _quizState.value as? QuizUiState.Active ?: return
        if (active.currentIndex + 1 < active.questions.size) {
            _quizState.value = active.copy(
                currentIndex = active.currentIndex + 1,
                selectedOption = null,
            )
        } else {
            _quizState.value = QuizUiState.Finished(
                bookTitle = active.bookTitle,
                score = active.correctCount,
                total = active.questions.size,
                isAiGenerated = active.isAiGenerated,
            )
            viewModelScope.launch {
                studyRepo.saveQuizRecord(
                    subjectTitle = active.bookTitle,
                    gradeNumber = gradeNumber,
                    score = active.correctCount,
                    totalQuestions = active.questions.size,
                    isAiGenerated = active.isAiGenerated,
                )
            }
        }
    }

    fun resetQuiz() {
        _quizState.value = QuizUiState.Idle
    }
}
