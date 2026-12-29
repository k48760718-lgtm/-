package com.example.data.ai

import android.util.Log
import com.example.data.model.Major
import com.example.data.model.QuizQuestion
import com.example.data.model.toPersianDigits
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "AiTutorRepo"
private const val PRIMARY_MODEL = "gemini-4-hydrogen"
private const val FALLBACK_MODEL = "gemini-3.5-flash-lite"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

data class PlannedTaskDraft(
    val title: String,
    val subject: String,
    val dayOfWeek: String,
    val durationMinutes: Int,
)

data class GeneratedStudyPlan(
    val planTitle: String,
    val advice: String,
    val tasks: List<PlannedTaskDraft>,
)

class AiTutorRepository {

    private fun buildSystemInstruction(
        gradeName: String,
        major: Major,
        subjectTitle: String?,
        lessonNumber: Int,
        lessonTitle: String?,
    ): Content {
        val majorPart = if (major != Major.NONE) " رشته ${major.title}" else ""
        val lessonFa = lessonNumber.toPersianDigits()
        val contextSection = if (!subjectTitle.isNullOrBlank()) {
            val lPart = if (!lessonTitle.isNullOrBlank()) "درس $lessonFa ($lessonTitle)" else "کل کتاب"
            """
            تمرکز فعلی انتخاب‌شده توسط دانش‌آموز:
            - پایه تحصیلی: $gradeName$majorPart
            - کتاب درسی: $subjectTitle
            - مبحث/درس: $lPart
            """.trimIndent()
        } else {
            """
            حالت گفت‌وگوی آزاد فعال است (پایه دانش‌آموز: $gradeName$majorPart).
            می‌توانی به هر سوال درسی، مشاوره‌ای، برنامه‌ریزی مطالعه یا علمی به صورت هوشمند، دقیق و جامع پاسخ دهی.
            """.trimIndent()
        }

        return content {
            text(
                """
                تو دستیار هوش مصنوعی آموزشی «درس‌یار» هستی؛ دقیقاً مانند یک چت‌بات هوشمند مدرن و حرفه‌ای (ChatGPT) که همزمان تسلط کامل به کتاب‌های درسی مدارس ایران دارد.
                $contextSection

                اصول و سبک پاسخ‌دهی:
                ۱. به زبان فارسی روان، دقیق، صمیمی، ساختاریافته و هوشمند پاسخ بده.
                ۲. برای خوانایی عالی مثل ChatGPT، از تیترهای کوتاه با **پررنگ**، بولت‌پوینت (- ) و شماره‌گذاری مرتب (۱.، ۲.، ۳.) استفاده کن.
                ۳. در سوالات درسی، پاسخ را کاملاً **تشریحی و گام‌به‌گام** (گام ۱، گام ۲، ... و جمع‌بندی نهایی) بنویس و با کتاب‌های درسی آموزش و پرورش ایران هماهنگ باش.
                ۴. اگر دانش‌آموز درباره روش درس خواندن، انگیزه یا برنامه‌ریزی سوال پرسید، یک برنامه دقیق روزانه/هفتگی عملی و متعادل همراه با زمان استراحت و مرور ارائه بده.
                ۵. اگر دانش‌آموز درخواست برگزاری امتحان کرد، یک امتحان استاندارد با سوالات متنوع و بارم‌بندی طراحی کن.
                ۶. اگر سوالی خارج از درس انتخاب‌شده یا درباره موضوع دیگری بود، باز هم هوشمندانه، دقیق و کامل پاسخ بده و خودت را محدود نکن.
                ۷. از مقدمه‌های طولانی و تکراری پرهیز کن؛ مستقیم، مفید و باکیفیت پاسخ بده.
                """.trimIndent()
            )
        }
    }

