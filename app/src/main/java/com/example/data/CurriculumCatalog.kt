package com.example.data

import com.example.data.model.BookCategory
import com.example.data.model.EducationStage
import com.example.data.model.GradeInfo
import com.example.data.model.Major
import com.example.data.model.Textbook
import com.example.data.model.toPersianDigits

object CurriculumCatalog {

    val allGrades: List<GradeInfo> = listOf(
        GradeInfo(1, "پایه اول دبستان", EducationStage.ELEMENTARY),
        GradeInfo(2, "پایه دوم دبستان", EducationStage.ELEMENTARY),
        GradeInfo(3, "پایه سوم دبستان", EducationStage.ELEMENTARY),
        GradeInfo(4, "پایه چهارم دبستان", EducationStage.ELEMENTARY),
        GradeInfo(5, "پایه پنجم دبستان", EducationStage.ELEMENTARY),
        GradeInfo(6, "پایه ششم دبستان", EducationStage.ELEMENTARY),
        GradeInfo(7, "پایه هفتم", EducationStage.MIDDLE_SCHOOL),
        GradeInfo(8, "پایه هشتم", EducationStage.MIDDLE_SCHOOL),
        GradeInfo(9, "پایه نهم", EducationStage.MIDDLE_SCHOOL),
        GradeInfo(10, "پایه دهم", EducationStage.HIGH_SCHOOL),
        GradeInfo(11, "پایه یازدهم", EducationStage.HIGH_SCHOOL),
        GradeInfo(12, "پایه دوازدهم", EducationStage.HIGH_SCHOOL),
    )

    fun gradeInfo(number: Int): GradeInfo =
        allGrades.firstOrNull { it.number == number } ?: allGrades[6]

    fun formatGradeWithMajor(gradeNumber: Int, major: Major): String {
        val info = gradeInfo(gradeNumber)
        return if (info.stage == EducationStage.HIGH_SCHOOL && major != Major.NONE) {
            "${info.name} • رشته ${major.shortTitle}"
        } else {
            info.name
        }
    }

    private fun book(
        id: String,
        title: String,
        grade: Int,
        majors: Set<Major>,
        category: BookCategory,
        lessons: List<String>,
        summary: String,
    ) = Textbook(
        id = id,
        title = title,
        gradeNumber = grade,
        majors = majors,
        category = category,
        lessonTitles = lessons,
        summary = summary,
    )

