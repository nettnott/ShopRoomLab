package com.example.shoproomlab.data

import androidx.room.TypeConverter
import com.example.shoproomlab.data.entity.ProductStatus

class Converters {
    @TypeConverter
    fun fromStatus(status: ProductStatus): String = status.name

    @TypeConverter
    fun toStatus(value: String): ProductStatus = ProductStatus.valueOf(value)
}