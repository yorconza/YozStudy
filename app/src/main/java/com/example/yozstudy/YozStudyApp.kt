package com.example.yozstudy

import android.app.Application
import com.example.yozstudy.viewmodel.ServiceLocator

class YozStudyApp : Application() {
    override fun onCreate() {
        super.onCreate()
        ServiceLocator.init(this)
    }
}