    private fun commonElementary(grade: Int): List<Textbook> {
        val g = grade.toPersianDigits()
        return listOf(
            book(
                id = "math_$grade",
                title = "ریاضی $g",
                grade = grade,
                majors = setOf(Major.NONE),
                category = BookCategory.MATH_TECH,
                lessons = listOf(
                    "عدد و رقم",
                    "جمع و تفریق",
                    "الگوها و تقارن",
                    "اندازه‌گیری",
                    "کسر و تقسیم",
                    "هندسه و شکل‌ها",
                    "آمار و احتمال ساده",
                ),
                summary = "آموزش مفاهیم پایه‌ای اعداد، محاسبات و حل مسئله متناسب با پایه $g دبستان.",
            ),
            book(
                id = "persian_$grade",
                title = "فارسی و نگارش $g",
                grade = grade,
                majors = setOf(Major.NONE),
                category = BookCategory.HUMANITIES,
                lessons = listOf(
                    "آفرینش",
                    "دانایی و هوشیاری",
                    "ایران زیبا",
                    "اخلاق و ادب",
                    "فرهنگ بومی",
                    "آزاداندیشی",
                    "علم و زندگی",
                ),
                summary = "تقویت مهارت خواندن، نوشتن، املا و درک مطلب فارسی پایه $g.",
            ),
            book(
                id = "science_$grade",
                title = "علوم تجربی $g",
                grade = grade,
                majors = setOf(Major.NONE),
                category = BookCategory.SCIENCE,
                lessons = listOf(
                    "زنگ علوم",
                    "مواد در زندگی ما",
                    "انرژی و حرکت",
                    "بدن ما و سلامت",
                    "زمین و آسمان",
                    "گیاهان و جانوران",
                ),
                summary = "آشنایی با پدیده‌های طبیعی، آزمایش‌های ساده و محیط زیست.",
            ),
            book(
                id = "quran_$grade",
                title = "آموزش قرآن $g",
                grade = grade,
                majors = setOf(Major.NONE),
                category = BookCategory.GENERAL,
                lessons = listOf(
                    "آشنایی با سوره‌ها",
                    "روان‌خوانی و تدبر",
                    "پیام‌های قرآنی",
                    "داستان‌های پیامبران",
                    "مفاهیم و کاربردها",
                ),
                summary = "آموزش روان‌خوانی، حفظ سوره‌های کوتاه و پیام‌های قرآنی.",
            ),
        ) + if (grade >= 3) {
            listOf(
                book(
                    id = "social_$grade",
                    title = "مطالعات اجتماعی $g",
                    grade = grade,
                    majors = setOf(Major.NONE),
                    category = BookCategory.HUMANITIES,
                    lessons = listOf(
                        "خانواده و همکاری",
                        "محله و شهر ما",
                        "جغرافیای ایران",
                        "تاریخ و فرهنگ",
                        "حقوق و مسئولیت‌ها",
                    ),
                    summary = "شناخت جامعه، تاریخ، جغرافیا و مهارت‌های شهروندی پایه $g.",
                ),
                book(
                    id = "heaven_$grade",
                    title = "هدیه‌های آسمان $g",
                    grade = grade,
                    majors = setOf(Major.NONE),
                    category = BookCategory.GENERAL,
                    lessons = listOf(
                        "خداوند مهربان",
                        "پیامبران و راهنمایان",
                        "آیین بندگی",
                        "احترام به دیگران",
                        "اعیاد و مناسبت‌ها",
                    ),
                    summary = "آموزه های دینی و اخلاقی با زبان ساده و داستانی.",
                ),
            )
        } else emptyList()
    }

