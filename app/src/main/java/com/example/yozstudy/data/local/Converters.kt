package com.example.yozstudy.data.local

import androidx.room.TypeConverter
import com.example.yozstudy.domain.model.BlockStatus
import com.example.yozstudy.domain.model.Priority

class Converters {

    @TypeConverter
    fun fromPriority(priority: Priority): String = priority.name

    @TypeConverter
    fun toPriority(value: String): Priority =
        runCatching { Priority.valueOf(value) }.getOrDefault(Priority.MEDIUM)

    @TypeConverter
    fun fromBlockStatus(status: BlockStatus): String = status.name

    @TypeConverter
    fun toBlockStatus(value: String): BlockStatus =
        runCatching { BlockStatus.valueOf(value) }.getOrDefault(BlockStatus.PENDING)
}