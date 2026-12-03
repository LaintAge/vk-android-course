package com.example.trainingproject.data.appdetails

import com.example.trainingproject.domain.appdetails.AppDetails
import com.example.trainingproject.domain.appdetails.AppDetailsRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

class AppDetailsRepositoryImpl @Inject constructor(
    private val appDetailsApi: AppDetailsApi,
    private val mapper: AppDetailsMapper,
    private val appDetailsDao: AppDetailsDao,
    private val entityMapper: AppDetailsEntityMapper,
) : AppDetailsRepository {
    override suspend fun getAppDetails(id: String): AppDetails {
        val dto = appDetailsApi.getAppDetails(id)
        val remoteDetails = mapper.toDomain(dto)

        val isInWishlist =
            appDetailsDao.getAppDetails(id).first()?.isInWishlist
                ?: false

        val detailsToSave = remoteDetails.copy(
            isInWishlist = isInWishlist,
        )

        appDetailsDao.insertAppDetails(
            entityMapper.toEntity(detailsToSave),
        )

        return detailsToSave
    }

    override fun observeAppDetails(id: String): Flow<AppDetails> {
        return appDetailsDao.getAppDetails(id)
            .filterNotNull()
            .map(entityMapper::toDomain)
    }

    override suspend fun toggleWishlist(id: String) {
        val currentEntity = appDetailsDao.getAppDetails(id).first()
            ?: return

        appDetailsDao.updateWishlistStatus(
            id = id,
            isInWishlist = !currentEntity.isInWishlist,
        )
    }
}