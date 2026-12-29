package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.components.AiStudyPlanSheet
import com.example.ui.screens.AiTutorScreen
import com.example.ui.screens.BooksCatalogScreen
import com.example.ui.screens.GradeSelectionScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.QuizScreen
import com.example.ui.screens.SampleExamsScreen
import com.example.ui.screens.StepByStepScreen
import com.example.ui.screens.StudyPlannerScreen
import com.example.ui.theme.InkMuted
import com.example.ui.theme.PureWhite
import com.example.ui.theme.PurpleContainer
import com.example.ui.theme.PurplePrimary
import com.example.ui.theme.SoftLavenderBg
import com.example.viewmodel.AiTutorViewModel
import com.example.viewmodel.MainViewModel

object Routes {
    const val GRADE_SELECT = "grade_select"
    const val HOME = "home"
    const val BOOKS = "books"
    const val AI_TUTOR = "ai_tutor"
    const val PLANNER = "planner"
    const val SAMPLE_EXAMS = "sample_exams"
    const val QUIZ = "quiz"
    const val STEP_BY_STEP = "step_by_step"
}

private data class BottomTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
)

private val bottomTabs = listOf(
    BottomTab(Routes.HOME, "خانه", Icons.Rounded.Home, Icons.Outlined.Home),
    BottomTab(Routes.BOOKS, "کتاب‌ها", Icons.Rounded.MenuBook, Icons.Outlined.MenuBook),
    BottomTab(Routes.AI_TUTOR, "معلم هوشمند", Icons.Rounded.AutoAwesome, Icons.Outlined.AutoAwesome),
    BottomTab(Routes.PLANNER, "برنامه‌ریزی", Icons.Rounded.CalendarMonth, Icons.Outlined.CalendarMonth),
)

