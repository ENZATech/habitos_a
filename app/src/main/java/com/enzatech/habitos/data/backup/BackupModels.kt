package com.enzatech.habitos.data.backup

import com.enzatech.habitos.data.db.FocusSessionEntity
import com.enzatech.habitos.data.db.FocusStatus
import com.enzatech.habitos.data.db.LifeAreaEntity
import com.enzatech.habitos.data.db.RoutineEntity
import com.enzatech.habitos.data.db.RoutineLogEntity
import com.enzatech.habitos.data.db.RoutineStepEntity
import com.enzatech.habitos.data.db.TaskEntity
import com.enzatech.habitos.data.db.TaskStatus
import com.enzatech.habitos.data.prefs.AccentKey
import com.enzatech.habitos.data.prefs.ThemeMode
import com.enzatech.habitos.data.prefs.UserSettings
import com.enzatech.habitos.data.prefs.UserStats
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
data class BackupPayload(
    val schemaVersion: Int = CURRENT_SCHEMA_VERSION,
    val exportedAtMillis: Long = 0L,
    val lifeAreas: List<BackupLifeArea> = emptyList(),
    val tasks: List<BackupTask> = emptyList(),
    val routines: List<BackupRoutine> = emptyList(),
    val routineSteps: List<BackupRoutineStep> = emptyList(),
    val routineLogs: List<BackupRoutineLog> = emptyList(),
    val focusSessions: List<BackupFocusSession> = emptyList(),
    val settings: BackupSettings = BackupSettings(),
    val stats: BackupStats = BackupStats(),
) {
    companion object {
        const val CURRENT_SCHEMA_VERSION = 1
    }
}

@Serializable
data class BackupLifeArea(
    val id: Long,
    val name: String,
    val colorHex: String,
    val iconKey: String,
    val sortOrder: Int,
) {
    fun toEntity(): LifeAreaEntity = LifeAreaEntity(
        id = id,
        name = name,
        colorHex = colorHex,
        iconKey = iconKey,
        sortOrder = sortOrder,
    )

    companion object {
        fun fromEntity(entity: LifeAreaEntity): BackupLifeArea = BackupLifeArea(
            id = entity.id,
            name = entity.name,
            colorHex = entity.colorHex,
            iconKey = entity.iconKey,
            sortOrder = entity.sortOrder,
        )
    }
}

@Serializable
data class BackupTask(
    val id: Long,
    val title: String,
    val notes: String = "",
    val areaId: Long? = null,
    val status: TaskStatus = TaskStatus.INBOX,
    val isBig3: Boolean = false,
    val scheduledEpochDay: Long? = null,
    val startMinute: Int? = null,
    val durationMin: Int = 25,
    val estimateMin: Int? = null,
    val travelMin: Int = 0,
    val parentTaskId: Long? = null,
    val rolledOverCount: Int = 0,
    val reminderEnabled: Boolean = true,
    val completedAtMillis: Long? = null,
    val createdAtMillis: Long,
) {
    fun toEntity(): TaskEntity = TaskEntity(
        id = id,
        title = title,
        notes = notes,
        areaId = areaId,
        status = status,
        isBig3 = isBig3,
        scheduledEpochDay = scheduledEpochDay,
        startMinute = startMinute,
        durationMin = durationMin,
        estimateMin = estimateMin,
        travelMin = travelMin,
        parentTaskId = parentTaskId,
        rolledOverCount = rolledOverCount,
        reminderEnabled = reminderEnabled,
        completedAtMillis = completedAtMillis,
        createdAtMillis = createdAtMillis,
    )

    companion object {
        fun fromEntity(entity: TaskEntity): BackupTask = BackupTask(
            id = entity.id,
            title = entity.title,
            notes = entity.notes,
            areaId = entity.areaId,
            status = entity.status,
            isBig3 = entity.isBig3,
            scheduledEpochDay = entity.scheduledEpochDay,
            startMinute = entity.startMinute,
            durationMin = entity.durationMin,
            estimateMin = entity.estimateMin,
            travelMin = entity.travelMin,
            parentTaskId = entity.parentTaskId,
            rolledOverCount = entity.rolledOverCount,
            reminderEnabled = entity.reminderEnabled,
            completedAtMillis = entity.completedAtMillis,
            createdAtMillis = entity.createdAtMillis,
        )
    }
}

@Serializable
data class BackupRoutine(
    val id: Long,
    val name: String,
    val areaId: Long? = null,
    val daysMask: Int,
    val startMinute: Int? = null,
    val isEssential: Boolean = false,
    val isActive: Boolean = true,
) {
    fun toEntity(): RoutineEntity = RoutineEntity(
        id = id,
        name = name,
        areaId = areaId,
        daysMask = daysMask,
        startMinute = startMinute,
        isEssential = isEssential,
        isActive = isActive,
    )

    companion object {
        fun fromEntity(entity: RoutineEntity): BackupRoutine = BackupRoutine(
            id = entity.id,
            name = entity.name,
            areaId = entity.areaId,
            daysMask = entity.daysMask,
            startMinute = entity.startMinute,
            isEssential = entity.isEssential,
            isActive = entity.isActive,
        )
    }
}

