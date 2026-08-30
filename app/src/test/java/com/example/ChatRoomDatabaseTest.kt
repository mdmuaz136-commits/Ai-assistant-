package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.data.local.ChatMessageDao
import com.example.data.model.ChatMessage
import com.example.data.model.MessageSender
import com.example.data.repository.ChatRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ChatRoomDatabaseTest {

    private lateinit var db: AppDatabase
    private lateinit var dao: ChatMessageDao
    private lateinit var repository: ChatRepository

    @Before
    fun createDb() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        dao = db.chatMessageDao()
        repository = ChatRepository(dao)
    }

    @After
    fun closeDb() {
        db.close()
    }

    @Test
    fun insertAndRetrieveMessages() = runTest {
        val userMsg = ChatMessage(
            id = "msg-1",
            sender = MessageSender.USER,
            text = "হ্যালো নিউটন",
            timestamp = 1000L
        )
        val assistantMsg = ChatMessage(
            id = "msg-2",
            sender = MessageSender.ASSISTANT,
            text = "নমস্কার! আমি কীভাবে সাহায্য করতে পারি?",
            timestamp = 2000L
        )

        repository.saveMessage(userMsg)
        repository.saveMessage(assistantMsg)

        val list = repository.allMessages.first()
        assertEquals(2, list.size)
        assertEquals("msg-1", list[0].id)
        assertEquals("হ্যালো নিউটন", list[0].text)
        assertEquals("msg-2", list[1].id)
        assertEquals("নমস্কার! আমি কীভাবে সাহায্য করতে পারি?", list[1].text)
    }

    @Test
    fun clearHistoryDeletesAllMessages() = runTest {
        val msg = ChatMessage(
            id = "msg-1",
            sender = MessageSender.USER,
            text = "টেস্ট মেসেজ"
        )
        repository.saveMessage(msg)
        assertEquals(1, repository.allMessages.first().size)

        repository.clearHistory()
        assertEquals(0, repository.allMessages.first().size)
    }
}
