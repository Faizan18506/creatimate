package com.ahelps.app.db

import com.ahelps.app.db.entity.Histories
import com.ahelps.app.db.entity.HistoryChat
import com.ahelps.app.db.entity.ImageTable
import javax.inject.Inject

class DbRepository @Inject constructor(private val dbDao: DbDao) {

    suspend fun insertHistory(histories: Histories) {
        dbDao.insertHistory(histories)
    }

    suspend fun insertHistoryChat(historyChat: HistoryChat) {
        dbDao.insertHistoryChat(historyChat)
    }

    suspend fun insertImage(image: ImageTable) {
        dbDao.insertImage(image)
    }

    suspend fun updateResponse(newMessage: String, id: String) {
        dbDao.updateResponse(newMessage, id)
    }

    suspend fun updateFirstResponse(newFirstReceiverMessage: String, id: String) {
        dbDao.updateFirstResponse(newFirstReceiverMessage, id)
    }

    suspend fun deleteHistory(itemId: String) {
        dbDao.deleteHistory(itemId)
    }
    suspend fun deleteMessageRows(itemId: String) {
        dbDao.deleteMessageRows(itemId)
    }

    fun getAllHistory() = dbDao.getAllHistory()

    fun getAllFriendsHistory() = dbDao.getAllFriendHistory()

    fun checkFriendChatExist() = dbDao.checkFriendChatsExist()

    fun checkCharacterExist(name:String) = dbDao.checkCharacterExist(name)

    fun checkFriendExist(name:String) = dbDao.checkFriendExist(name)

    fun checkInitiatedChat() = dbDao.checkInitiatedChat()

    fun getAllImages() = dbDao.getAllImages()

    fun getHistoryChat(id: String) = dbDao.getHistoryChat(id)


}