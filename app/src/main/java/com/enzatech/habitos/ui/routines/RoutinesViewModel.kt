package com.enzatech.habitos.ui.routines

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.enzatech.habitos.R
import com.enzatech.habitos.data.db.LifeAreaEntity
import com.enzatech.habitos.data.db.RoutineEntity
import com.enzatech.habitos.data.db.RoutineStepEntity
import com.enzatech.habitos.data.db.RoutineWithSteps
import com.enzatech.habitos.data.repo.AreaRepository
import com.enzatech.habitos.data.repo.RoutineRepository
import com.enzatech.habitos.domain.RoutineTemplateSpec
import com.enzatech.habitos.domain.RoutineTemplates
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel for the Routines list, templates, and routine editor modal.
 */
class RoutinesViewModel(
    private val routineRepository: RoutineRepository,
    private val areaRepository: AreaRepository,
    private val onReminderRoutineSaved: () -> Unit = {},
) : ViewModel() {
    private val editorState = MutableStateFlow<RoutineEditorUiState?>(null)

    val uiState: StateFlow<RoutinesUiState> = combine(
        routineRepository.observeAllRoutines(),
        areaRepository.observeAreas(),
        editorState,
    ) { routines, areas, editor ->
        val areaById = areas.associateBy { it.id }
        RoutinesUiState(
            routines = routines.map { item -> item.toListItem(areaById) },
            areas = areas,
            editorState = editor,
            isLoading = false,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = RoutinesUiState(),
    )

    private fun RoutineWithSteps.toListItem(areaById: Map<Long, LifeAreaEntity>): RoutineListItem =
        RoutineListItem(
            routine = routine,
            steps = steps,
            area = routine.areaId?.let(areaById::get),
            totalMinutes = steps.sumOf { it.durationMin },
        )

    fun createFromTemplate(template: RoutineTemplateSpec) {
        viewModelScope.launch {
            val areaId = uiState.value.areas.firstOrNull {
                it.name.equals(template.preferredAreaName, ignoreCase = true)
            }?.id
            routineRepository.saveRoutine(
                routine = RoutineEntity(
                    name = template.name,
                    areaId = areaId,
                    daysMask = 0b1111111,
                    startMinute = null,
                    isEssential = true,
                    isActive = true,
                ),
                steps = RoutineTemplates.toSteps(template.steps),
            )
        }
    }

    fun openNewRoutineEditor() {
        editorState.value = RoutineEditorUiState()
    }

    fun openEditRoutineEditor(item: RoutineListItem) {
        editorState.value = RoutineEditorUiState(
            routineId = item.routine.id,
            name = item.routine.name,
            areaId = item.routine.areaId,
            daysMask = item.routine.daysMask,
            startMinute = item.routine.startMinute,
            isEssential = item.routine.isEssential,
            steps = item.steps.map { step ->
                RoutineStepDraft(
                    localId = "step_${step.id}",
                    title = step.title,
                    durationMin = step.durationMin,
                )
            },
        )
    }

    fun dismissEditor() {
        editorState.value = null
    }

    fun onEditorAction(action: RoutineEditorAction) {
        editorState.update { current ->
            current ?: return@update null
            when (action) {
                is RoutineEditorAction.NameChanged -> current.copy(name = action.name, gentleMessageRes = null)
                is RoutineEditorAction.AreaSelected -> current.copy(
                    areaId = if (current.areaId == action.areaId) null else action.areaId,
                )
                is RoutineEditorAction.DayToggled -> {
                    val bit = 1 shl action.dayIndex.coerceIn(0, 6)
                    current.copy(daysMask = current.daysMask xor bit, gentleMessageRes = null)
                }
                is RoutineEditorAction.StartTimePicked -> current.copy(startMinute = action.minuteOfDay)
                is RoutineEditorAction.EssentialToggled -> current.copy(isEssential = action.enabled)
                is RoutineEditorAction.NewStepTitleChanged -> current.copy(
                    newStepTitle = action.title,
                    gentleMessageRes = null,
                )
                is RoutineEditorAction.NewStepMinutesChanged -> current.copy(
                    newStepMinutesText = action.text.filter { it.isDigit() }.take(3),
                )
                RoutineEditorAction.AddStep -> addStepDraft(current)
                is RoutineEditorAction.MoveStepUp -> moveStep(current, action.index, action.index - 1)
                is RoutineEditorAction.MoveStepDown -> moveStep(current, action.index, action.index + 1)
                is RoutineEditorAction.RemoveStep -> current.copy(
                    steps = current.steps.filterNot { it.localId == action.localId },
                )
            }
        }
    }

    private fun addStepDraft(current: RoutineEditorUiState): RoutineEditorUiState {
        val trimmed = current.newStepTitle.trim()
        if (trimmed.isEmpty()) return current
        val minutes = (current.newStepMinutesText.toIntOrNull() ?: 5).coerceIn(1, 240)
        return current.copy(
            steps = current.steps + RoutineStepDraft(title = trimmed, durationMin = minutes),
            newStepTitle = "",
            newStepMinutesText = "5",
            gentleMessageRes = null,
        )
    }

    private fun moveStep(current: RoutineEditorUiState, from: Int, to: Int): RoutineEditorUiState {
        if (from !in current.steps.indices || to !in current.steps.indices || from == to) {
            return current
        }
        val mutable = current.steps.toMutableList()
        val moved = mutable.removeAt(from)
        mutable.add(to, moved)
        return current.copy(steps = mutable)
    }

    fun saveEditor() {
        val current = editorState.value ?: return
        val pendingSteps = if (current.newStepTitle.isNotBlank()) addStepDraft(current) else current
        if (pendingSteps.name.isBlank()) {
            editorState.value = pendingSteps.copy(gentleMessageRes = R.string.routines_editor_name_required)
            return
        }
        if (pendingSteps.daysMask == 0) {
            editorState.value = pendingSteps.copy(gentleMessageRes = R.string.routines_editor_days_required)
            return
        }
        if (pendingSteps.steps.isEmpty()) {
            editorState.value = pendingSteps.copy(gentleMessageRes = R.string.routines_editor_steps_required)
            return
        }

        viewModelScope.launch {
            val routine = RoutineEntity(
                id = pendingSteps.routineId,
                name = pendingSteps.name.trim(),
                areaId = pendingSteps.areaId,
                daysMask = pendingSteps.daysMask,
                startMinute = pendingSteps.startMinute,
                isEssential = pendingSteps.isEssential,
                isActive = true,
            )
            val steps = pendingSteps.steps.mapIndexed { index, draft ->
                RoutineStepEntity(
                    routineId = pendingSteps.routineId,
                    title = draft.title.trim(),
                    durationMin = draft.durationMin,
                    sortOrder = index,
                )
            }
            routineRepository.saveRoutine(routine, steps)
            if (routine.startMinute != null) {
                onReminderRoutineSaved()
            }
            editorState.value = null
        }
    }

    fun deleteCurrentRoutine() {
        val routineId = editorState.value?.routineId ?: return
        if (routineId <= 0L) return
        viewModelScope.launch {
            routineRepository.deleteRoutine(routineId)
            editorState.value = null
        }
    }
}
