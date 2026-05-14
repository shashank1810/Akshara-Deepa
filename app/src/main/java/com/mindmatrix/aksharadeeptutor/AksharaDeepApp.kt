package com.mindmatrix.aksharadeeptutor

import android.app.Application
import com.mindmatrix.aksharadeeptutor.di.AppContainer

class AksharaDeepApp : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