@Serializable
data class BackupRoutineStep(
    val id: Long,
    val routineId: Long,
    val title: String,
    val durationMin: Int,
    val sortOrder: Int,
) {
    fun toEntity(): RoutineStepEntity = RoutineStepEntity(
        id = id,
        routineId = routineId,
        title = title,
        durationMin = durationMin,
        sortOrder = sortOrder,
    )

    companion object {
        fun fromEntity(entity: RoutineStepEntity): BackupRoutineStep = BackupRoutineStep(
            id = entity.id,
            routineId = entity.routineId,
            title = entity.title,
            durationMin = entity.durationMin,
            sortOrder = entity.sortOrder,
        )
    }
}

@Serializable
data class BackupRoutineLog(
    val id: Long,
    val routineId: Long,
    val epochDay: Long,
    val completedStepIds: String = "",
    val finished: Boolean = false,
) {
    fun toEntity(): RoutineLogEntity = RoutineLogEntity(
        id = id,
        routineId = routineId,
        epochDay = epochDay,
        completedStepIds = completedStepIds,
        finished = finished,
    )

    companion object {
        fun fromEntity(entity: RoutineLogEntity): BackupRoutineLog = BackupRoutineLog(
            id = entity.id,
            routineId = entity.routineId,
            epochDay = entity.epochDay,
            completedStepIds = entity.completedStepIds,
            finished = entity.finished,
        )
    }
}

@Serializable
data class BackupFocusSession(
    val id: Long,
    val taskId: Long? = null,
    val startedAtMillis: Long,
    val plannedMin: Int,
    val endAtMillis: Long,
    val status: FocusStatus,
    val remainingMsWhenPaused: Long? = null,
) {
    fun toEntity(): FocusSessionEntity = FocusSessionEntity(
        id = id,
        taskId = taskId,
        startedAtMillis = startedAtMillis,
        plannedMin = plannedMin,
        endAtMillis = endAtMillis,
        status = status,
        remainingMsWhenPaused = remainingMsWhenPaused,
    )

    companion object {
        fun fromEntity(entity: FocusSessionEntity): BackupFocusSession = BackupFocusSession(
            id = entity.id,
            taskId = entity.taskId,
            startedAtMillis = entity.startedAtMillis,
            plannedMin = entity.plannedMin,
            endAtMillis = entity.endAtMillis,
            status = entity.status,
            remainingMsWhenPaused = entity.remainingMsWhenPaused,
        )
    }
}

@Serializable
data class BackupSettings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val accentKey: AccentKey = AccentKey.INDIGO,
    val bufferMultiplier: Float = 1.5f,
    val reminderLeadMin: Int = 10,
    val onboardingDone: Boolean = false,
    val reminderPermissionAsked: Boolean = false,
) {
    fun toModel(): UserSettings = UserSettings(
        themeMode = themeMode,
        accentKey = accentKey,
        bufferMultiplier = bufferMultiplier.coerceIn(1.0f, 2.0f),
        reminderLeadMin = reminderLeadMin.coerceAtLeast(0),
        onboardingDone = onboardingDone,
        reminderPermissionAsked = reminderPermissionAsked,
    )

    companion object {
        fun fromModel(model: UserSettings): BackupSettings = BackupSettings(
            themeMode = model.themeMode,
            accentKey = model.accentKey,
            bufferMultiplier = model.bufferMultiplier,
            reminderLeadMin = model.reminderLeadMin,
            onboardingDone = model.onboardingDone,
            reminderPermissionAsked = model.reminderPermissionAsked,
        )
    }
}

@Serializable
data class BackupStats(
    val xp: Int = 0,
    val streak: Int = 0,
    val freezeTokens: Int = 0,
    val lastSuccessEpochDay: Long? = null,
    val badDayEpochDay: Long? = null,
    val achievements: Set<String> = emptySet(),
    val frozenEpochDays: Set<Long> = emptySet(),
    val freshStartEpochDay: Long? = null,
) {
    fun toModel(): UserStats = UserStats(
        xp = xp.coerceAtLeast(0),
        streak = streak.coerceAtLeast(0),
        freezeTokens = freezeTokens.coerceIn(0, 3),
        lastSuccessEpochDay = lastSuccessEpochDay,
        badDayEpochDay = badDayEpochDay,
        achievements = achievements,
        frozenEpochDays = frozenEpochDays,
        freshStartEpochDay = freshStartEpochDay,
    )

    companion object {
        fun fromModel(model: UserStats): BackupStats = BackupStats(
            xp = model.xp,
            streak = model.streak,
            freezeTokens = model.freezeTokens,
            lastSuccessEpochDay = model.lastSuccessEpochDay,
            badDayEpochDay = model.badDayEpochDay,
            achievements = model.achievements,
            frozenEpochDays = model.frozenEpochDays,
            freshStartEpochDay = model.freshStartEpochDay,
        )
    }
}

object BackupCodec {
    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    fun encode(payload: BackupPayload): String =
        json.encodeToString(BackupPayload.serializer(), payload)

    fun decode(rawJson: String): BackupPayload =
        json.decodeFromString(BackupPayload.serializer(), rawJson)
}
