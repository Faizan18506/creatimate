package com.ahelps.app.classes

import androidx.fragment.app.Fragment
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.lifecycleScope
import com.ahelps.app.api.helpers.NetworkResult
import com.ahelps.app.api.model.ChatRequest
import com.ahelps.app.api.model.ArtRequest
import com.ahelps.app.model.ChatResponse
import com.ahelps.app.model.ArtResponse
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(private val mainRepository: MainRepository) : ViewModel() {

    val imageResponse: MutableLiveData<NetworkResult<ArrayList<ArtResponse>>> = MutableLiveData()
    suspend fun getChatResponse(authentication: String, request: ChatRequest): ChatResponse {
        return mainRepository.getChatResponse(authentication, request)
    }

    fun getImageResponse(fragment: Fragment, authentication: String, request: ArtRequest) {
        imageResponse.value = NetworkResult.Loading()
        fragment.lifecycleScope.launch(Dispatchers.IO) {
            kotlin.runCatching {
                val response = mainRepository.getImageResponse(authentication, request)
                withContext(Dispatchers.Main) {
                    imageResponse.value = NetworkResult.Success(response)
                }
            }.getOrElse {
                withContext(Dispatchers.Main) {
                    imageResponse.value = NetworkResult.Error(it.message)
                }
            }
        }
    }

}