package com.example.data

import com.example.data.model.ExamQuestionItem
import com.example.data.model.Major
import com.example.data.model.QuizQuestion
import com.example.data.model.SampleExam
import com.example.data.model.StepByStepExercise
import com.example.data.model.Textbook
import com.example.data.model.toPersianDigits

object CurriculumContentProvider {

    fun sampleExamsFor(gradeNumber: Int, major: Major): List<SampleExam> {
        val books = CurriculumCatalog.getBooksFor(gradeNumber, major)
        val g = gradeNumber.toPersianDigits()
        return books.take(6).flatMap { book ->
            listOf(
                SampleExam(
                    id = "exam_${book.id}_1",
                    textbookId = book.id,
                    bookTitle = book.title,
                    gradeNumber = gradeNumber,
                    title = "نمونه سوال نوبت اول ${book.title}",
                    termLabel = "نوبت اول (دی‌ماه)",
                    durationMinutes = if (gradeNumber <= 6) 45 else 75,
                    questions = buildExamQuestions(book, 1, g),
                ),
                SampleExam(
                    id = "exam_${book.id}_2",
                    textbookId = book.id,
                    bookTitle = book.title,
                    gradeNumber = gradeNumber,
                    title = "نمونه سوال نوبت دوم ${book.title}",
                    termLabel = "نوبت دوم (خردادماه)",
                    durationMinutes = if (gradeNumber <= 6) 60 else 90,
                    questions = buildExamQuestions(book, 2, g),
                ),
            )
        }
    }

    private fun buildExamQuestions(book: Textbook, term: Int, gradeFa: String): List<ExamQuestionItem> {
        val l1 = book.lessonTitles.getOrElse(0) { "درس اول" }
        val l2 = book.lessonTitles.getOrElse(1) { "درس دوم" }
        val l3 = book.lessonTitles.getOrElse(2) { "درس سوم" }
        return if (term == 1) {
            listOf(
                ExamQuestionItem(
                    number = 1,
                    question = "مفاهیم اصلی «$l1» را در کتاب ${book.title} توضیح دهید و یک مثال کاربردی بزنید.",
                    score = "۴ نمره",
                    answer = "در مبحث «$l1» پایه $gradeFa، هدف درک ساختار اصلی موضوع و به‌کارگیری آن در حل مسائل روزمره است. ابتدا تعریف دقیق را بنویسید، سپس روابط و ویژگی‌های اصلی را بیان کرده و با یک مثال عددی یا توصیفی ساده پاسخ را کامل کنید.",
                ),
                ExamQuestionItem(
                    number = 2,
                    question = "تفاوت کلیدی میان دو نکته اصلی در مبحث «$l2» چیست؟",
                    score = "۳ نمره",
                    answer = "برای پاسخ کامل به این سوال در کتاب ${book.title}، دو مفهوم را از نظر تعریف، شرایط استفاده و نتیجه نهایی در یک جدول دو ستونه مقایسه کنید و یک مثال برای هر کدام ذکر نمایید.",
                ),
                ExamQuestionItem(
                    number = 3,
                    question = "با توجه به آموخته‌های «$l1» و «$l2»، یک مسئله یا تحلیل کوتاه طراحی و حل کنید.",
                    score = "۵ نمره",
                    answer = "ابتدا داده‌ها و خواسته‌های سوال را مشخص کنید، سپس روش حل یا قانون مرتبط با «$l2» را نوشته و مراحل را به ترتیب و با توضیح روشن تا رسیدن به نتیجه نهایی ادامه دهید.",
                ),
            )
        } else {
            listOf(
                ExamQuestionItem(
                    number = 1,
                    question = "نکات مهم و پرتکرار امتحانی فصل «$l3» در ${book.title} را فهرست کنید.",
                    score = "۴ نمره",
                    answer = "در فصل «$l3» باید بر تعاریف پایه، روابط اصلی، نمودارها یا طبقه‌بندی‌های کتاب درسی و تمرین‌های پایان درس تسلط کامل داشته باشید.",
                ),
                ExamQuestionItem(
                    number = 2,
                    question = "اگر فرض‌های مسئله در مبحث «$l2» تغییر کند، چه اثری بر نتیجه نهایی خواهد داشت؟",
                    score = "۴ نمره",
                    answer = "تغییر در داده‌های اولیه به‌طور مستقیم بر خروجی رابطه یا تحلیل اثر می‌گذارد. با بررسی هر متغیر، نشان دهید نتیجه افزایش، کاهش یا تغییر جهت می‌دهد.",
                ),
                ExamQuestionItem(
                    number = 3,
                    question = "یک سوال ترکیبی از مباحث «$l1» و «$l3» در پایه $gradeFa پاسخ دهید.",
                    score = "۶ نمره",
                    answer = "در سوالات ترکیبی نوبت دوم، ابتدا بخش مرتبط با «$l1» را استخراج و حل کنید، سپس نتیجه به دست آمده را به عنوان ورودی در مرحله دوم («$l3») به کار ببرید.",
                ),
            )
        }
    }