    private fun commonMiddleSchool(grade: Int): List<Textbook> {
        val g = grade.toPersianDigits()
        val mathLessons = when (grade) {
            7 -> listOf("راهبردهای حل مسئله", "عددهای صحیح", "جبر و معادله", "هندسه و استدلال", "شمارنده‌ها و اعداد اول", "سطح و حجم", "توان و جذر", "بردار و مختصات", "آمار و احتمال")
            8 -> listOf("عددهای گویا", "عددهای اول", "چندضلعی‌ها", "جبر و معادله", "بردار و مختصات", "مثلث‌ها", "توان و جذر", "آمار و احتمال", "دایره")
            else -> listOf("مجموعه‌ها", "عددهای حقیقی", "استدلال و اثبات در هندسه", "توان و ریشه", "عبارت‌های جبری", "خط و معادله‌های خطی", "عبارت‌های گویا", "حجم و مساحت")
        }
        val scienceLessons = when (grade) {
            7 -> listOf("تجربه و تفکر", "اندازه‌گیری در علوم", "اتم‌ها", "مواد پیرامون ما", "از معدن تا خانه", "سفر آب روی زمین", "گرما و بهینه‌سازی انرژی", "انرژی و تبدیل‌های آن", "یاخته و سازمان‌بندی آن")
            8 -> listOf("مخلوط‌ها و جداسازی مواد", "تغییرات شیمیایی", "تنظیم عصبی و حسی", "بدن انسان", "تولیدمثل در جانداران", "نور و ویژگی‌های آن", "مغناطیس و الکتریسیته", "سنگ‌ها و هوازدگی")
            else -> listOf("مواد و نقش آن‌ها", "رفتار اتم‌ها با یکدیگر", "حرکت چیست", "نیرو", "فشار و آثار آن", "ماشین‌ها", "دنیای گیاهان و جانوران", "آسمان شب")
        }
        return listOf(
            book("math_$grade", "ریاضی $g", grade, setOf(Major.NONE), BookCategory.MATH_TECH, mathLessons, "آموزش گام‌به‌گام جبر، هندسه، آمار و احتمال متوسطه اول."),
            book("science_$grade", "علوم تجربی $g", grade, setOf(Major.NONE), BookCategory.SCIENCE, scienceLessons, "ترکیب فیزیک، شیمی، زیست‌شناسی و زمین‌شناسی در پایه $g."),
            book("persian_$grade", "فارسی $g", grade, setOf(Major.NONE), BookCategory.HUMANITIES, listOf("ستایش و آفرینش", "زیبایی‌های ادبی", "فرهنگ بومی", "نظم و نثر کهن", "ادبیات معاصر", "ادبیات جهان", "آرمان‌های انسانی"), "ادبیات فارسی، آرایه‌های ادبی، واژگان و نگارش."),
            book("arabic_$grade", "عربی، زبان قرآن $g", grade, setOf(Major.NONE), BookCategory.HUMANITIES, listOf("مرور و آشنایی", "معرفی و احوال‌پرسی", "اعداد و زمان", "فعل ماضی و مضارع", "خانواده و مدرسه", "سفر و طبیعت"), "آموزش ترجمه، قواعد کاربردی و مکالمه عربی."),
            book("english_$grade", "زبان انگلیسی $g", grade, setOf(Major.NONE), BookCategory.GENERAL, listOf("Welcome & Greetings", "My Appearance & House", "My Health & Daily Routine", "Weather & Travel", "My City & Hobbies", "School & Jobs"), "تقویت مکالمه، واژگان و گرامر پایه زبان انگلیسی."),
            book("social_$grade", "مطالعات اجتماعی $g", grade, setOf(Major.NONE), BookCategory.HUMANITIES, listOf("همدلی و همکاری", "قوانین و حقوق", "جغرافیای ایران و جهان", "تاریخ ایران باستان و اسلامی", "اقتصاد و مصرف"), "آشنایی با تاریخ، جغرافیا و مهارت‌های اجتماعی."),
            book("payam_$grade", "پیام‌های آسمان $g", grade, setOf(Major.NONE), BookCategory.GENERAL, listOf("شناخت آفریدگار", "رهبری و هدایت", "نماز و نیایش", "اخلاق اسلامی", "مسئولیت اجتماعی"), "مفاهیم دینی و اعتقادی دوره اول متوسطه."),
        )
    }

