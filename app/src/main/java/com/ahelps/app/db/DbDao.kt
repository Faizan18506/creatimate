package com.ahelps.app.db

import androidx.room.*
import com.ahelps.app.db.entity.Histories
import com.ahelps.app.db.entity.HistoryChat
import com.ahelps.app.db.entity.HistoryWithHistoryChat
import com.ahelps.app.db.entity.ImageTable
import kotlinx.coroutines.flow.Flow

@Dao
interface DbDao {

    @Query("SELECT * FROM histories where friend is null")
    fun getAllHistory(): Flow<List<Histories>>

    @Query("SELECT * FROM histories where friend is not null")
    fun getAllFriendHistory(): Flow<List<Histories>>

    @Query("SELECT EXISTS (SELECT * FROM histories WHERE friend is not null)")
    fun checkFriendChatsExist(): Boolean

    @Query("SELECT * FROM histories WHERE character like :name")
    fun checkCharacterExist(name: String): List<Histories>

    @Query("SELECT * FROM histories WHERE friend like :name")
    fun checkFriendExist(name: String): List<Histories>

    @Query("SELECT EXISTS(SELECT * FROM histories WHERE senderFirstMessage like :name)")
    fun checkInitiatedChat(name: String="__auto_send"): Boolean

    @Query("SELECT * FROM histories WHERE id = :userId")
    fun getHistoryChat(userId: String): HistoryWithHistoryChat

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHistory(histories: Histories)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertImage(image: ImageTable)

    @Query("SELECT * FROM imageTable order by timestamp DESC")
    fun getAllImages(): List<ImageTable>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHistoryChat(historyChat: HistoryChat)

    @Query("UPDATE history_chat SET message = :newMessage WHERE userId = :id")
    suspend fun updateResponse(newMessage: String, id: String)

    @Query("UPDATE histories SET receiverFirstMessage = :newFirstMessageReceiver WHERE id = :newId")
    suspend fun updateFirstResponse(newFirstMessageReceiver: String, newId: String)

    @Query("DELETE FROM histories WHERE id = :itemId")
    suspend fun deleteHistory(itemId: String)

    @Query("DELETE FROM history_chat WHERE userId = :itemId")
    suspend fun deleteMessageRows(itemId: String)

}