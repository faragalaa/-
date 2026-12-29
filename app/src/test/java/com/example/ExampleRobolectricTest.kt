package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.ChatEntity
import com.example.data.local.DraftEntity
import com.example.data.local.FaragDatabase
import com.example.data.local.LiveRoundEntity
import com.example.data.local.PinHasher
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertTrue("Expected non-blank app_name", appName.isNotBlank())
    }

    @Test
    fun `pin hasher hashes and verifies pins without storing plaintext`() {
        val hash = PinHasher.hash("5678")
        assertNotEquals("5678", hash)
        assertTrue(PinHasher.matches("5678", hash))
        assertFalse(PinHasher.matches("1234", hash))
    }

    @Test
    fun `dao finalizes expired rounds and supports restart`() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, FaragDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val dao = db.faragDao()
            dao.insertLiveRound(
                LiveRoundEntity(
                    id = "r_test",
                    title = "جولة اختبار",
                    hostName = "فرج",
                    sideAName = "أ",
                    sideBName = "ب",
                    sideAVotes = 5,
                    sideBVotes = 3,
                    timeRemainingSec = 0,
                    isActive = true,
                )
            )
            dao.finalizeExpiredRounds()
            val finished = dao.getLiveRoundById("r_test")
            assertEquals(false, finished?.isActive)

            dao.updateRoundState("r_test", isActive = true, timeRemainingSec = 120)
            val restarted = dao.getLiveRoundById("r_test")
            assertEquals(true, restarted?.isActive)
            assertEquals(120, restarted?.timeRemainingSec)
        } finally {
            db.close()
        }
    }

    @Test
    fun `dao moves chat into and out of vault and updates drafts`() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, FaragDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val dao = db.faragDao()
            dao.insertChat(
                ChatEntity(
                    id = "c_test",
                    title = "اختبار",
                    decoyTitle = "عمل",
                    subtitle = "",
                    avatarKey = "farag",
                    isPinned = true,
                    isVaultHidden = false,
                )
            )
            dao.setChatVaultHidden("c_test", true)
            val hidden = dao.getChatById("c_test")
            assertEquals(true, hidden?.isVaultHidden)
            assertEquals(false, hidden?.isPinned)

            dao.setChatVaultHidden("c_test", false)
            assertEquals(false, dao.getChatById("c_test")?.isVaultHidden)

            dao.insertDraft(DraftEntity("d1", "c_test", "اختبار", "نص قديم"))
            dao.updateDraftText("d1", "نص محدّث")
            val drafts = dao.observeDrafts().first()
            assertEquals(1, drafts.size)
            assertEquals("نص محدّث", drafts.first().text)
        } finally {
            db.close()
        }
    }
}
