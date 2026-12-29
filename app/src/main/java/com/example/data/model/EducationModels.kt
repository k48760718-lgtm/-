package com.example.data.model

import androidx.annotation.DrawableRes
import com.example.R

enum class EducationStage(
    val title: String,
    val subtitle: String,
    val grades: List<Int>,
) {
    ELEMENTARY(
        title = "دبستان",
        subtitle = "پایه اول تا ششم",
        grades = listOf(1, 2, 3, 4, 5, 6),
    ),
    MIDDLE_SCHOOL(
        title = "دوره اول متوسطه",
        subtitle = "پایه هفتم، هشتم و نهم",
        grades = listOf(7, 8, 9),
    ),
    HIGH_SCHOOL(
        title = "دوره دوم متوسطه",
        subtitle = "پایه دهم، یازدهم و دوازدهم",
        grades = listOf(10, 11, 12),
    ),
}

enum class Major(
    val id: String,
    val title: String,
    val shortTitle: String,
) {
    NONE("none", "عمومی", "عمومی"),
    MATH("math", "ریاضی و فیزیک", "ریاضی"),
    EXPERIMENTAL("experimental", "علوم تجربی", "تجربی"),
    HUMANITIES("humanities", "علوم انسانی", "انسانی"),
    VOCATIONAL("vocational", "فنی‌وحرفه‌ای / هنرستان", "هنرستان");

    companion object {
        fun fromId(id: String?): Major = entries.firstOrNull { it.id == id } ?: NONE
        val highSchoolMajors = listOf(MATH, EXPERIMENTAL, HUMANITIES, VOCATIONAL)
    }
}

enum class BookCategory(
    val title: String,
    @DrawableRes val coverResId: Int,
) {
    ALL("همه کتاب‌ها", R.drawable.img_book_math),
    MATH_TECH("ریاضی و فنی", R.drawable.img_book_math),
    SCIENCE("علوم و آزمایشگاه", R.drawable.img_book_science),
    HUMANITIES("ادبیات و انسانی", R.drawable.img_book_humanities),
    GENERAL("دروس عمومی", R.drawable.img_book_humanities),
}

data class GradeInfo(
    val number: Int,
    val name: String,
    val stage: EducationStage,
) {
    val shortLabel: String get() = name
}

data class Textbook(
    val id: String,
    val title: String,
    val gradeNumber: Int,
    val majors: Set<Major>,
    val category: BookCategory,
    val lessonTitles: List<String>,
    val summary: String,
) {
    val lessonCount: Int get() = lessonTitles.size
    @get:DrawableRes val coverResId: Int get() = category.coverResId
}

data class ExamQuestionItem(
    val number: Int,
    val question: String,
    val score: String,
    val answer: String,
)

data class SampleExam(
    val id: String,
    val textbookId: String,
    val bookTitle: String,
    val gradeNumber: Int,
    val title: String,
    val termLabel: String,
    val durationMinutes: Int,
    val questions: List<ExamQuestionItem>,
)

data class QuizQuestion(
    val id: String,
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
)

data class StepByStepExercise(
    val id: String,
    val textbookId: String,
    val bookTitle: String,
    val lessonNumber: Int,
    val lessonTitle: String,
    val exerciseTitle: String,
    val question: String,
    val steps: List<String>,
    val finalAnswer: String,
)

fun Int.toPersianDigits(): String {
    val persian = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')
    return toString().map { ch ->
        if (ch in '0'..'9') persian[ch - '0'] else ch
    }.joinToString("")
}

fun String.toPersianDigits(): String {
    val persian = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')
    return map { ch ->
        if (ch in '0'..'9') persian[ch - '0'] else ch
    }.joinToString("")
}
