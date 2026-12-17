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
import org.junit.Assert.assertEquals
import org.junit.Test

class BackupCodecTest {
    @Test
    fun encodeAndDecodeRoundTripsAllTablesAndPreferences() {
        val area = LifeAreaEntity(1L, "Study", "#7C9BE8", "study", 0)
        val task = TaskEntity(
            id = 10L,
            title = "Write essay outline",
            notes = "Keep it simple",
            areaId = 1L,
            status = TaskStatus.PLANNED,
            isBig3 = true,
            scheduledEpochDay = 20_510L,
            startMinute = 540,
            durationMin = 45,
            estimateMin = 30,
            travelMin = 5,
            parentTaskId = null,
            rolledOverCount = 1,
            reminderEnabled = true,
            completedAtMillis = null,
            createdAtMillis = 1_700_000_000L,
        )
        val routine = RoutineEntity(2L, "Morning", 1L, 127, 420, isEssential = true, isActive = true)
        val step = RoutineStepEntity(3L, 2L, "Drink water", 2, 0)
        val log = RoutineLogEntity(4L, 2L, 20_510L, "3", finished = true)
        val focus = FocusSessionEntity(5L, 10L, 1_700_001_000L, 25, 1_700_002_500L, FocusStatus.DONE)
        val settings = UserSettings(
            themeMode = ThemeMode.DARK,
            accentKey = AccentKey.TEAL,
            bufferMultiplier = 1.75f,
            reminderLeadMin = 15,
            onboardingDone = true,
            reminderPermissionAsked = true,
        )
        val stats = UserStats(
            xp = 320,
            streak = 7,
            freezeTokens = 1,
            lastSuccessEpochDay = 20_510L,
            badDayEpochDay = null,
            achievements = setOf("first_task", "seven_day_streak"),
            frozenEpochDays = setOf(20_505L),
            freshStartEpochDay = null,
        )

        val payload = BackupPayload(
            exportedAtMillis = 1_700_005_000L,
            lifeAreas = listOf(BackupLifeArea.fromEntity(area)),
            tasks = listOf(BackupTask.fromEntity(task)),
            routines = listOf(BackupRoutine.fromEntity(routine)),
            routineSteps = listOf(BackupRoutineStep.fromEntity(step)),
            routineLogs = listOf(BackupRoutineLog.fromEntity(log)),
            focusSessions = listOf(BackupFocusSession.fromEntity(focus)),
            settings = BackupSettings.fromModel(settings),
            stats = BackupStats.fromModel(stats),
        )

        val json = BackupCodec.encode(payload)
        val decoded = BackupCodec.decode(json)

        assertEquals(listOf(area), decoded.lifeAreas.map { it.toEntity() })
        assertEquals(listOf(task), decoded.tasks.map { it.toEntity() })
        assertEquals(listOf(routine), decoded.routines.map { it.toEntity() })
        assertEquals(listOf(step), decoded.routineSteps.map { it.toEntity() })
        assertEquals(listOf(log), decoded.routineLogs.map { it.toEntity() })
        assertEquals(listOf(focus), decoded.focusSessions.map { it.toEntity() })
        assertEquals(settings, decoded.settings.toModel())
        assertEquals(stats, decoded.stats.toModel())
    }
}
