package com.example.yozstudy.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.yozstudy.domain.model.BlockStatus

@Dao
interface StudyDao {

    // StudyBlocks
    @Query("SELECT * FROM study_blocks ORDER BY startAtMillis ASC")
    fun getAllBlocks(): List<StudyBlockEntity>

    @Query("SELECT * FROM study_blocks WHERE id = :blockId LIMIT 1")
    fun getBlockById(blockId: Long): StudyBlockEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertBlock(block: StudyBlockEntity): Long

    @Update
    fun updateBlock(block: StudyBlockEntity)

    @Query("DELETE FROM study_blocks WHERE id = :blockId")
    fun deleteBlockById(blockId: Long)

    @Query("UPDATE study_blocks SET status = :status WHERE id = :blockId")
    fun updateBlockStatus(blockId: Long, status: BlockStatus)

    // Subjects
    @Query("SELECT * FROM subjects ORDER BY name ASC")
    fun getAllSubjects(): List<SubjectEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertSubject(subject: SubjectEntity): Long

    // StudyPlaces
    @Query("SELECT * FROM study_places ORDER BY name ASC")
    fun getAllPlaces(): List<StudyPlaceEntity>

    @Query("SELECT * FROM study_places WHERE id = :placeId LIMIT 1")
    fun getPlaceById(placeId: Long): StudyPlaceEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertPlace(place: StudyPlaceEntity): Long

    @Update
    fun updatePlace(place: StudyPlaceEntity)

    @Query("DELETE FROM study_places WHERE id = :placeId")
    fun deletePlaceById(placeId: Long)

    // PlaceReviews
    @Query("SELECT * FROM place_reviews WHERE placeId = :placeId ORDER BY createdAtMillis DESC")
    fun getReviewsByPlace(placeId: Long): List<PlaceReviewEntity>

    @Query("SELECT * FROM place_reviews")
    fun getAllReviews(): List<PlaceReviewEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertReview(review: PlaceReviewEntity): Long
}