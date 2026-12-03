package com.example.trainingproject.data.appdetails

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters

@Entity(tableName = "app_details")
@TypeConverters(AppDetailsConverters::class)
data class AppDetailsEntity(
    @PrimaryKey
    val id: String,

    val name: String,
    val developer: String,
    val category: String,
    val ageRating: Int,
    val size: Float,
    val iconUrl: String,
    val screenshotUrlList: List<String>,
    val description: String,

    val isInWishlist: Boolean = false,
)