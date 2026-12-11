package com.example.yozstudy.data.local

import com.example.yozstudy.domain.model.BlockStatus
import com.example.yozstudy.domain.model.DailyProgress
import com.example.yozstudy.domain.model.PlaceReview
import com.example.yozstudy.domain.model.PlaceStats
import com.example.yozstudy.domain.model.SortOption
import com.example.yozstudy.domain.model.StudyBlock
import com.example.yozstudy.domain.model.StudyBlockFilter
import com.example.yozstudy.domain.model.StudyPlace
import com.example.yozstudy.domain.model.Subject
import com.example.yozstudy.domain.repository.StudyRepository
import java.util.Calendar

class RoomStudyRepository(
    private val dao: StudyDao
) : StudyRepository {

    // region Study blocks

    override fun getBlocksSync(
        filter: StudyBlockFilter,
        sort: SortOption
    ): List<StudyBlock> {
        var list = dao.getAllBlocks().map { it.toDomain() }

        filter.subjectId?.let { subId ->
            list = list.filter { it.subjectId == subId }
        }
        filter.priority?.let { prio ->
            list = list.filter { it.priority == prio }
        }
        filter.status?.let { st ->
            list = list.filter { it.status == st }
        }
        filter.dayOfWeek?.let { targetDay ->
            list = list.filter { block ->
                val cal = Calendar.getInstance().apply { timeInMillis = block.startAtMillis }
                cal.get(Calendar.DAY_OF_WEEK) == targetDay
            }
        }

        return when (sort) {
            SortOption.DATE -> list.sortedBy { it.startAtMillis }
            SortOption.PRIORITY -> list.sortedByDescending { it.priority.ordinal }
        }
    }

    override fun getBlockSync(blockId: Long): StudyBlock? {
        return dao.getBlockById(blockId)?.toDomain()
    }

    override fun addBlockSync(block: StudyBlock): Long {
        return dao.insertBlock(block.toEntity())
    }

    override fun updateBlockSync(block: StudyBlock) {
        dao.updateBlock(block.toEntity())
    }

    override fun deleteBlockSync(blockId: Long) {
        dao.deleteBlockById(blockId)
    }

    override fun setBlockStatusSync(blockId: Long, status: BlockStatus) {
        dao.updateBlockStatus(blockId, status)
    }

    override fun getDailyProgressSync(dayMillis: Long): DailyProgress {
        val targetCal = Calendar.getInstance().apply { timeInMillis = dayMillis }
        val targetYear = targetCal.get(Calendar.YEAR)
        val targetDayOfYear = targetCal.get(Calendar.DAY_OF_YEAR)

        val dayBlocks = dao.getAllBlocks().map { it.toDomain() }.filter { block ->
            val cal = Calendar.getInstance().apply { timeInMillis = block.startAtMillis }
            cal.get(Calendar.YEAR) == targetYear && cal.get(Calendar.DAY_OF_YEAR) == targetDayOfYear
        }

        val doneCount = dayBlocks.count { it.isDone }
        return DailyProgress(total = dayBlocks.size, done = doneCount)
    }

    // endregion

    // region Subjects

    override fun getSubjectsSync(): List<Subject> {
        return dao.getAllSubjects().map { it.toDomain() }
    }

    override fun addSubjectSync(subject: Subject): Long {
        return dao.insertSubject(subject.toEntity())
    }

    // endregion

    // region Places

    override fun getPlacesSync(): List<StudyPlace> {
        return dao.getAllPlaces().map { it.toDomain() }
    }

    override fun getPlaceSync(placeId: Long): StudyPlace? {
        return dao.getPlaceById(placeId)?.toDomain()
    }

    override fun getPlaceStatsSync(): List<PlaceStats> {
        val places = dao.getAllPlaces().map { it.toDomain() }
        val reviews = dao.getAllReviews().map { it.toDomain() }
        val blocks = dao.getAllBlocks().map { it.toDomain() }

        return places.map { place ->
            val placeReviews = reviews.filter { it.placeId == place.id }
            val count = placeReviews.size
            val avgSilence = if (count > 0) placeReviews.map { it.silence }.average().toFloat() else 0f
            val avgWifi = if (count > 0) placeReviews.map { it.wifi }.average().toFloat() else 0f
            val avgComfort = if (count > 0) placeReviews.map { it.comfort }.average().toFloat() else 0f
            val completed = blocks.count { it.placeId == place.id && it.isDone }

            PlaceStats(
                place = place,
                reviewCount = count,
                averageSilence = avgSilence,
                averageWifi = avgWifi,
                averageComfort = avgComfort,
                completedBlocks = completed
            )
        }
    }

    override fun addPlaceSync(place: StudyPlace): Long {
        return dao.insertPlace(place.toEntity())
    }

    override fun updatePlaceSync(place: StudyPlace) {
        dao.updatePlace(place.toEntity())
    }

    override fun deletePlaceSync(placeId: Long) {
        dao.deletePlaceById(placeId)
    }

    // endregion

    // region Reviews

    override fun getReviewsSync(placeId: Long): List<PlaceReview> {
        return dao.getReviewsByPlace(placeId).map { it.toDomain() }
    }

    override fun addReviewSync(review: PlaceReview): Long {
        return dao.insertReview(review.toEntity())
    }

    // endregion
}