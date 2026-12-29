package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface FaragDao {
    // Chats
    @Query("SELECT * FROM chats ORDER BY isPinned DESC, lastMessageTimeMs DESC")
    fun observeAllChats(): Flow<List<ChatEntity>>

    @Query("SELECT * FROM chats WHERE id = :chatId LIMIT 1")
    fun observeChat(chatId: String): Flow<ChatEntity?>

    @Query("SELECT * FROM chats WHERE id = :chatId LIMIT 1")
    suspend fun getChatById(chatId: String): ChatEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChats(chats: List<ChatEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChat(chat: ChatEntity)

    @Update
    suspend fun updateChat(chat: ChatEntity)

    @Query("UPDATE chats SET unreadCount = 0 WHERE id = :chatId")
    suspend fun clearUnread(chatId: String)

    @Query("UPDATE chats SET lastMessagePreview = :preview, lastMessageTimeMs = :timeMs WHERE id = :chatId")
    suspend fun updateChatLastMessage(chatId: String, preview: String, timeMs: Long)

    @Query("SELECT COUNT(*) FROM chats")
    suspend fun countChats(): Int

    // Messages
    @Query("SELECT * FROM messages WHERE chatId = :chatId AND forkOfMessageId IS NULL ORDER BY timestampMs ASC")
    fun observeMainMessages(chatId: String): Flow<List<MessageEntity>>

    @Query("SELECT * FROM messages WHERE forkOfMessageId = :parentId ORDER BY timestampMs ASC")
    fun observeForkMessages(parentId: String): Flow<List<MessageEntity>>

    @Query("SELECT * FROM messages WHERE chatId = :chatId AND isPinned = 1 ORDER BY timestampMs DESC LIMIT 1")
    fun observePinnedMessage(chatId: String): Flow<MessageEntity?>

    @Query("SELECT * FROM messages WHERE isBookmarked = 1 ORDER BY timestampMs DESC")
    fun observeBookmarkedMessages(): Flow<List<MessageEntity>>

    @Query("SELECT * FROM messages WHERE forkOfMessageId IS NOT NULL")
    fun observeAllForkMessages(): Flow<List<MessageEntity>>

    @Query("SELECT COUNT(*) FROM messages WHERE isFromMe = 1")
    fun observeSentCount(): Flow<Int>

    @Query("SELECT * FROM messages WHERE id = :id LIMIT 1")
    suspend fun getMessageById(id: String): MessageEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessages(messages: List<MessageEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: MessageEntity)

    @Update
    suspend fun updateMessage(message: MessageEntity)

    @Query("DELETE FROM messages WHERE autoDeleteAtMs > 0 AND autoDeleteAtMs <= :nowMs")
    suspend fun purgeExpiredMessages(nowMs: Long)

    // Live Rounds
    @Query("SELECT * FROM live_rounds ORDER BY isActive DESC, createdAtMs DESC")
    fun observeLiveRounds(): Flow<List<LiveRoundEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLiveRounds(rounds: List<LiveRoundEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLiveRound(round: LiveRoundEntity)

    @Update
    suspend fun updateLiveRound(round: LiveRoundEntity)

    @Query("SELECT * FROM live_rounds WHERE id = :id LIMIT 1")
    suspend fun getLiveRoundById(id: String): LiveRoundEntity?

    @Query("UPDATE live_rounds SET timeRemainingSec = timeRemainingSec - 1 WHERE isActive = 1 AND timeRemainingSec > 0")
    suspend fun tickLiveRounds()

    @Query("UPDATE chats SET isVaultHidden = :hidden, isPinned = CASE WHEN :hidden = 1 THEN 0 ELSE isPinned END WHERE id = :chatId")
    suspend fun setChatVaultHidden(chatId: String, hidden: Boolean)

    @Query("UPDATE live_rounds SET isActive = 0 WHERE isActive = 1 AND timeRemainingSec <= 0")
    suspend fun finalizeExpiredRounds()

    @Query("UPDATE live_rounds SET isActive = :isActive, timeRemainingSec = :timeRemainingSec WHERE id = :id")
    suspend fun updateRoundState(id: String, isActive: Boolean, timeRemainingSec: Int)

    // Statuses
    @Query("SELECT * FROM statuses ORDER BY isViewed ASC, timestampMs DESC")
    fun observeStatuses(): Flow<List<StatusEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStatuses(statuses: List<StatusEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStatus(status: StatusEntity)

    @Query("UPDATE statuses SET isViewed = 1 WHERE id = :id")
    suspend fun markStatusViewed(id: String)

    // Study Room Checklist
    @Query("SELECT * FROM study_items WHERE chatId = :chatId ORDER BY isDone ASC, id ASC")
    fun observeStudyItems(chatId: String): Flow<List<StudyItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStudyItems(items: List<StudyItemEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStudyItem(item: StudyItemEntity)

    @Update
    suspend fun updateStudyItem(item: StudyItemEntity)

    @Query("DELETE FROM study_items WHERE id = :id")
    suspend fun deleteStudyItem(id: String)

    // Offline Draft Queue
    @Query("SELECT * FROM drafts ORDER BY createdAtMs ASC")
    fun observeDrafts(): Flow<List<DraftEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDraft(draft: DraftEntity)

    @Query("UPDATE drafts SET text = :text WHERE id = :id")
    suspend fun updateDraftText(id: String, text: String)

    @Query("DELETE FROM drafts WHERE id = :id")
    suspend fun deleteDraft(id: String)

    @Query("DELETE FROM drafts")
    suspend fun clearAllDrafts()
}
