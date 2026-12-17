package com.enzatech.habitos.ui.routines

import androidx.annotation.StringRes
import com.enzatech.habitos.data.db.LifeAreaEntity
import com.enzatech.habitos.data.db.RoutineEntity
import com.enzatech.habitos.data.db.RoutineStepEntity
import java.util.UUID

data class RoutineStepDraft(
    val localId: String = UUID.randomUUID().toString(),
    val title: String,
    val durationMin: Int,
)

data class RoutineListItem(
    val routine: RoutineEntity,
    val steps: List<RoutineStepEntity>,
    val area: LifeAreaEntity?,
    val totalMinutes: Int,
)

data class RoutineEditorUiState(
    val routineId: Long = 0L,
    val name: String = "",
    val areaId: Long? = null,
    val daysMask: Int = 0b1111111,
    val startMinute: Int? = null,
    val isEssential: Boolean = false,
    val steps: List<RoutineStepDraft> = emptyList(),
    val newStepTitle: String = "",
    val newStepMinutesText: String = "5",
    @param:StringRes val gentleMessageRes: Int? = null,
) {
    val isNew: Boolean get() = routineId == 0L
}

data class RoutinesUiState(
    val routines: List<RoutineListItem> = emptyList(),
    val areas: List<LifeAreaEntity> = emptyList(),
    val editorState: RoutineEditorUiState? = null,
    val isLoading: Boolean = true,
)

sealed interface RoutineEditorAction {
    data class NameChanged(val name: String) : RoutineEditorAction
    data class AreaSelected(val areaId: Long) : RoutineEditorAction
    data class DayToggled(val dayIndex: Int) : RoutineEditorAction
    data class StartTimePicked(val minuteOfDay: Int?) : RoutineEditorAction
    data class EssentialToggled(val enabled: Boolean) : RoutineEditorAction
    data class NewStepTitleChanged(val title: String) : RoutineEditorAction
    data class NewStepMinutesChanged(val text: String) : RoutineEditorAction
    data object AddStep : RoutineEditorAction
    data class MoveStepUp(val index: Int) : RoutineEditorAction
    data class MoveStepDown(val index: Int) : RoutineEditorAction
    data class RemoveStep(val localId: String) : RoutineEditorAction
}
