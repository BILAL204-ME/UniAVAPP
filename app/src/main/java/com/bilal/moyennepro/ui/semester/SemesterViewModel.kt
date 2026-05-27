package com.bilal.moyennepro.ui.semester

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bilal.moyennepro.domain.calculator.GradeCalculator
import com.bilal.moyennepro.domain.common.Result
import com.bilal.moyennepro.domain.model.Grade
import com.bilal.moyennepro.domain.usecase.GetSemesterResultsUseCase
import com.bilal.moyennepro.domain.usecase.UpdateGradeUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SemesterViewModel @Inject constructor(
    private val getSemesterResults: GetSemesterResultsUseCase,
    private val updateGrade: UpdateGradeUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(SemesterUiState())
    val state: StateFlow<SemesterUiState> = _state.asStateFlow()

    private var observationJob: Job? = null

    init {
        onEvent(SemesterUiEvent.SemesterSelected(1))
    }

    fun onEvent(event: SemesterUiEvent) {
        when (event) {
            is SemesterUiEvent.SemesterSelected -> {
                _state.update { it.copy(selectedSemester = event.semester, isLoading = true) }
                startObservation(event.semester)
            }
            is SemesterUiEvent.ModuleClicked -> {
                _state.update { it.copy(editingModule = event.item) }
            }
            SemesterUiEvent.DismissEdit -> {
                _state.update { it.copy(editingModule = null) }
            }
            is SemesterUiEvent.UpdateGrade -> {
                updateGradeData(event)
            }
        }
    }

    private fun startObservation(semester: Int) {
        observationJob?.cancel()
        observationJob = viewModelScope.launch {
            getSemesterResults(semester).collectLatest { result ->
                _state.update { current ->
                    when (result) {
                        is Result.Err -> current.copy(isLoading = false, error = result.failure.toString())
                        is Result.Ok -> {
                            val items = result.value
                            val avg = GradeCalculator.calculateSemesterAverage(
                                items.map { it.finalGrade to it.module.coefficient },
                            )
                            current.copy(
                                isLoading = false,
                                items = items.map { it.toUiItem() },
                                average = avg,
                                isAdmis = avg?.let { it >= 10f },
                                error = null
                            )
                        }
                    }
                }
            }
        }
    }

    private fun updateGradeData(event: SemesterUiEvent.UpdateGrade) {
        viewModelScope.launch {
            val grade = Grade(
                moduleId = event.moduleId,
                examGrade = event.exam,
                tdGrades = event.td,
                tpGrades = event.tp,
                isLocked = false,
                isRattrapage = false
            )
            updateGrade(grade)
            _state.update { it.copy(editingModule = null) }
        }
    }
}

