package com.enzatech.habitos.data.repo

import com.enzatech.habitos.data.db.LifeAreaDao
import com.enzatech.habitos.data.db.LifeAreaEntity
import kotlinx.coroutines.flow.Flow

class AreaRepository(private val lifeAreaDao: LifeAreaDao) {
    fun observeAreas(): Flow<List<LifeAreaEntity>> = lifeAreaDao.observeAll()

    suspend fun getAreas(): List<LifeAreaEntity> = lifeAreaDao.getAll()

    suspend fun getAreaById(id: Long): LifeAreaEntity? = lifeAreaDao.getById(id)
}
