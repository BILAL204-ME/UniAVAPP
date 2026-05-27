package com.bilal.moyennepro.ui.semester

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

/**
 * Main screen for semester overview and grade management.
 * Adheres to Material 3 Expressive and RTL-safe layouts.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SemesterScreen(
    state: SemesterUiState,
    onEvent: (SemesterUiEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()

    Scaffold(
        topBar = {
            Column {
                CenterAlignedTopAppBar(
                    title = { Text("MoyennePro", fontWeight = FontWeight.Bold) },
                    scrollBehavior = scrollBehavior
                )
                SemesterTabs(
                    selectedSemester = state.selectedSemester,
                    onSemesterSelected = { onEvent(SemesterUiEvent.SemesterSelected(it)) }
                )
            }
        },
        bottomBar = {
            if (state.items.isNotEmpty()) {
                BottomSummary(
                    average = state.average,
                    isAdmis = state.isAdmis,
                    modifier = Modifier
                        .navigationBarsPadding()
                        .padding(16.dp)
                )
            }
        },
        modifier = modifier
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize()) {
            if (state.isLoading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            } else if (state.error != null) {
                Text(
                    text = state.error,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.align(Alignment.Center).padding(16.dp)
                )
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    contentPadding = PaddingValues(16.dp),
                    modifier = Modifier.fillMaxSize(),
                ) {
                    items(
                        items = state.items,
                        key = { it.id },
                    ) { item ->
                        ModuleCard(
                            item = item,
                            onClick = { onEvent(SemesterUiEvent.ModuleClicked(item)) },
                        )
                    }
                }
            }
        }

        if (state.editingModule != null) {
            EditGradeBottomSheet(
                module = state.editingModule,
                onDismiss = { onEvent(SemesterUiEvent.DismissEdit) },
                onSave = { exam, td, tp ->
                    onEvent(SemesterUiEvent.UpdateGrade(state.editingModule.id, exam, td, tp))
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SemesterTabs(
    selectedSemester: Int,
    onSemesterSelected: (Int) -> Unit,
) {
    PrimaryTabRow(
        selectedTabIndex = selectedSemester - 1,
        containerColor = MaterialTheme.colorScheme.surface,
        divider = {}
    ) {
        Tab(
            selected = selectedSemester == 1,
            onClick = { onSemesterSelected(1) },
            text = { Text("Semestre 1") }
        )
        Tab(
            selected = selectedSemester == 2,
            onClick = { onSemesterSelected(2) },
            text = { Text("Semestre 2") }
        )
    }
}

@Composable
private fun ModuleCard(
    item: ModuleUiItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val gradeColor = gradeColor(item.finalGrade)
    val animatedColor by animateColorAsState(gradeColor, label = "gradeColor")

    ElevatedCard(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .semantics { contentDescription = "Module ${item.name}, Moyenne ${item.finalGrade ?: "Non calculée"}" },
        shape = MaterialTheme.shapes.extraLarge,
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = item.name,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.padding(start = 8.dp)
                ) {
                    Text(
                        text = "x${item.coefficient}",
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(24.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                if (item.hasTd || item.hasTp) {
                    GradeInfo(label = "CC", value = item.ccAverage)
                }
                GradeInfo(label = "Examen", value = item.examGrade)
                GradeInfo(
                    label = "Moyenne",
                    value = item.finalGrade,
                    valueColor = animatedColor,
                    isMain = true
                )
            }
        }
    }
}

@Composable
private fun GradeInfo(
    label: String,
    value: Float?,
    modifier: Modifier = Modifier,
    valueColor: Color = MaterialTheme.colorScheme.onSurface,
    isMain: Boolean = false
) {
    Column(modifier = modifier) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value?.let { "%.2f".format(it) } ?: "—",
            style = if (isMain) MaterialTheme.typography.headlineSmall else MaterialTheme.typography.titleLarge,
            fontWeight = if (isMain) FontWeight.Bold else FontWeight.SemiBold,
            color = valueColor,
        )
    }
}

@Composable
private fun BottomSummary(
    average: Float?,
    isAdmis: Boolean?,
    modifier: Modifier = Modifier,
) {
    ElevatedCard(
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        ),
        shape = MaterialTheme.shapes.extraLarge,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.padding(20.dp).fillMaxWidth(),
        ) {
            Column {
                Text(
                    text = "Moyenne Générale",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                    text = average?.let { "%.2f".format(it) } ?: "—",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
            if (isAdmis != null) {
                Surface(
                    color = if (isAdmis) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                    shape = CircleShape,
                ) {
                    Text(
                        text = if (isAdmis) "ADMIS" else "RATTRAPAGE",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EditGradeBottomSheet(
    module: ModuleUiItem,
    onDismiss: () -> Unit,
    onSave: (Float?, List<Float>, List<Float>) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState()
    val focusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current
    
    var examText by remember { mutableStateOf(module.examGrade?.toString() ?: "") }
    var tdText by remember { mutableStateOf(module.tdGrades.firstOrNull()?.toString() ?: "") }
    var tpText by remember { mutableStateOf(module.tpGrades.firstOrNull()?.toString() ?: "") }

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
    ) {
        Column(
            modifier = Modifier
                .padding(horizontal = 24.dp)
                .padding(bottom = 48.dp)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Modifier ${module.name}",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )

            OutlinedTextField(
                value = examText,
                onValueChange = { examText = it },
                label = { Text("Note Examen") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(focusRequester),
                singleLine = true
            )

            if (module.hasTd) {
                OutlinedTextField(
                    value = tdText,
                    onValueChange = { tdText = it },
                    label = { Text("Note TD") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            }

            if (module.hasTp) {
                OutlinedTextField(
                    value = tpText,
                    onValueChange = { tpText = it },
                    label = { Text("Note TP") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            }

            Button(
                onClick = {
                    val exam = examText.toFloatOrNull()
                    val td = if (module.hasTd) listOfNotNull(tdText.toFloatOrNull()) else emptyList()
                    val tp = if (module.hasTp) listOfNotNull(tpText.toFloatOrNull()) else emptyList()
                    onSave(exam, td, tp)
                    keyboardController?.hide()
                },
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large
            ) {
                Text("Enregistrer")
            }
            
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun gradeColor(finalGrade: Float?): Color {
    val cs = MaterialTheme.colorScheme
    val grade = finalGrade ?: return cs.onSurfaceVariant
    return when {
        grade < 10f -> cs.error
        grade < 12f -> Color(0xFFFFA500) // Orange
        else -> cs.primary
    }
}