    fun stepByStepFor(book: Textbook, lessonNumber: Int): List<StepByStepExercise> {
        val lessonIndex = (lessonNumber - 1).coerceIn(0, (book.lessonTitles.size - 1).coerceAtLeast(0))
        val lessonTitle = book.lessonTitles.getOrElse(lessonIndex) { "درس ${lessonNumber.toPersianDigits()}" }
        return listOf(
            StepByStepExercise(
                id = "sbs_${book.id}_${lessonNumber}_1",
                textbookId = book.id,
                bookTitle = book.title,
                lessonNumber = lessonNumber,
                lessonTitle = lessonTitle,
                exerciseTitle = "کار در کلاس ۱ — درس ${lessonNumber.toPersianDigits()}",
                question = "مفاهیم کلیدی مبحث «$lessonTitle» در کتاب ${book.title} را گام‌به‌گام بررسی و دسته‌بندی کنید.",
                steps = listOf(
                    "گام ۱: متن اصلی درس «$lessonTitle» را دقیق بخوانید و واژه‌های کلیدی را علامت بزنید.",
                    "گام ۲: رابطه میان تعریف اصلی و مثال‌های کتاب درسی را یادداشت کنید.",
                    "گام ۳: نکته اصلی را با زبان ساده در دو خط بازنویسی نمایید تا برای مرور شب امتحان آماده باشد.",
                ),
                finalAnswer = "خلاصه‌سازی هدفمند و تمرین مثال‌های متن کتاب، سریع‌ترین روش تسلط بر «$lessonTitle» است.",
            ),
            StepByStepExercise(
                id = "sbs_${book.id}_${lessonNumber}_2",
                textbookId = book.id,
                bookTitle = book.title,
                lessonNumber = lessonNumber,
                lessonTitle = lessonTitle,
                exerciseTitle = "تمرین پایان درس ۲ — درس ${lessonNumber.toPersianDigits()}",
                question = "چگونه مسائل امتحانی مربوط به «$lessonTitle» را بدون خطا و با سرعت حل کنیم؟",
                steps = listOf(
                    "گام ۱: داده‌های مسئله و خواسته نهایی را جداگانه روی کاغذ بنویسید.",
                    "گام ۲: قانون یا قاعده مرتبط از درس ${lessonNumber.toPersianDigits()} کتاب ${book.title} را انتخاب کنید.",
                    "گام ۳: محاسبه یا استدلال را با دقت و به ترتیب انجام دهید.",
                    "گام ۴: در پایان، پاسخ را از نظر منطقی بودن و واحد اندازه‌گیری بررسی کنید.",
                ),
                finalAnswer = "با رعایت این ۴ گام، درصد خطا در امتحانات «${book.title}» به شکل چشمگیری کاهش می‌یابد.",
            ),
        )
    }

    fun builtInQuizFor(book: Textbook): List<QuizQuestion> {
        val g = book.gradeNumber.toPersianDigits()
        val l1 = book.lessonTitles.getOrElse(0) { "درس اول" }
        val l2 = book.lessonTitles.getOrElse(1) { "درس دوم" }
        val l3 = book.lessonTitles.getOrElse(2) { "درس سوم" }
        return listOf(
            QuizQuestion(
                id = "q_${book.id}_1",
                question = "مهم‌ترین هدف مطالعه مبحث «$l1» در کتاب ${book.title} (پایه $g) چیست؟",
                options = listOf(
                    "درک عمیق مفاهیم پایه و به‌کارگیری آن در حل تمرین",
                    "حفظ کردن ظاهری شماره‌صفحات کتاب",
                    "بی‌توجهی به مثال‌های داخل متن درس",
                    "تنها مرور سوالات سال‌های دیگر بدون مطالعه کتاب",
                ),
                correctIndex = 0,
                explanation = "برای تسلط بر «$l1» ابتدا باید مفاهیم پایه را عمیق یاد گرفت و سپس با تمرین تثبیت کرد.",
            ),
            QuizQuestion(
                id = "q_${book.id}_2",
                question = "کدام ترتیب برای مطالعه و مرور مبحث «$l2» توصیه می‌شود؟",
                options = listOf(
                    "آزمون سخت ← خواندن متن ← خلاصه‌نویسی",
                    "خواندن کتاب ← حل مثال ← تمرین و تست‌زنی",
                    "فقط نگاه کردن به پاسخ‌نامه",
                    "حذف نکات کلیدی و مثال‌ها",
                ),
                correctIndex = 1,
                explanation = "بهترین مسیر یادگیری در پایه $g ابتدا مطالعه دقیق متن کتاب، سپس حل مثال‌های کتاب و در نهایت تست و تمرین است.",
            ),
            QuizQuestion(
                id = "q_${book.id}_3",
                question = "هنگام مواجهه با یک سوال ترکیبی از «$l1» و «$l3» چه کاری باید انجام داد؟",
                options = listOf(
                    "سوال را بدون خواندن کامل رها کرد",
                    "به‌صورت تصادفی یکی از گزینه‌ها را انتخاب کرد",
                    "داده‌ها و ارتباط هر دو درس را مرحله‌به‌مرحله مشخص کرد",
                    "پاسخ را بدون بررسی واحد یا شرایط نوشت",
                ),
                correctIndex = 2,
                explanation = "تفکیک داده‌ها و ارتباط‌دهی بین «$l1» و «$l3» کلید حل سوالات ترکیبی است.",
            ),
            QuizQuestion(
                id = "q_${book.id}_4",
                question = "کدام ابزار برای رفع اشکال فوری در تمرین‌های ${book.title} بیشترین کمک را می‌کند؟",
                options = listOf(
                    "استفاده از گام‌به‌گام و گفت‌وگو با معلم هوش مصنوعی",
                    "انباشتن اشکال‌ها تا شب امتحان",
                    "خواندن سریع بدون حل تمرین",
                    "پاسخ دادن بدون توجه به صورت سوال",
                ),
                correctIndex = 0,
                explanation = "بررسی گام‌به‌گام در کنار پرسش تشریحی از معلم هوش مصنوعی باعث رفع سریع و عمیق اشکالات می‌شود.",
            ),
        )
    }

    val weekDays = listOf("شنبه", "یکشنبه", "دوشنبه", "سه‌شنبه", "چهارشنبه", "پنجشنبه", "جمعه")
}
