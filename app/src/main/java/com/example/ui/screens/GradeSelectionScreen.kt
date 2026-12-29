package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.CurriculumCatalog
import com.example.data.model.EducationStage
import com.example.data.model.Major
import com.example.data.model.toPersianDigits
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.OutlineSubtle
import com.example.ui.theme.PureWhite
import com.example.ui.theme.PurpleContainer
import com.example.ui.theme.PurpleDark
import com.example.ui.theme.PurplePrimary
import com.example.ui.theme.SelectedRed
import com.example.ui.theme.SelectedRedBorder
import com.example.ui.theme.SelectedRedContainer
import com.example.ui.theme.SoftLavenderBg
import com.example.ui.theme.SurfaceLavender

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GradeSelectionScreen(
    initialGrade: Int,
    initialMajor: Major,
    showBackButton: Boolean = false,
    onBack: () -> Unit = {},
    onConfirm: (gradeNumber: Int, major: Major) -> Unit,
) {
    val initialStage = remember(initialGrade) { CurriculumCatalog.gradeInfo(initialGrade).stage }
    var selectedStage by remember { mutableStateOf(initialStage) }
    var selectedGrade by remember { mutableIntStateOf(initialGrade.coerceIn(1, 12)) }
    var selectedMajor by remember {
        mutableStateOf(
            if (initialStage == EducationStage.HIGH_SCHOOL && initialMajor == Major.NONE) {
                Major.MATH
            } else {
                initialMajor
            }
        )
    }

    val isSelectionComplete = selectedStage != EducationStage.HIGH_SCHOOL || selectedMajor != Major.NONE

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PureWhite)
            .statusBarsPadding(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .align(Alignment.TopCenter),
        ) {
            // Clean white & purple header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(SurfaceLavender, PureWhite),
                        )
                    )
                    .padding(horizontal = 20.dp, vertical = 18.dp),
            ) {
                if (showBackButton) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .testTag("grade_back_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "بازگشت",
                            tint = PurplePrimary,
                        )
                    }
                }

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(
                        modifier = Modifier
                            .size(58.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(PurplePrimary),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.School,
                            contentDescription = "درس‌یار",
                            tint = PureWhite,
                            modifier = Modifier.size(32.dp),
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = "انتخاب مقطع تحصیلی",
                        style = MaterialTheme.typography.headlineMedium,
                        color = InkPrimary,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "برای نمایش کتاب‌ها، نمونه سوالات و معلم هوش مصنوعی، مقطع و پایه خود را انتخاب کنید",
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkSecondary,
                        textAlign = TextAlign.Center,
                    )
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                StageOptionCard(
                    stage = EducationStage.ELEMENTARY,
                    icon = Icons.Rounded.AutoStories,
                    isSelected = selectedStage == EducationStage.ELEMENTARY,
                    selectedGrade = selectedGrade,
                    selectedMajor = selectedMajor,
                    onSelectStage = {
                        selectedStage = EducationStage.ELEMENTARY
                        if (selectedGrade !in EducationStage.ELEMENTARY.grades) {
                            selectedGrade = 1
                        }
                        selectedMajor = Major.NONE
                    },
                    onSelectGrade = { grade ->
                        selectedStage = EducationStage.ELEMENTARY
                        selectedGrade = grade
                        selectedMajor = Major.NONE
                    },
                    onSelectMajor = {},
                )

                StageOptionCard(
                    stage = EducationStage.MIDDLE_SCHOOL,
                    icon = Icons.Rounded.MenuBook,
                    isSelected = selectedStage == EducationStage.MIDDLE_SCHOOL,
                    selectedGrade = selectedGrade,
                    selectedMajor = selectedMajor,
                    onSelectStage = {
                        selectedStage = EducationStage.MIDDLE_SCHOOL
                        if (selectedGrade !in EducationStage.MIDDLE_SCHOOL.grades) {
                            selectedGrade = 7
                        }
                        selectedMajor = Major.NONE
                    },
                    onSelectGrade = { grade ->
                        selectedStage = EducationStage.MIDDLE_SCHOOL
                        selectedGrade = grade
                        selectedMajor = Major.NONE
                    },
                    onSelectMajor = {},
                )

                StageOptionCard(
                    stage = EducationStage.HIGH_SCHOOL,
                    icon = Icons.Rounded.Science,
                    isSelected = selectedStage == EducationStage.HIGH_SCHOOL,
                    selectedGrade = selectedGrade,
                    selectedMajor = selectedMajor,
                    onSelectStage = {
                        selectedStage = EducationStage.HIGH_SCHOOL
                        if (selectedGrade !in EducationStage.HIGH_SCHOOL.grades) {
                            selectedGrade = 10
                        }
                        if (selectedMajor == Major.NONE) {
                            selectedMajor = Major.MATH
                        }
                    },
                    onSelectGrade = { grade ->
                        selectedStage = EducationStage.HIGH_SCHOOL
                        selectedGrade = grade
                        if (selectedMajor == Major.NONE) {
                            selectedMajor = Major.MATH
                        }
                    },
                    onSelectMajor = { major ->
                        selectedStage = EducationStage.HIGH_SCHOOL
                        if (selectedGrade !in EducationStage.HIGH_SCHOOL.grades) {
                            selectedGrade = 10
                        }
                        selectedMajor = major
                    },
                )

                // Current selection summary banner
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = SoftLavenderBg,
                    border = BorderStroke(1.dp, PurpleContainer),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = SelectedRed,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "انتخاب فعلی: ${CurriculumCatalog.formatGradeWithMajor(selectedGrade, selectedMajor)}",
                            style = MaterialTheme.typography.labelLarge,
                            color = PurpleDark,
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))
            }

            // Bottom purple CTA button: ثبت و ورود
            Surface(
                color = PureWhite,
                shadowElevation = 8.dp,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                ) {
                    Button(
                        onClick = {
                            val majorToSave = if (selectedStage == EducationStage.HIGH_SCHOOL) {
                                selectedMajor.takeIf { it != Major.NONE } ?: Major.MATH
                            } else {
                                Major.NONE
                            }
                            onConfirm(selectedGrade, majorToSave)
                        },
                        enabled = isSelectionComplete,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PurplePrimary,
                            contentColor = PureWhite,
                        ),
                        contentPadding = PaddingValues(vertical = 14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 54.dp)
                            .testTag("confirm_grade_button"),
                    ) {
                        Text(
                            text = "ثبت و ورود",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StageOptionCard(
    stage: EducationStage,
    icon: ImageVector,
    isSelected: Boolean,
    selectedGrade: Int,
    selectedMajor: Major,
    onSelectStage: () -> Unit,
    onSelectGrade: (Int) -> Unit,
    onSelectMajor: (Major) -> Unit,
) {
    val borderColor = if (isSelected) SelectedRed else OutlineSubtle
    val backgroundColor = if (isSelected) SelectedRedContainer else PureWhite
    val iconBg = if (isSelected) SelectedRed else PurpleContainer
    val iconTint = if (isSelected) PureWhite else PurplePrimary

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onSelectStage)
            .testTag("stage_card_${stage.name.lowercase()}"),
        shape = RoundedCornerShape(20.dp),
        color = backgroundColor,
        border = BorderStroke(if (isSelected) 2.dp else 1.dp, borderColor),
        shadowElevation = if (isSelected) 3.dp else 1.dp,
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(iconBg),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = stage.title,
                        tint = iconTint,
                        modifier = Modifier.size(26.dp),
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stage.title,
                        style = MaterialTheme.typography.titleLarge,
                        color = if (isSelected) SelectedRed else InkPrimary,
                    )
                    Text(
                        text = stage.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSecondary,
                    )
                }
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(if (isSelected) SelectedRed else OutlineSubtle),
                    contentAlignment = Alignment.Center,
                ) {
                    if (isSelected) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = "انتخاب شده",
                            tint = PureWhite,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }

            AnimatedVisibility(
                visible = isSelected,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut(),
            ) {
                Column(modifier = Modifier.padding(top = 14.dp)) {
                    Text(
                        text = "پایه تحصیلی خود را انتخاب کنید:",
                        style = MaterialTheme.typography.labelLarge,
                        color = InkPrimary,
                    )
                    Spacer(Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        stage.grades.forEach { grade ->
                            val isGradeSelected = selectedGrade == grade
                            SelectableRedChip(
                                label = "پایه ${grade.toPersianDigits()}",
                                isSelected = isGradeSelected,
                                onClick = { onSelectGrade(grade) },
                                testTag = "grade_chip_$grade",
                            )
                        }
                    }

                    if (stage == EducationStage.HIGH_SCHOOL) {
                        Spacer(Modifier.height(14.dp))
                        Text(
                            text = "رشته تحصیلی:",
                            style = MaterialTheme.typography.labelLarge,
                            color = InkPrimary,
                        )
                        Spacer(Modifier.height(8.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Major.highSchoolMajors.forEach { major ->
                                val isMajorSelected = selectedMajor == major
                                SelectableRedChip(
                                    label = major.shortTitle,
                                    isSelected = isMajorSelected,
                                    onClick = { onSelectMajor(major) },
                                    testTag = "major_chip_${major.id}",
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SelectableRedChip(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    testTag: String,
) {
    Surface(
        modifier = Modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(14.dp),
        color = if (isSelected) SelectedRed else PureWhite,
        border = BorderStroke(1.2.dp, if (isSelected) SelectedRed else SelectedRedBorder),
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (isSelected) PureWhite else InkPrimary,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            )
        }
    }
}
