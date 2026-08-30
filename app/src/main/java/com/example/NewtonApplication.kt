package com.example

import android.app.Application
import com.example.data.local.AppDatabase
import com.example.data.repository.ChatRepository

class NewtonApplication : Application() {

    val database by lazy { AppDatabase.getDatabase(this) }
    val chatRepository by lazy { ChatRepository(database.chatMessageDao()) }

    override fun onCreate() {
        super.onCreate()
        instance = this
    }

    companion object {
        lateinit var instance: NewtonApplication
            private set
    }
}
