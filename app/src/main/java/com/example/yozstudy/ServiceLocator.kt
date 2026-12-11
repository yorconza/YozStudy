package com.example.yozstudy.viewmodel

import android.content.Context
import com.example.yozstudy.data.local.AppDatabase
import com.example.yozstudy.data.local.RoomStudyRepository
import com.example.yozstudy.domain.repository.StudyRepository

object ServiceLocator {
    private var _repository: StudyRepository? = null

    val repository: StudyRepository
        get() = _repository
            ?: throw IllegalStateException("ServiceLocator no inicializado en YozStudyApp")

    fun init(context: Context) {
        if (_repository == null) {
            val database = AppDatabase.getInstance(context)
            _repository = RoomStudyRepository(database.studyDao())
        }
    }
}