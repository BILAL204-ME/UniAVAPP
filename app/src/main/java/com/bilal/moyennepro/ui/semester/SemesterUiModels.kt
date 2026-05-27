package com.bilal.moyennepro.ui.semester

import com.bilal.moyennepro.domain.model.ModuleResult

data class ModuleUiItem(
    val id: String,
    val name: String,
    val coefficient: Int,
    val ccAverage: Float?,
    val examGrade: Float?,
    val finalGrade: Float?,
    // Original data for editing
    val tdGrades: List<Float> = emptyList(),
    val tpGrades: List<Float> = emptyList(),
    val hasTd: Boolean = true,
    val hasTp: Boolean = true,
)

data class SemesterUiState(
    val selectedSemester: Int = 1,
    val isLoading: Boolean = false,
    val items: List<ModuleUiItem> = emptyList(),
    val average: Float? = null,
    val isAdmis: Boolean? = null,
    val error: String? = null,
    val editingModule: ModuleUiItem? = null,
)

sealed interface SemesterUiEvent {
    data class SemesterSelected(val semester: Int) : SemesterUiEvent
    data class ModuleClicked(val item: ModuleUiItem) : SemesterUiEvent
    data object DismissEdit : SemesterUiEvent
    data class UpdateGrade(
        val moduleId: String,
        val exam: Float?,
        val td: List<Float>,
        val tp: List<Float>,
    ) : SemesterUiEvent
}

internal fun ModuleResult.toUiItem(): ModuleUiItem =
    ModuleUiItem(
        id = module.id,
        name = module.name,
        coefficient = module.coefficient,
        ccAverage = ccAverage,
        examGrade = grade.examGrade,
        finalGrade = finalGrade,
        tdGrades = grade.tdGrades,
        tpGrades = grade.tpGrades,
        hasTd = module.hasTd,
        hasTp = module.hasTp,
    )

