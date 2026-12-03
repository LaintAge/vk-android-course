package com.example.trainingproject.data.appdetails

import com.example.trainingproject.domain.appdetails.AppDetails
import javax.inject.Inject

class AppDetailsEntityMapper @Inject constructor() {

    fun toDomain(entity: AppDetailsEntity): AppDetails =
        AppDetails(
            id = entity.id,
            name = entity.name,
            developer = entity.developer,
            category = entity.category,
            ageRating = entity.ageRating,
            size = entity.size,
            iconUrl = entity.iconUrl,
            screenshotUrlList = entity.screenshotUrlList,
            description = entity.description,
            isInWishlist = entity.isInWishlist,
        )

    fun toEntity(appDetails: AppDetails): AppDetailsEntity =
        AppDetailsEntity(
            id = appDetails.id,
            name = appDetails.name,
            developer = appDetails.developer,
            category = appDetails.category,
            ageRating = appDetails.ageRating,
            size = appDetails.size,
            iconUrl = appDetails.iconUrl,
            screenshotUrlList = appDetails.screenshotUrlList,
            description = appDetails.description,
            isInWishlist = appDetails.isInWishlist,
        )
}