    private fun highSchoolBooks(grade: Int): List<Textbook> {
        val g = grade.toPersianDigits()
        val allMajors = setOf(Major.MATH, Major.EXPERIMENTAL, Major.HUMANITIES, Major.VOCATIONAL)
        val mathAndExp = setOf(Major.MATH, Major.EXPERIMENTAL)

        val shared = listOf(
            book("persian_$grade", "فارسی $g", grade, allMajors, BookCategory.HUMANITIES, listOf("ستایش و زیبایی آفرینش", "ادبیات تعلیمی", "ادبیات پایداری", "ادبیات غنایی", "ادبیات حماسی", "نثر و نظم معاصر", "ادبیات جهان"), "متون نظم و نثر، آرایه‌ها و دستور زبان فارسی پایه $g."),
            book("religion_$grade", "دین و زندگی $g", grade, allMajors, BookCategory.GENERAL, listOf("هدف زندگی", "توحید و هدایت", "معاد و مسئولیت", "اخلاق و تربیت", "ارزش‌های اجتماعی", "الگوهای زندگی"), "آموزه های دینی، تفکر و تدبر در آیات."),
            book("english_$grade", "زبان انگلیسی $g", grade, allMajors, BookCategory.GENERAL, listOf("Saving Nature", "Wonders of Creation", "Value of Knowledge", "Traveling the World"), "درک مطلب، گرامر پیشرفته و واژگان پایه $g."),
            book("arabic_$grade", "عربی، زبان قرآن $g", grade, setOf(Major.MATH, Major.EXPERIMENTAL, Major.VOCATIONAL), BookCategory.HUMANITIES, listOf("الدرس الأول", "الدرس الثانی", "الدرس الثالث", "الدرس الرابع", "الدرس الخامس", "الدرس السادس"), "ترجمه متون قرآنی و قواعد کاربردی."),
        )

        val mathSpecific = when (grade) {
            10 -> listOf(
                book("math_10", "ریاضی ۱", 10, mathAndExp, BookCategory.MATH_TECH, listOf("مجموعه، الگو و دنباله", "مثلثات", "توان‌های گویا و عبارت‌های جبری", "معادلات و نامعادلات", "تابع", "شمارش بدون شمردن", "آمار و احتمال"), "پایه‌ای‌ترین کتاب ریاضی دوره دوم متوسطه."),
                book("geometry_10", "هندسه ۱", 10, setOf(Major.MATH), BookCategory.MATH_TECH, listOf("ترسیم‌های هندسی و استدلال", "قضیه تالس، تشابه و کاربردها", "چندضلعی‌ها", "تجسم فضایی"), "مفاهیم استدلال هندسی و تشابه."),
                book("physics_10", "فیزیک ۱", 10, mathAndExp, BookCategory.MATH_TECH, listOf("فیزیک و اندازه‌گیری", "ویژگی‌های فیزیکی مواد", "کار، انرژی و توان", "دما و گرما", "ترمودینامیک"), "مبانی مکانیک، شاره و ترمودینامیک."),
                book("chemistry_10", "شیمی ۱", 10, mathAndExp, BookCategory.SCIENCE, listOf("کیهان زادگاه الفبای هستی", "ردپای گازها در زندگی", "آب، آهنگ زندگی"), "ساختار اتم، استوکیومتری و محلول‌ها."),
            )
            11 -> listOf(
                book("hesaban_11", "حسابان ۱", 11, setOf(Major.MATH), BookCategory.MATH_TECH, listOf("جبر و معادله", "تابع", "توابع مثلثاتی", "حد و پیوستگی"), "آموزش توابع پیشرفته، مثلثات و حد."),
                book("geometry_11", "هندسه ۲", 11, setOf(Major.MATH), BookCategory.MATH_TECH, listOf("دایره", "تبدیل‌های هندسی", "روابط طولی در مثلث"), "قضایای دایره و تبدیل‌های هندسی."),
                book("physics_11", "فیزیک ۲", 11, mathAndExp, BookCategory.MATH_TECH, listOf("الکتریسیته ساکن", "جریان الکتریکی و مدارها", "مغناطیس", "القا الکترومغناطیسی"), "بررسی دقیق الکتریسیته و مغناطیس."),
                book("chemistry_11", "شیمی ۲", 11, mathAndExp, BookCategory.SCIENCE, listOf("قدر هدایای زمینی را بدانیم", "در پی غذای سالم", "پوشاک، نیازی پایان‌ناپذیر"), "شیمی آلی، ترموشیمی و سینتیک."),
                book("stats_11", "آمار و احتمال", 11, setOf(Major.MATH), BookCategory.MATH_TECH, listOf("آشنایی با مبانی ریاضیات", "احتمال", "آمار توصیفی", "آمار استنباطی"), "منطق ریاضی، شمارش و احتمال."),
            )
            else -> listOf(
                book("hesaban_12", "حسابان ۲", 12, setOf(Major.MATH), BookCategory.MATH_TECH, listOf("تابع", "مثلثات", "حدهای بی‌نهایت", "مشتق", "کاربرد مشتق"), "مبحث کلیدی مشتق و کاربردهای کنکوری."),
                book("geometry_12", "هندسه ۳", 12, setOf(Major.MATH), BookCategory.MATH_TECH, listOf("ماتریس و کاربردها", "آشنایی با مقاطع مخروطی", "بردارها"), "ماتریس، دترمینان، بیضی و بردار."),
                book("discrete_12", "ریاضیات گسسته", 12, setOf(Major.MATH), BookCategory.MATH_TECH, listOf("آشنایی با نظریه اعداد", "گراف و مدل‌سازی", "ترکیبیات"), "نظریه اعداد، گراف و شمارش."),
                book("physics_12", "فیزیک ۳", 12, mathAndExp, BookCategory.MATH_TECH, listOf("حرکت بر خط راست", "دینامیک", "نوسان و موج", "برهم‌کنش‌های موج", "آشنایی با فیزیک اتمی و هسته‌ای"), "دینامیک، موج و فیزیک نوین."),
                book("chemistry_12", "شیمی ۳", 12, mathAndExp, BookCategory.SCIENCE, listOf("مولکول‌ها در خدمت تندرستی", "آسایش و رفاه در سایه شیمی", "شیمی جلوه‌ای از هنر، زیبایی و ماندگاری", "شیمی، راهی به سوی آینده روشن‌تر"), "اسید و باز، الکتروشیمی و تعادل."),
            )
        }

        val experimentalSpecific = when (grade) {
            10 -> listOf(
                book("bio_10", "زیست‌شناسی ۱", 10, setOf(Major.EXPERIMENTAL), BookCategory.SCIENCE, listOf("زیست‌شناسی، دیروز، امروز و فردا", "گوارش و جذب مواد", "تبادلات گازی", "گردش مواد در بدن", "تنظیم اسمزی و دفع مواد زائد", "از یاخته تا گیاه", "جذب و انتقال مواد در گیاهان"), "فیزیولوژی انسان و گیاه پایه دهم."),
            )
            11 -> listOf(
                book("math_exp_11", "ریاضی ۲", 11, setOf(Major.EXPERIMENTAL), BookCategory.MATH_TECH, listOf("هندسه تحلیلی و جبر", "هندسه", "تابع", "مثلثات", "توابع نمایی و لگاریتمی", "حد و پیوستگی", "آمار و احتمال"), "ریاضیات تخصصی رشته تجربی پایه یازدهم."),
                book("bio_11", "زیست‌شناسی ۲", 11, setOf(Major.EXPERIMENTAL), BookCategory.SCIENCE, listOf("تنظیم عصبی", "حواس", "دستگاه حرکتی", "تنظیم شیمیایی", "ایمنی", "تقسیم یاخته", "تولیدمثل", "پاسخ گیاهان به محرک‌ها"), "تنظیم عصبی، ایمنی و تولیدمثل."),
            )
            else -> listOf(
                book("math_exp_12", "ریاضی ۳", 12, setOf(Major.EXPERIMENTAL), BookCategory.MATH_TECH, listOf("تابع", "مثلثات", "حد بی‌نهایت", "مشتق", "کاربرد مشتق", "هندسه", "احتمال"), "ریاضیات تخصصی کنکور تجربی."),
                book("bio_12", "زیست‌شناسی ۳", 12, setOf(Major.EXPERIMENTAL), BookCategory.SCIENCE, listOf("مولکول‌های اطلاعاتی", "جریان اطلاعات در یاخته", "انتقال اطلاعات در نسل‌ها", "تغییر در اطلاعات وراثتی", "از ماده به انرژی", "از انرژی به ماده", "فناوری‌های نوین زیستی"), "ژنتیک، متابولیسم و بیوتکنولوژی."),
            )
        }

        val humanitiesSpecific = listOf(
            book("hum_math_$grade", "ریاضی و آمار $g", grade, setOf(Major.HUMANITIES), BookCategory.MATH_TECH, listOf("عبارت‌های جبری و معادله", "تابع", "آمار توصیفی", "نمودارها و شاخص‌ها", "احتمال"), "ریاضی و آمار کاربردی رشته علوم انسانی."),
            book("hum_lit_$grade", "علوم و فنون ادبی $g", grade, setOf(Major.HUMANITIES), BookCategory.HUMANITIES, listOf("تاریخ ادبیات ایران", "عروض و قافیه", "آرایه‌های ادبی", "تحلیل متون نظم و نثر"), "زیبایی‌شناسی شعر و نثر فارسی."),
            book("hum_logic_$grade", if (grade == 10) "منطق" else "فلسفه ${if (grade == 11) "۱" else "۲"}", grade, setOf(Major.HUMANITIES), BookCategory.HUMANITIES, listOf("آشنایی با تفکر و منطق", "تصورات و تعاریف", "قضایا و احکام", "استدلال و قیاس", "مغالطات"), "تقویت تفکر منطقی و فلسفی."),
            book("hum_history_$grade", "تاریخ $g", grade, setOf(Major.HUMANITIES), BookCategory.HUMANITIES, listOf("تاریخ ایران باستان", "تحولات اجتماعی و فرهنگی", "ایران در دوره اسلامی", "تاریخ معاصر ایران و جهان"), "تحلیل وقایع و تحولات تاریخی."),
            book("hum_geo_$grade", "جغرافیا $g", grade, setOf(Major.HUMANITIES), BookCategory.HUMANITIES, listOf("موقعیت جغرافیایی ایران", "آب‌وهوا و منابع", "جمعیت و سکونتگاه‌ها", "گردشگری و توسعه"), "جغرافیای طبیعی و انسانی."),
            book("hum_arabic_$grade", "عربی تخصصی $g", grade, setOf(Major.HUMANITIES), BookCategory.HUMANITIES, listOf("الدرس الأول", "الدرس الثانی", "الدرس الثالث", "الدرس الرابع", "الدرس الخامس"), "ترجمه و قواعد تخصصی رشته انسانی."),
        )

        val vocationalSpecific = listOf(
            book("voc_math_$grade", "ریاضی فنی و حرفه‌ای $g", grade, setOf(Major.VOCATIONAL), BookCategory.MATH_TECH, listOf("نسبت و تناسب", "توان و ریشه", "معادلات و توابع", "هندسه کاربردی", "آمار و محاسبات فنی"), "ریاضیات کاربردی ویژه هنرستان‌ها."),
            book("voc_phys_$grade", "فیزیک هنرستان $g", grade, setOf(Major.VOCATIONAL), BookCategory.MATH_TECH, listOf("اندازه‌گیری و یکاها", "کار و انرژی", "مدارهای الکتریکی", "ترمودینامیک فنی"), "مبانی فیزیک در کاربردهای صنعتی."),
            book("voc_tech_$grade", "دانش فنی پایه $g", grade, setOf(Major.VOCATIONAL), BookCategory.MATH_TECH, listOf("الگوریتم و برنامه‌نویسی", "سخت‌افزار و شبکه‌ها", "نقشه‌کشی و طراحی صنعتی", "ایمنی کارگاه"), "آشنایی با اصول تخصصی رشته‌های هنرستانی."),
            book("voc_chem_$grade", "شیمی کاربردی $g", grade, setOf(Major.VOCATIONAL), BookCategory.SCIENCE, listOf("مواد و خواص", "محلول‌ها و واکنش‌ها", "شیمی در صنعت"), "کاربرد شیمی در فرآیندهای صنعتی."),
        )

        return (shared + mathSpecific + experimentalSpecific + humanitiesSpecific + vocationalSpecific)
            .distinctBy { it.id }
    }

    private val allBooksCache: List<Textbook> by lazy {
        val list = mutableListOf<Textbook>()
        for (g in 1..6) list += commonElementary(g)
        for (g in 7..9) list += commonMiddleSchool(g)
        for (g in 10..12) list += highSchoolBooks(g)
        list
    }

    fun getAllBooks(): List<Textbook> = allBooksCache

    fun getBooksFor(gradeNumber: Int, major: Major): List<Textbook> {
        val stage = gradeInfo(gradeNumber).stage
        return allBooksCache.filter { book ->
            book.gradeNumber == gradeNumber && (
                stage != EducationStage.HIGH_SCHOOL ||
                    major == Major.NONE ||
                    major in book.majors
                )
        }
    }

    fun findBookById(id: String): Textbook? = allBooksCache.firstOrNull { it.id == id }
}