@Composable
fun DarsYarApp(
    mainViewModel: MainViewModel = viewModel(),
    aiTutorViewModel: AiTutorViewModel = viewModel(),
) {
    val profile by mainViewModel.userProfile.collectAsStateWithLifecycle()
    val tasks by mainViewModel.studyTasks.collectAsStateWithLifecycle()
    val quizRecords by mainViewModel.quizRecords.collectAsStateWithLifecycle()
    val quizState by mainViewModel.quizState.collectAsStateWithLifecycle()
    val aiPlanState by mainViewModel.aiPlanState.collectAsStateWithLifecycle()

    val tutorContext by aiTutorViewModel.contextState.collectAsStateWithLifecycle()
    val tutorSessions by aiTutorViewModel.sessions.collectAsStateWithLifecycle()
    val currentSessionId by aiTutorViewModel.currentSessionId.collectAsStateWithLifecycle()
    val tutorMessages by aiTutorViewModel.messages.collectAsStateWithLifecycle()
    val tutorStreamState by aiTutorViewModel.streamState.collectAsStateWithLifecycle()

    if (profile == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(SoftLavenderBg),
            contentAlignment = Alignment.Center,
        ) {
            CircularProgressIndicator(color = PurplePrimary)
        }
        return
    }

    val currentProfile = profile!!
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    var stepByStepBookId by remember { mutableStateOf<String?>(null) }
    var stepByStepLesson by remember { mutableIntStateOf(1) }
    var showAiPlanSheet by remember { mutableStateOf(false) }

    val startDestination = remember {
        if (currentProfile.isGradeSelected) Routes.HOME else Routes.GRADE_SELECT
    }

    LaunchedEffect(currentProfile.gradeNumber, currentProfile.major) {
        if (currentProfile.isGradeSelected) {
            aiTutorViewModel.syncInitialContext(currentProfile.gradeNumber, currentProfile.major)
        }
    }

    val showChrome = currentRoute in bottomTabs.map { it.route }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 700.dp

        val navigateToTab: (String) -> Unit = { route ->
            navController.navigate(route) {
                popUpTo(navController.graph.findStartDestination().id) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }

        val navigateToTutorWith: (String?, Int) -> Unit = { bookId, lesson ->
            aiTutorViewModel.syncInitialContext(
                gradeNumber = currentProfile.gradeNumber,
                major = currentProfile.major,
                preferredBookId = bookId,
                lesson = lesson,
            )
            navController.navigate(Routes.AI_TUTOR) {
                launchSingleTop = true
            }
        }

        Scaffold(
            containerColor = SoftLavenderBg,
            contentWindowInsets = WindowInsets.statusBars,
            bottomBar = {
                if (showChrome && !useRail) {
                    NavigationBar(
                        containerColor = PureWhite,
                        windowInsets = WindowInsets.navigationBars,
                    ) {
                        bottomTabs.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateToTab(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label,
                                    )
                                },
                                label = { Text(tab.label) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = PurplePrimary,
                                    selectedTextColor = PurplePrimary,
                                    indicatorColor = PurpleContainer,
                                    unselectedIconColor = InkMuted,
                                    unselectedTextColor = InkMuted,
                                ),
                                modifier = Modifier.testTag("nav_tab_${tab.route}"),
                            )
                        }
                    }
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (showChrome && useRail) {
                    NavigationRail(
                        containerColor = PureWhite,
                        modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars),
                    ) {
                        bottomTabs.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateToTab(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label,
                                    )
                                },
                                label = { Text(tab.label) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = PurplePrimary,
                                    selectedTextColor = PurplePrimary,
                                    indicatorColor = PurpleContainer,
                                    unselectedIconColor = InkMuted,
                                    unselectedTextColor = InkMuted,
                                ),
                            )
                        }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = startDestination,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                        .let { mod ->
                            if (!showChrome) mod.windowInsetsPadding(WindowInsets.navigationBars)
                            else mod
                        },
                ) {
                    composable(Routes.GRADE_SELECT) {
                        GradeSelectionScreen(
                            initialGrade = currentProfile.gradeNumber,
                            initialMajor = currentProfile.major,
                            showBackButton = currentProfile.isGradeSelected,
                            onBack = { navController.popBackStack() },
                            onConfirm = { grade, major ->
                                mainViewModel.saveGradeSelection(grade, major) {
                                    aiTutorViewModel.syncInitialContext(grade, major)
                                    navController.navigate(Routes.HOME) {
                                        popUpTo(0) { inclusive = true }
                                        launchSingleTop = true
                                    }
                                }
                            },
                        )
                    }

                    composable(Routes.HOME) {
                        HomeScreen(
                            gradeNumber = currentProfile.gradeNumber,
                            major = currentProfile.major,
                            tasks = tasks,
                            quizRecords = quizRecords,
                            onChangeGrade = { navController.navigate(Routes.GRADE_SELECT) },
                            onOpenAllBooks = { navigateToTab(Routes.BOOKS) },
                            onBookClick = { book ->
                                stepByStepBookId = book.id
                                stepByStepLesson = 1
                                navController.navigate(Routes.STEP_BY_STEP)
                            },
                            onOpenSampleExams = { navController.navigate(Routes.SAMPLE_EXAMS) },
                            onOpenQuiz = {
                                mainViewModel.resetQuiz()
                                navController.navigate(Routes.QUIZ)
                            },
                            onOpenStepByStep = {
                                stepByStepBookId = null
                                stepByStepLesson = 1
                                navController.navigate(Routes.STEP_BY_STEP)
                            },
                            onOpenPlanner = { navigateToTab(Routes.PLANNER) },
                            onOpenAiTutor = { navigateToTab(Routes.AI_TUTOR) },
                        )
                    }

                    composable(Routes.BOOKS) {
                        BooksCatalogScreen(
                            gradeNumber = currentProfile.gradeNumber,
                            major = currentProfile.major,
                            showBackButton = false,
                            onBack = { navController.popBackStack() },
                            onOpenStepByStep = { book, lesson ->
                                stepByStepBookId = book.id
                                stepByStepLesson = lesson
                                navController.navigate(Routes.STEP_BY_STEP)
                            },
                            onOpenSampleExams = { navController.navigate(Routes.SAMPLE_EXAMS) },
                            onOpenQuizForBook = { book ->
                                mainViewModel.startBuiltInQuiz(book)
                                navController.navigate(Routes.QUIZ)
                            },
                            onAskAiTutor = { book, lesson ->
                                navigateToTutorWith(book.id, lesson)
                            },
                        )
                    }

                    composable(Routes.AI_TUTOR) {
                        AiTutorScreen(
                            contextState = tutorContext,
                            userMajor = currentProfile.major,
                            sessions = tutorSessions,
                            currentSessionId = currentSessionId,
                            messages = tutorMessages,
                            streamState = tutorStreamState,
                            showBackButton = false,
                            onBack = { navController.popBackStack() },
                            onStartNewChat = { aiTutorViewModel.startNewChat() },
                            onOpenSession = { session -> aiTutorViewModel.openSession(session, currentProfile.major) },
                            onDeleteSession = { id -> aiTutorViewModel.deleteSession(id) },
                            onSelectGrade = { grade, major -> aiTutorViewModel.selectGrade(grade, major) },
                            onSelectFreeMode = { aiTutorViewModel.selectFreeMode() },
                            onSelectBook = { book -> aiTutorViewModel.selectBook(book) },
                            onSelectLesson = { lesson -> aiTutorViewModel.selectLesson(lesson) },
                            onSendMessage = { text -> aiTutorViewModel.sendMessage(text) },
                            onDismissError = { aiTutorViewModel.dismissError() },
                            onOpenAiPlanGenerator = {
                                mainViewModel.resetAiPlanState()
                                showAiPlanSheet = true
                            },
                            onLaunchInteractiveAiQuiz = { book, lesson ->
                                navController.navigate(Routes.QUIZ)
                                mainViewModel.startAiQuiz(
                                    gradeNumber = tutorContext.gradeNumber,
                                    major = tutorContext.major,
                                    book = book,
                                    lessonNumber = lesson,
                                )
                            },
                        )
                    }

                    composable(Routes.PLANNER) {
                        StudyPlannerScreen(
                            gradeNumber = currentProfile.gradeNumber,
                            tasks = tasks,
                            showBackButton = false,
                            onBack = { navController.popBackStack() },
                            onOpenAiPlanGenerator = {
                                mainViewModel.resetAiPlanState()
                                showAiPlanSheet = true
                            },
                            onAddTask = { title, subject, day, duration ->
                                mainViewModel.addStudyTask(
                                    title = title,
                                    subject = subject,
                                    dayOfWeek = day,
                                    durationMinutes = duration,
                                    gradeNumber = currentProfile.gradeNumber,
                                )
                            },
                            onToggleTask = { id, done -> mainViewModel.toggleStudyTask(id, done) },
                            onDeleteTask = { id -> mainViewModel.deleteStudyTask(id) },
                        )
                    }

                    composable(Routes.SAMPLE_EXAMS) {
                        SampleExamsScreen(
                            gradeNumber = currentProfile.gradeNumber,
                            major = currentProfile.major,
                            onBack = { navController.popBackStack() },
                            onAskAiAboutExam = { bookId ->
                                navigateToTutorWith(bookId, 1)
                            },
                        )
                    }

                    composable(Routes.QUIZ) {
                        QuizScreen(
                            gradeNumber = currentProfile.gradeNumber,
                            major = currentProfile.major,
                            quizState = quizState,
                            records = quizRecords,
                            onBack = { navController.popBackStack() },
                            onStartBuiltInQuiz = { book -> mainViewModel.startBuiltInQuiz(book) },
                            onStartAiQuiz = { book, lesson ->
                                mainViewModel.startAiQuiz(
                                    gradeNumber = currentProfile.gradeNumber,
                                    major = currentProfile.major,
                                    book = book,
                                    lessonNumber = lesson,
                                )
                            },
                            onSelectOption = { idx -> mainViewModel.selectQuizOption(idx) },
                            onNextQuestion = { mainViewModel.nextQuizQuestion(currentProfile.gradeNumber) },
                            onResetQuiz = { mainViewModel.resetQuiz() },
                        )
                    }

                    composable(Routes.STEP_BY_STEP) {
                        StepByStepScreen(
                            gradeNumber = currentProfile.gradeNumber,
                            major = currentProfile.major,
                            initialBookId = stepByStepBookId,
                            initialLesson = stepByStepLesson,
                            onBack = { navController.popBackStack() },
                            onAskAiTutor = { book, lesson ->
                                navigateToTutorWith(book.id, lesson)
                            },
                        )
                    }
                }
            }
        }

        if (showAiPlanSheet) {
            AiStudyPlanSheet(
                gradeNumber = currentProfile.gradeNumber,
                major = currentProfile.major,
                planState = aiPlanState,
                onDismiss = { showAiPlanSheet = false },
                onGenerate = { dailyHours, goal, prioritySubjects, extraNotes ->
                    mainViewModel.generateAiStudyPlan(
                        gradeNumber = currentProfile.gradeNumber,
                        major = currentProfile.major,
                        dailyHours = dailyHours,
                        goal = goal,
                        prioritySubjects = prioritySubjects,
                        extraNotes = extraNotes,
                    )
                },
                onApply = { replacePending ->
                    mainViewModel.applyGeneratedStudyPlan(
                        gradeNumber = currentProfile.gradeNumber,
                        replacePending = replacePending,
                        onApplied = {
                            showAiPlanSheet = false
                            navigateToTab(Routes.PLANNER)
                        },
                    )
                },
                onReset = { mainViewModel.resetAiPlanState() },
            )
        }
    }
}
