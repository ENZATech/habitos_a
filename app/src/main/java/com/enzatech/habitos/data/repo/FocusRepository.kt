package com.enzatech.habitos.data.repo

import com.enzatech.habitos.data.db.FocusSessionDao
import com.enzatech.habitos.data.db.FocusSessionEntity
import kotlinx.coroutines.flow.Flow

class FocusRepository(private val focusSessionDao: FocusSessionDao) {
    fun observeActiveSession(): Flow<FocusSessionEntity?> = focusSessionDao.observeActiveSession()

    fun observeSession(sessionId: Long): Flow<FocusSessionEntity?> =
        focusSessionDao.observeById(sessionId)

    fun observeAllSessions(): Flow<List<FocusSessionEntity>> = focusSessionDao.observeAll()

    fun observeCompletedSessionCount(): Flow<Int> = focusSessionDao.observeCompletedSessionCount()

    suspend fun countCompletedSessions(): Int = focusSessionDao.countCompletedSessions()

    suspend fun getActiveSession(): FocusSessionEntity? = focusSessionDao.getActiveSession()

    suspend fun getSessionById(sessionId: Long): FocusSessionEntity? =
        focusSessionDao.getById(sessionId)

    suspend fun startSession(session: FocusSessionEntity): Long = focusSessionDao.insert(session)

    suspend fun updateSession(session: FocusSessionEntity) = focusSessionDao.update(session)
}
