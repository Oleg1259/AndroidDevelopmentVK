package com.example.homework12.data.repository

import com.example.homework12.data.local.dao.AppDetailsDao
import com.example.homework12.data.mapper.AppDetailsMapper
import com.example.homework12.domain.model.AppDetails
import com.example.homework12.domain.repository.AppDetailsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

class AppDetailsRepositoryImpl(
    private val appDetailsDao: AppDetailsDao,
    private val entityMapper: AppDetailsMapper,
    // private val apiService: AppStoreApiService // ваш сетевой источник
) : AppDetailsRepository {

    override fun observeAppDetails(id: String): Flow<AppDetails> {
        return appDetailsDao.getAppDetails(id)
            .filterNotNull()
            .map { entityMapper.toDomain(it) }
    }

    override suspend fun fetchAndSaveAppDetails(id: String) {
        // 1. Получаем текущее состояние из БД, чтобы не затереть статус вишлиста
        val existingEntity = appDetailsDao.getAppDetails(id).first()
        val currentWishlistStatus = existingEntity?.isInWishlist ?: false

        // 2. Запрашиваем свежие данные с сервера (заглушка для примера)
        // val remoteDto = apiService.getAppDetails(id)
        // val freshEntity = networkMapper.toEntity(remoteDto).copy(isInWishlist = currentWishlistStatus)
        // appDetailsDao.insertAppDetails(freshEntity)
    }

    override suspend fun toggleWishlist(id: String) {
        val currentEntity = appDetailsDao.getAppDetails(id).first()
        currentEntity?.let {
            appDetailsDao.updateWishlistStatus(
                id = id,
                isInWishlist = !it.isInWishlist
            )
        }
    }
}