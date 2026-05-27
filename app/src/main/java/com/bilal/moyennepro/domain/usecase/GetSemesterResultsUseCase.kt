package com.bilal.moyennepro.domain.usecase

import com.bilal.moyennepro.domain.calculator.GradeCalculator
import com.bilal.moyennepro.domain.common.Result
import com.bilal.moyennepro.domain.model.Grade
import com.bilal.moyennepro.domain.model.ModuleResult
import com.bilal.moyennepro.domain.repository.GradesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class GetSemesterResultsUseCase @Inject constructor(
    private val repository: GradesRepository,
) {
    operator fun invoke(semester: Int): Flow<Result<List<ModuleResult>>> =
        repository.observeModules(semester)
            .combine(repository.observeGrades()) { modulesResult, gradesResult ->
                modulesResult to gradesResult
            }
            .map { (modulesResult, gradesResult) ->
                when {
                    modulesResult is Result.Err -> Result.Err(modulesResult.failure)
                    gradesResult is Result.Err -> Result.Err(gradesResult.failure)
                    modulesResult is Result.Ok && gradesResult is Result.Ok -> {
                        val gradeByModuleId: Map<String, Grade> = gradesResult.value.associateBy { it.moduleId }

                        val results = modulesResult.value.map { module ->
                            val grade = gradeByModuleId[module.id] ?: Grade(
                                moduleId = module.id,
                                examGrade = null,
                                tdGrades = emptyList(),
                                tpGrades = emptyList(),
                                isLocked = false,
                                isRattrapage = false,
                            )

                            val ccAvg = GradeCalculator.calculateCC(
                                tdGrades = grade.tdGrades,
                                tpGrades = grade.tpGrades,
                            )
                            val final = GradeCalculator.calculateFinalGrade(
                                ccAverage = ccAvg,
                                examGrade = grade.examGrade,
                                ccWeight = module.ccWeight,
                                examWeight = module.examWeight,
                            )

                            ModuleResult(
                                module = module,
                                grade = grade,
                                ccAverage = ccAvg,
                                finalGrade = final,
                                isPassing = (final ?: 0f) >= 10f,
                            )
                        }

                        Result.Ok(results)
                    }

                    else -> error("Unhandled Result combination")
                }
            }
}

