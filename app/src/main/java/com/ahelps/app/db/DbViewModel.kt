package com.ahelps.app.db

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ahelps.app.db.entity.Histories
import com.ahelps.app.db.entity.HistoryChat
import com.ahelps.app.db.entity.ImageTable
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject

@HiltViewModel
class DbViewModel @Inject constructor(private val dbRepository: DbRepository) : ViewModel() {

    var s=""
    fun insertHistoryChat(historyChat: HistoryChat) {
        viewModelScope.launch(Dispatchers.IO) {
            dbRepository.insertHistoryChat(historyChat)
        }
    }

    fun insertImage(image: ImageTable) {
        viewModelScope.launch(Dispatchers.IO) {
            dbRepository.insertImage(image)
        }
    }

    fun saveHistoryId(histories: Histories): String {
        viewModelScope.launch(Dispatchers.IO) {
            dbRepository.insertHistory(histories)
        }
        return histories.id
    }

    fun updateResponse(newMessage: String, id: String) {
        viewModelScope.launch(Dispatchers.IO) {
            dbRepository.updateResponse(newMessage, id)
        }
    }

    fun updateFirstResponse(newFirstReceiverMessage: String, id: String) {
        viewModelScope.launch(Dispatchers.IO) {
            dbRepository.updateFirstResponse(newFirstReceiverMessage, id)
        }
    }

    fun deleteHistory(itemId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            dbRepository.deleteHistory(itemId)
        }
    }

    suspend fun deleteMessageRows(itemId: String) {
        dbRepository.deleteMessageRows(itemId)
    }


    fun getAllHistory() = dbRepository.getAllHistory()

    fun getAllFriendsHistory() = dbRepository.getAllFriendsHistory()

    fun checkFriendChatExist() = dbRepository.checkFriendChatExist()

    fun checkCharacterExist(name: String) = dbRepository.checkCharacterExist(name)

    fun checkFriendExist(name: String) = dbRepository.checkFriendExist(name)

    fun checkInitiatedChat() = dbRepository.checkInitiatedChat()

    fun getAllImages(): ArrayList<ImageTable> {
        val list = ArrayList<ImageTable>()
        dbRepository.getAllImages().forEach {
            if (File(it.path).exists()) {
                list.add(it)
            }
        }
        return list
    }

    fun getHistoryChat(id: String) = dbRepository.getHistoryChat(id)


}