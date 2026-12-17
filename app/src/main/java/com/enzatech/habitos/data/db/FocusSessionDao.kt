package com.enzatech.habitos.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface FocusSessionDao {
    @Query(
        """
        SELECT * FROM focus_sessions
        WHERE status IN ('RUNNING', 'PAUSED')
        ORDER BY startedAtMillis DESC
        LIMIT 1
        """,
    )
    fun observeActiveSession(): Flow<FocusSessionEntity?>

    @Query(
        """
        SELECT * FROM focus_sessions
        WHERE status IN ('RUNNING', 'PAUSED')
        ORDER BY startedAtMillis DESC
        LIMIT 1
        """,
    )
    suspend fun getActiveSession(): FocusSessionEntity?

    @Query("SELECT * FROM focus_sessions WHERE id = :sessionId")
    fun observeById(sessionId: Long): Flow<FocusSessionEntity?>

    @Query("SELECT * FROM focus_sessions WHERE id = :sessionId")
    suspend fun getById(sessionId: Long): FocusSessionEntity?

    @Query("SELECT * FROM focus_sessions ORDER BY startedAtMillis DESC")
    fun observeAll(): Flow<List<FocusSessionEntity>>

    @Query("SELECT COUNT(*) FROM focus_sessions WHERE status = 'DONE'")
    fun observeCompletedSessionCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM focus_sessions WHERE status = 'DONE'")
    suspend fun countCompletedSessions(): Int

    @Query("SELECT * FROM focus_sessions ORDER BY id ASC")
    suspend fun getAll(): List<FocusSessionEntity>

    @Query(
        """
        SELECT EXISTS(
            SELECT 1 FROM focus_sessions
            WHERE taskId = :taskId AND startedAtMillis >= :sinceMillis
        )
        """,
    )
    suspend fun hasSessionForTaskSince(taskId: Long, sinceMillis: Long): Boolean

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(session: FocusSessionEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(sessions: List<FocusSessionEntity>)

    @Update
    suspend fun update(session: FocusSessionEntity)

    @Query("DELETE FROM focus_sessions")
    suspend fun deleteAll()
}