    private fun createChatModel(
        modelName: String,
        level: ThinkingLevel,
        systemInstruction: Content,
    ): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = systemInstruction,
        )

    private val quizSchema = Schema.obj(
        properties = mapOf(
            "questions" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "question" to Schema.string(description = "صورت سوال چهارگزینه‌ای به فارسی"),
                        "options" to Schema.array(
                            items = Schema.string(),
                            description = "دقیقاً ۴ گزینه فارسی",
                        ),
                        "correctIndex" to Schema.integer(description = "اندیس گزینه صحیح از ۰ تا ۳"),
                        "explanation" to Schema.string(description = "پاسخ تشریحی کوتاه و دقیق به فارسی"),
                    )
                ),
                description = "لیست سوالات آزمون",
            )
        )
    )

    private val studyPlanSchema = Schema.obj(
        properties = mapOf(
            "planTitle" to Schema.string(description = "عنوان جذاب فارسی برای برنامه هفتگی"),
            "advice" to Schema.string(description = "توصیه کوتاه مشاوره‌ای درباره روش اجرای برنامه به فارسی"),
            "tasks" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "title" to Schema.string(description = "عنوان دقیق جلسه مطالعه به فارسی مثل مطالعه و حل تمرین فصل ۱"),
                        "subject" to Schema.string(description = "نام دقیق کتاب درسی به فارسی"),
                        "dayOfWeek" to Schema.enumeration(
                            values = listOf("شنبه", "یکشنبه", "دوشنبه", "سه‌شنبه", "چهارشنبه", "پنجشنبه", "جمعه"),
                            description = "روز هفته فارسی",
                        ),
                        "durationMinutes" to Schema.integer(description = "مدت زمان جلسه مطالعه به دقیقه بین 30 تا 120"),
                    )
                ),
                description = "لیست جلسات مطالعه هفتگی متوازن (حداقل ۱۲ تا ۲۱ جلسه در طول هفته)",
            ),
        )
    )

    private fun createStructuredModel(
        modelName: String,
        level: ThinkingLevel,
        schema: Schema,
        maxTokens: Int = 4096,
    ): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = schema
                maxOutputTokens = maxTokens
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
        )

    private val primaryQuizModel by lazy {
        createStructuredModel(PRIMARY_MODEL, ThinkingLevel.LOW, quizSchema, 4096)
    }

    private val fallbackQuizModel by lazy {
        createStructuredModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL, quizSchema, 4096)
    }

    private val primaryPlanModel by lazy {
        createStructuredModel(PRIMARY_MODEL, ThinkingLevel.LOW, studyPlanSchema, 8192)
    }

    private val fallbackPlanModel by lazy {
        createStructuredModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL, studyPlanSchema, 8192)
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T,
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    suspend fun sendTutorMessageStream(
        gradeName: String,
        major: Major,
        subjectTitle: String?,
        lessonNumber: Int,
        lessonTitle: String?,
        history: List<Pair<String, String>>,
        userMessage: String,
        onPartialText: (String) -> Unit,
    ): String {
        val instruction = buildSystemInstruction(
            gradeName = gradeName,
            major = major,
            subjectTitle = subjectTitle,
            lessonNumber = lessonNumber,
            lessonTitle = lessonTitle,
        )
        val primary = createChatModel(PRIMARY_MODEL, ThinkingLevel.LOW, instruction)
        val fallback = createChatModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL, instruction)

        val chatHistory = history.takeLast(16).map { (role, text) ->
            content(role = role) { text(text) }
        }

        return runWithFallback(primary = primary, fallback = fallback) { model ->
            val chat = model.startChat(history = chatHistory)
            val accumulated = StringBuilder()
            chat.sendMessageStream(userMessage).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    accumulated.append(delta)
                    onPartialText(accumulated.toString())
                }
            }
            accumulated.toString()
        }
    }

    suspend fun generateStructuredQuiz(
        gradeName: String,
        major: Major,
        subjectTitle: String,
        lessonNumber: Int,
        lessonTitle: String,
        questionCount: Int = 5,
    ): List<QuizQuestion> {
        val majorPart = if (major != Major.NONE) " رشته ${major.title}" else ""
        val lessonFa = lessonNumber.toPersianDigits()
        val prompt = """
            برای دانش‌آموز $gradeName$majorPart یک آزمون چهارگزینه‌ای استاندارد مطابق کتاب‌های درسی ایران طراحی کن.
            کتاب: $subjectTitle
            درس $lessonFa: $lessonTitle
            تعداد سوال: ${questionCount.toPersianDigits()} سوال متنوع (مفهومی و کاربردی).
            هر سوال باید دقیقاً ۴ گزینه فارسی داشته باشد، مقدار correctIndex عددی بین 0 تا 3 باشد و explanation پاسخ تشریحی کوتاه و واضح ارائه دهد.
        """.trimIndent()

        val jsonString = runWithFallback(
            primary = primaryQuizModel,
            fallback = fallbackQuizModel,
        ) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }

        if (jsonString.isBlank()) {
            throw IllegalStateException("پاسخ هوش مصنوعی خالی بود.")
        }

        val root = JSONObject(jsonString)
        val array = root.getJSONArray("questions")
        val result = mutableListOf<QuizQuestion>()
        for (i in 0 until array.length()) {
            val obj = array.getJSONObject(i)
            val optsArray = obj.getJSONArray("options")
            val options = (0 until optsArray.length()).map { optsArray.getString(it) }
            if (options.size < 2) continue
            val correctIndex = obj.optInt("correctIndex", 0).coerceIn(0, options.lastIndex)
            result.add(
                QuizQuestion(
                    id = "ai_q_${System.currentTimeMillis()}_$i",
                    question = obj.getString("question"),
                    options = options,
                    correctIndex = correctIndex,
                    explanation = obj.optString("explanation", ""),
                )
            )
        }
        return result
    }

    suspend fun generateWeeklyStudyPlan(
        gradeName: String,
        major: Major,
        dailyHours: Int,
        goal: String,
        prioritySubjects: List<String>,
        allAvailableSubjects: List<String>,
        extraNotes: String,
    ): GeneratedStudyPlan {
        val majorPart = if (major != Major.NONE) " رشته ${major.title}" else ""
        val priorityText = if (prioritySubjects.isNotEmpty()) {
            prioritySubjects.joinToString("، ")
        } else {
            allAvailableSubjects.take(5).joinToString("، ")
        }
        val notesPart = if (extraNotes.isNotBlank()) "\nتوضیح اضافه دانش‌آموز: $extraNotes" else ""

        val prompt = """
            تو یک مشاور تحصیلی حرفه‌ای برای مدارس ایران هستی.
            یک برنامه مطالعه هفتگی دقیق، متعادل و واقعی از شنبه تا جمعه طراحی کن.

            مشخصات دانش‌آموز:
            - پایه تحصیلی: $gradeName$majorPart
            - زمان مطالعه روزانه: حدود $dailyHours ساعت در روز
            - هدف اصلی: $goal
            - دروس اولویت‌دار: $priorityText
            - کل کتاب‌های پایه: ${allAvailableSubjects.joinToString("، ")}$notesPart

            قوانین برنامه:
            - تمام روزهای هفته («شنبه»، «یکشنبه»، «دوشنبه»، «سه‌شنبه»، «چهارشنبه»، «پنجشنبه»، «جمعه») را پوشش بده.
            - در روز جمعه حجم سبک‌تر با مرور و جمع‌بندی بگذار.
            - دروس سخت و مفهومی مثل ریاضی، فیزیک، زیست و شیمی را در کنار دروس حفظی/عمومی متعادل بچین.
            - برای هر روز ۲ تا ۳ جلسه مطالعه (به‌مجموع ۱۴ تا ۲۰ جلسه در هفته) تولید کن.
            - durationMinutes هر جلسه عددی استاندارد (30، 45، 60، 75 یا 90 دقیقه) باشد.
            - عنوان هر جلسه مشخص و عملی باشد (مثلاً: «مرور مفاهیم فصل ۲ و حل تمرین»، «تست‌زنی زمان‌دار مبحث ۱»).
        """.trimIndent()

        val jsonString = runWithFallback(
            primary = primaryPlanModel,
            fallback = fallbackPlanModel,
        ) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }

        if (jsonString.isBlank()) {
            throw IllegalStateException("پاسخ هوش مصنوعی برای برنامه درسی خالی بود.")
        }

        val root = JSONObject(jsonString)
        val planTitle = root.optString("planTitle", "برنامه هفتگی هوشمند شما")
        val advice = root.optString("advice", "")
        val tasksArray = root.getJSONArray("tasks")
        val validDays = setOf("شنبه", "یکشنبه", "دوشنبه", "سه‌شنبه", "چهارشنبه", "پنجشنبه", "جمعه")
        val tasks = mutableListOf<PlannedTaskDraft>()

        for (i in 0 until tasksArray.length()) {
            val obj = tasksArray.getJSONObject(i)
            val title = obj.optString("title").trim()
            val subject = obj.optString("subject").trim().ifBlank { "مطالعه" }
            val rawDay = obj.optString("dayOfWeek").trim()
            val day = if (rawDay in validDays) rawDay else "شنبه"
            val mins = obj.optInt("durationMinutes", 45).coerceIn(25, 150)
            if (title.isNotEmpty()) {
                tasks.add(
                    PlannedTaskDraft(
                        title = title,
                        subject = subject,
                        dayOfWeek = day,
                        durationMinutes = mins,
                    )
                )
            }
        }

        return GeneratedStudyPlan(
            planTitle = planTitle,
            advice = advice,
            tasks = tasks,
        )
    }
}
