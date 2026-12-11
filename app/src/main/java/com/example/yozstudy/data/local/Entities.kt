package com.example.yozstudy.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.yozstudy.domain.model.BlockStatus
import com.example.yozstudy.domain.model.PlaceReview
import com.example.yozstudy.domain.model.Priority
import com.example.yozstudy.domain.model.StudyBlock
import com.example.yozstudy.domain.model.StudyPlace
import com.example.yozstudy.domain.model.Subject

@Entity(tableName = "study_blocks")
data class StudyBlockEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val subjectId: Long,
    val topic: String,
    val startAtMillis: Long,
    val durationMinutes: Int,
    val priority: Priority = Priority.MEDIUM,
    val status: BlockStatus = BlockStatus.PENDING,
    val placeId: Long? = null,
    val photoUri: String? = null
)

fun StudyBlockEntity.toDomain(): StudyBlock = StudyBlock(
    id = id,
    subjectId = subjectId,
    topic = topic,
    startAtMillis = startAtMillis,
    durationMinutes = durationMinutes,
    priority = priority,
    status = status,
    placeId = placeId,
    photoUri = photoUri
)

fun StudyBlock.toEntity(): StudyBlockEntity = StudyBlockEntity(
    id = id,
    subjectId = subjectId,
    topic = topic,
    startAtMillis = startAtMillis,
    durationMinutes = durationMinutes,
    priority = priority,
    status = status,
    placeId = placeId,
    photoUri = photoUri
)

@Entity(tableName = "subjects")
data class SubjectEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val name: String,
    val colorArgb: Int
)

fun SubjectEntity.toDomain(): Subject = Subject(
    id = id,
    name = name,
    colorArgb = colorArgb
)

fun Subject.toEntity(): SubjectEntity = SubjectEntity(
    id = id,
    name = name,
    colorArgb = colorArgb
)

@Entity(tableName = "study_places")
data class StudyPlaceEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val name: String,
    val address: String = "",
    val latitude: Double,
    val longitude: Double
)

fun StudyPlaceEntity.toDomain(): StudyPlace = StudyPlace(
    id = id,
    name = name,
    address = address,
    latitude = latitude,
    longitude = longitude
)

fun StudyPlace.toEntity(): StudyPlaceEntity = StudyPlaceEntity(
    id = id,
    name = name,
    address = address,
    latitude = latitude,
    longitude = longitude
)

@Entity(tableName = "place_reviews")
data class PlaceReviewEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val placeId: Long,
    val blockId: Long? = null,
    val silence: Int,
    val wifi: Int,
    val comfort: Int,
    val createdAtMillis: Long
)

fun PlaceReviewEntity.toDomain(): PlaceReview = PlaceReview(
    id = id,
    placeId = placeId,
    blockId = blockId,
    silence = silence,
    wifi = wifi,
    comfort = comfort,
    createdAtMillis = createdAtMillis
)

fun PlaceReview.toEntity(): PlaceReviewEntity = PlaceReviewEntity(
    id = id,
    placeId = placeId,
    blockId = blockId,
    silence = silence,
    wifi = wifi,
    comfort = comfort,
    createdAtMillis = createdAtMillis
)