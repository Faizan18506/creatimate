package com.ahelps.app.ui

import android.annotation.SuppressLint
import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.util.Log
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.PopupWindow
import android.widget.RelativeLayout
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.RecyclerView
//import com.google.android.gms.ads.AdListener
//import com.google.android.gms.ads.AdRequest
//import com.google.android.gms.ads.AdSize
//import com.google.android.gms.ads.AdView
//import com.google.android.gms.ads.LoadAdError
import com.ahelps.app.BaseFragment
import com.ahelps.app.MainActivity
import com.ahelps.app.R
import com.ahelps.app.adapters.ChattingAdapter
import com.ahelps.app.ads.InterstitialManager
import com.ahelps.app.classes.MainViewModel
import com.ahelps.app.databinding.FragmentChatBinding
import com.ahelps.app.databinding.PopupChatBinding
import com.ahelps.app.databinding.PopupDisclaimerBinding
import com.ahelps.app.db.DbViewModel
import com.ahelps.app.db.entity.Histories
import com.ahelps.app.db.entity.HistoryChat
import com.ahelps.app.helpers.BillingUtil
import com.ahelps.app.helpers.Constants
import com.ahelps.app.helpers.Constants.apiAuthenticationOne
import com.ahelps.app.helpers.Constants.apiAuthenticationThree
import com.ahelps.app.helpers.Constants.apiAuthenticationTwo
import com.ahelps.app.helpers.Constants.hideKeyboard
import com.ahelps.app.helpers.Extensions
import com.ahelps.app.helpers.Extensions.checkInternet
import com.ahelps.app.helpers.Extensions.isRtl
import com.ahelps.app.helpers.Extensions.myToast
import com.ahelps.app.helpers.Extensions.myVisibility
import com.ahelps.app.helpers.Extensions.shareText
import com.ahelps.app.helpers.Extensions.showKeyboard
import com.ahelps.app.helpers.RingtonePlayer
import com.ahelps.app.helpers.SharePref
import com.ahelps.app.model.ChatResponse
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale
import java.util.UUID
import javax.inject.Inject


@AndroidEntryPoint
class ChattingFragment : BaseFragment(), TextToSpeech.OnInitListener {
    @Inject
    lateinit var pref: SharePref
    lateinit var binding: FragmentChatBinding
    private val mainViewModel: MainViewModel by viewModels()
    private val dbViewModel: DbViewModel by activityViewModels()
    private lateinit var chattingAdapter: ChattingAdapter
    private lateinit var onBackPressedCallback: OnBackPressedCallback
    private var isQuestionSubmit = true
    private var isFirstChat = true
    lateinit var mTextToSpeech: TextToSpeech
    private var ioScope = CoroutineScope(Dispatchers.IO)
    private var mainScope = CoroutineScope(Dispatchers.Main)
    private var isAddedToDB = false 
    var isCharacter = false
    var isFriend = false
    private var isLimitReached = false
    var isFriendChatInitiate = false
    var isMsgSend = false
    private var characterName = ""
    private var mRootView: ViewGroup? = null
    private var mIsFirstLoad = false
    val isTyping: MutableLiveData<Boolean> by lazy { MutableLiveData(false) }
    var once=0
    var historyId: String = ""

    companion object{
    }
    override fun onAttach(context: Context) {
        super.onAttach(context)
        mTextToSpeech = if (Build.MANUFACTURER == "samsung") {
            TextToSpeech(requireContext(), this, "com.google.android.tts")
        } else {
            TextToSpeech(requireContext(), this, requireContext().applicationInfo.packageName)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        if (mRootView == null) {
            binding = FragmentChatBinding.inflate(layoutInflater)
            mRootView = binding.root
            mIsFirstLoad = true
        } else {
            mIsFirstLoad = false
        }
        return mRootView as ViewGroup
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        ioScope = CoroutineScope(Dispatchers.IO)
        mainScope = CoroutineScope(Dispatchers.Main)
        if (mIsFirstLoad) {
            activity?.let {
                if (!BillingUtil(it).isPremium()) {
                    binding.containerCollapsable.myVisibility(true)
                    loadBanner(it, binding.containerCollapsable, binding.admobContainerCollapsable, getString(R.string.banner_all))
                }
            }
            setAdapter()
            initEvent()
            initClicks()
            detectScrollEnd()
        }

        onBackPressedCallback = object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (findNavController().currentDestination?.id == R.id.chatFragment) {
                    if (chattingAdapter.dataList.size > 1 && chattingAdapter.dataList[1].isTyping) {
                        dbViewModel.deleteHistory(historyId)
                    }
                    findNavController().popBackStack()
                }
            }
        }
        activity?.onBackPressedDispatcher?.addCallback(viewLifecycleOwner, onBackPressedCallback)
    }

    private fun setAdapter() {
        chattingAdapter = ChattingAdapter(this)
        binding.recyclerChat.adapter = chattingAdapter

        if (requireContext().isRtl()) {
            binding.ivChatSubmit.rotation = 180f
        }
    }

//    @SuppressLint("NotifyDataSetChanged")
//    private fun initEvent() {
//        val arg = arguments?.getString("homeToChat")
//        val id = arguments?.getString("id")
//        if (arg != null) {
//            binding.etChat.setText(arg)
//            binding.etChat.setSelection(arg.length)
//            binding.etChat.showKeyboard()
//            initiateChat(getString(R.string.initial_chat))
//        } else {
//            if (id != null) {
//                addListFromId(id)
//            } else {
//                arguments?.getString("character")?.let {
//                    characterChat(it)
//                }
//                arguments?.getString("friend")?.let {
//                    friendChat(it)
//                }
//            }
//        }
//    }
@SuppressLint("NotifyDataSetChanged")
    private fun initEvent() {
        val arg = arguments?.getString("homeToChat")
        val id = arguments?.getString("id")
        val title = arguments?.getString("title") // Retrieve the title

        if (arg != null) {
            binding.etChat.setText(arg)
            binding.etChat.setSelection(arg.length)
            binding.etChat.showKeyboard()
//initiateChat(getString(R.string.initial_chat))
            initiateChat("Hi, I am Expert in $title, What should we talk about today..")
        } else {
            if (id != null) {
                addListFromId(id)
            } else {
                arguments?.getString("character")?.let {
                    characterChat(it)
                }
                arguments?.getString("friend")?.let {
                    friendChat(it)
                }
            }
        }

        // Set the toolbar title
        title?.let {
            binding.toolbarTv.text = it
        }
    }

    private fun characterChat(character: String) {
        isCharacter = true
        characterName = character
        chattingAdapter.characterImage = Constants.getImageForName(character)
        binding.toolbarTv.text = character

        lifecycleScope.launch(Dispatchers.IO) {
            val checkCharacter = dbViewModel.checkCharacterExist(character)
            if (checkCharacter.isNotEmpty()) {
                historyId = checkCharacter.first().id
                val historyItem = dbViewModel.getHistoryChat(checkCharacter.first().id)
                val chatsList = historyItem.historyChats.map { historyChat ->
                    ChatResponse(
                        text = historyChat.message,
                        finishReason = historyChat.userId,
                        isSender = historyChat.isSender
                    )
                }
                withContext(Dispatchers.Main) {
                    chattingAdapter.submitList(chatsList)
                    if (chatsList.isNotEmpty()) {
                        isFirstChat = false
                        binding.ivMore.myVisibility(true)
                    }
                }
            } else {
                withContext(Dispatchers.Main) {
                    binding.etChat.showKeyboard()
                    initiateChat("Hi, i am $character, What should we talk about today..")
                }
            }
        }
    }

    private fun friendChat(friend: String) {
        isFriend = true
        characterName = friend
//        chatAdapter.characterImage = Constants.getImageForFriendName(friend)
        binding.toolbarTv.text = friend
        binding.onlineTv.myVisibility(true)
        lifecycleScope.launch(Dispatchers.IO) {
            val checkFriend = dbViewModel.checkFriendExist(friend)
            if (checkFriend.isNotEmpty()) {
                historyId = checkFriend.first().id
                val historyItem = dbViewModel.getHistoryChat(checkFriend.first().id)
                val chatsList = historyItem.historyChats.map { historyChat ->
                    ChatResponse(
                        text = historyChat.message,
                        finishReason = historyChat.userId,
                        isSender = historyChat.isSender
                    )
                }

                withContext(Dispatchers.Main) {
                    chattingAdapter.submitList(chatsList)
                    if (chatsList.isNotEmpty()) {
                        binding.ivMore.myVisibility(true)
                        isFirstChat = false
                    }
                }
            } else {
                withContext(Dispatchers.Main) {
                    binding.etChat.showKeyboard()
                    isFriendChatInitiate = true
                    delay(500)
//                    friendInitiateChat(
//                        this@ChatFragment.requireContext().getInitialMsgForFriend(friend)
//                    )

                }
            }
        }
    }

    private fun addListFromId(id: String) {
        historyId = id
        lifecycleScope.launch(Dispatchers.IO) {
            val allChatsItem = dbViewModel.getHistoryChat(id)
            val friend = allChatsItem.histories.friend
            val character = allChatsItem.histories.character
            val chatList = allChatsItem.historyChats.map { historyChat ->
                ChatResponse(
                    text = historyChat.message,
                    finishReason = historyChat.userId,
                    isSender = historyChat.isSender
                )
            }
            withContext(Dispatchers.Main) {
                if (chatList.isNotEmpty()) {
                    isFirstChat = false
                    chattingAdapter.submitList(chatList)
                    binding.ivMore.myVisibility(true)
                }
                if (character != "") {
                    isCharacter = true
                    characterName = character
                    chattingAdapter.characterImage = Constants.getImageForName(character)
                    binding.toolbarTv.text = character
                } else if (friend != null) {
                    isFriendChatInitiate = true
                    isFriend = true
                    characterName = friend
//                    chatAdapter.characterImage = Constants.getImageForFriendName(friend)
                    binding.toolbarTv.text = friend
                    binding.onlineTv.myVisibility(true)
                }
            }
        }
    }

    fun getChatResponse(text: String) {
        if (requireContext().checkInternet()) {
            submitSenderItem(text)
            updateSettings()
            if (!ioScope.isActive) {
                ioScope = CoroutineScope(Dispatchers.IO)
            }
            ioScope.launch {
                kotlin.runCatching {
                    // Get the home item title if it exists
                    val  homeItemTitle = arguments?.getString("title")
                    
                    val responseModel = mainViewModel.getChatResponse(
                        apiAuthenticationOne, Extensions.requestWithQuery(
                            list = chattingAdapter.dataList.takeLast(2),
                            question = text,
                            character = if (isFriend || isCharacter) characterName else null,
                            homeItem = if (!isFriend && !isCharacter) homeItemTitle else null,
                            isFriend = isFriend
                        )
                    )
                    withContext(Dispatchers.Main) {
                        submitResponse(responseModel)
                        saveChatHistory(text)
                        if (responseModel.finishReason == "length") {
                            getChatResponseRecursive(
                                apiAuthenticationTwo,
                                text,
                                responseModel.text.toString()
                            )
                        } else {
                            updateResponseHistory(responseModel)
                        }

                    }
                }.getOrElse {
                    withContext(Dispatchers.Main) {
                        handleResponseError()
                        Log.i("chatFragment", "Response Exception: ${it.message}")
                    }
                }
            }
        } else {
            myToast(getString(R.string.no_internet_connection))
        }
    }

    private fun getChatResponseRecursive(
        authentication: String,
        question: String,
        oldText: String,
        token: Int = 50
    ) {
        if (requireContext().checkInternet()) {
            ioScope.launch {
                chattingAdapter.isRequest = 1
                kotlin.runCatching {
                    val response = mainViewModel.getChatResponse(
                        authentication = authentication,
                        Extensions.requestBodyAgain(
                            question,
                            oldText,
                            character = if (isFriend || isCharacter) characterName else null,
                            isFriend = isFriend,
                            token
                        )
                    )
                    withContext(Dispatchers.Main) {
                        Log.i("dhbfdhagf", "getChatResponseRecursive: ran")
                        once++
                        chattingAdapter.isRequest = 0
                        chattingAdapter.mText = chattingAdapter.mText.plus(" ").plus(response.text)
                        chattingAdapter.submitItemTwo(
                            ChatResponse(
                                chattingAdapter.mText,
                                response.finishReason,
                                response.isSender,
                                true
                            )
                        )
                        dbViewModel.updateFirstResponse(
                            newFirstReceiverMessage = chattingAdapter.mText,
                            id = historyId
                        )
                        if (response.finishReason == "length" && once<2) {
                            getChatResponseRecursive(
                                authentication = apiAuthenticationThree,
                                question,
                                response.text.toString(),
                                token = 150
                            )
                        } else {
                            once=0
                            dbViewModel.insertHistoryChat(
                                HistoryChat(
                                    message = chattingAdapter.getItemText(),
                                    isSender = false,
                                    userId = historyId
                                )
                            )
                            isAddedToDB = true
                        }
                    }
                }.getOrElse {
                    chattingAdapter.isRequest = 0
                    withContext(Dispatchers.Main) {
                        dbViewModel.updateFirstResponse(
                            newFirstReceiverMessage = chattingAdapter.getItemText(),
                            id = historyId
                        )
                        dbViewModel.insertHistoryChat(
                            HistoryChat(
                                message = chattingAdapter.getItemText(),
                                isSender = false,
                                userId = historyId
                            )
                        )
                        isAddedToDB = true
                        isQuestionSubmit = true
                        binding.lottieSearch.myVisibility(false)
                        binding.lottieSearch.cancelAnimation()
                        binding.ivChatSubmit.myVisibility(true)
                    }
                }
            }
        } else {
            myToast(getString(R.string.no_internet_connection))
        }
    }

    private fun maxReachedItem(text: String) {
        lifecycleScope.launch(Dispatchers.Main) {
            isLimitReached = true
            isFriendChatInitiate = false
            binding.etChat.text.clear()
            if (chattingAdapter.dataList.size > 0) chattingAdapter.notifyItemChanged(chattingAdapter.dataList.size - 1)
            chattingAdapter.submitItem(ChatResponse(text, "", true))
            delay(100)
            chattingAdapter.submitItem(
                ChatResponse(
                    getString(R.string.max_limit_warning),
                    "stop",
                    false,
                    isTyping = true
                )
            )
            binding.recyclerChat.smoothScrollToPosition(chattingAdapter.dataList.size - 1)
            delay(3800)
//            goToPremium()
        }
    }

    private fun handleResponseError() {
        chattingAdapter.removeLoadingItem()
        chattingAdapter.notifyItemRemoved(chattingAdapter.dataList.size - 1)
        isQuestionSubmit = true
        binding.lottieSearch.myVisibility(false)
        binding.lottieSearch.cancelAnimation()
        binding.ivChatSubmit.myVisibility(true)
        myToast(getString(R.string.some_error_occurred_please_try_again))
    }

    private fun submitSenderItem(text: String) {
        mainScope.launch {
            kotlin.runCatching {
                isMsgSend = true
                binding.etChat.text.clear()
                if (chattingAdapter.dataList.size > 0) chattingAdapter.notifyItemChanged(chattingAdapter.dataList.size - 1)
//                RingtonePlayer.playSound(
//                    requireContext(),
//                    Uri.parse("android.resource://${context?.packageName}/raw/sent")
//                )
                chattingAdapter.submitItem(ChatResponse(text, "", true))
                binding.recyclerChat.smoothScrollToPosition(chattingAdapter.dataList.size - 1)
                delay(100)
//                chatAdapter.addLoadingItem()
//                delay(200)
                isMsgSend = false
            }
        }
    }

    private fun submitResponse(responseModel: ChatResponse) {
        (requireActivity() as MainActivity).deductMessageCount()
        mainScope.launch {
            kotlin.runCatching {
//                RingtonePlayer.playSound(
//                    requireContext(),
//                    Uri.parse("android.resource://${context?.packageName}/raw/recieved")
//                )
//                chatAdapter.removeLoadingItem()
                responseModel.isTyping = true
                chattingAdapter.submitItem(responseModel)
                binding.recyclerChat.smoothScrollToPosition(chattingAdapter.dataList.size - 1)
            }
        }
    }

    private fun updateSettings() {
        isAddedToDB = false
        isQuestionSubmit = false
//        binding.lottieSearch.playAnimation()
//        binding.lottieSearch.myVisibility(true)
        binding.ivChatSubmit.myVisibility(false)
        binding.etChat.hideKeyboard()
        chattingAdapter.indexStart = 0
        chattingAdapter.mHandler.removeCallbacks(chattingAdapter.mCharacterAdder)
        binding.ivMore.myVisibility(true)
        if (isFriendChatInitiate) isFriendChatInitiate = false
    }

    private suspend fun saveChatHistory(text: String) {
        withContext(Dispatchers.IO) {
            if (isFirstChat && historyId == "") {
                isFirstChat = false
                historyId = dbViewModel.saveHistoryId(
                    Histories(
                        UUID.randomUUID().toString(),
                        senderFirstMessage = text,
                        receiverFirstMessage = "",
                        character = if (isCharacter) characterName else "",
                        friend = if (isFriend) characterName else null
                    )
                )
            }

            delay(200)
            dbViewModel.insertHistoryChat(
                HistoryChat(
                    message = text,
                    isSender = true,
                    userId = historyId
                )
            )
        }
    }

    private suspend fun updateResponseHistory(responseModel: ChatResponse) {
        withContext(Dispatchers.IO) {
            dbViewModel.updateFirstResponse(
                newFirstReceiverMessage = responseModel.text.toString(),
                id = historyId
            )
            dbViewModel.insertHistoryChat(
                HistoryChat(
                    message = responseModel.text.toString(),
                    isSender = false,
                    userId = historyId
                )
            )
            isAddedToDB = true
        }
    }

    private fun friendInitiateChat(text: String) {
        RingtonePlayer.playSound(
            requireContext(),
            Uri.parse("android.resource://${context?.packageName}/raw/recieved")
        )
        chattingAdapter.submitItem(ChatResponse(text, "stop", isSender = false, isTyping = false))
        binding.recyclerChat.smoothScrollToPosition(chattingAdapter.dataList.size - 1)
        binding.ivMore.myVisibility(true)
        ioScope.launch {
            if (isFirstChat && historyId == "") {
                isFirstChat = false
                historyId = dbViewModel.saveHistoryId(
                    Histories(
                        UUID.randomUUID().toString(),
                        senderFirstMessage = "__auto_send",
                        receiverFirstMessage = text,
                        character = if (isCharacter) characterName else "",
                        friend = if (isFriend) characterName else null
                    )
                )
            }
            delay(200)
            dbViewModel.insertHistoryChat(
                HistoryChat(
                    message = text,
                    isSender = false,
                    userId = historyId
                )
            )
            dbViewModel.updateFirstResponse(newFirstReceiverMessage = text, id = historyId)
            isAddedToDB = true
        }
    }

    private fun initiateChat(text: String) {
        mainScope.launch {
            isFriendChatInitiate = true
            chattingAdapter.submitItem(
                ChatResponse(
                    text,
                    "stop",
                    isSender = false,
                    isTyping = false
                )
            )
            binding.recyclerChat.smoothScrollToPosition(chattingAdapter.dataList.size - 1)
            binding.ivMore.myVisibility(true)
        }
    }

    fun goToPremium() {
        navigateToFragment(R.id.premiumFragment, null)
    }

    @SuppressLint("NotifyDataSetChanged")
    private fun initClicks() {
        binding.ivDisclaimer.setOnClickListener {
            showDisclaimer(it)
        }
        binding.ivChatBack.setOnClickListener {
            lifecycleScope.launch(Dispatchers.Main) {
                binding.etChat.hideKeyboard()
                delay(50)
                onBackPressedCallback.handleOnBackPressed()
            }
        }
        binding.ivChatSubmit.setOnClickListener {
            if (binding.etChat.text.isNotEmpty()) {
                if (isQuestionSubmit) {
                    if (requireContext().checkInternet()) {
                        if (BillingUtil(requireActivity()).isPremium()) {
                            getChatResponse(binding.etChat.text.toString())
                        } else {
//                            if (pref.getInt(SharePref.messageCount, 5) > 0) { //chat limit
                                getChatResponse(binding.etChat.text.toString())
//                            } else {
//                                (requireActivity() as MainActivity).showRewardDialog()
//                            }
                        }
                    } else {
                        myToast(getString(R.string.no_internet_connection))
                    }
                }
            }
        }
        binding.ivChatMic.setOnClickListener {
            val sttIntent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
            sttIntent.putExtra(
                RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
            )
            sttIntent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
            sttIntent.putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak now!")
            try {
                speakIntentLauncher.launch(sttIntent)
            } catch (e: ActivityNotFoundException) {
                myToast(getString(R.string.speak_function_not_available))
            }
        }
        binding.ivMore.setOnClickListener {
            showPopup(it, 1)
        }
        isTyping.observe(viewLifecycleOwner) {
            if (it) {
                binding.onlineTv.text = getString(R.string.typing)
            } else {
                binding.onlineTv.text = getString(R.string.online)
            }
        }
    }

    private fun showDisclaimer(v: View) {
        binding.etChat.hideKeyboard()
        val view = PopupDisclaimerBinding.inflate(layoutInflater)
        val popupWindow = PopupWindow(
            view.root,
            RelativeLayout.LayoutParams.WRAP_CONTENT,
            RelativeLayout.LayoutParams.WRAP_CONTENT,
            true
        )
        popupWindow.elevation = 10.0f
        popupWindow.showAsDropDown(v, 0, -v.height / 3, Gravity.TOP)
    }


    private fun showPopup(v: View, chatType: Int = 1) {
        //1 simple
        //2 character
        //3 friend
        binding.etChat.hideKeyboard()
        val view = PopupChatBinding.inflate(layoutInflater)
        val popupWindow = PopupWindow(
            view.root,
            RelativeLayout.LayoutParams.WRAP_CONTENT,
            RelativeLayout.LayoutParams.WRAP_CONTENT,
            true
        )
        popupWindow.showAsDropDown(v, 0, -v.height / 3, Gravity.TOP)


        view.tvShareChat.setOnClickListener {
            popupWindow.dismiss()
            val text = StringBuilder()
            text.append("Ahelps Conversation:\n")
            lifecycleScope.launch(Dispatchers.IO) {
                chattingAdapter.dataList.forEach {
                    if (it.isSender) {
                        text.append("\nYou: ${it.text.toString()}")
                    } else {
                        text.append("\n${if (isCharacter || isFriend) characterName else "ASKI"}: ${it.text.toString()}")
                    }
                }
                withContext(Dispatchers.Main) {
                    requireContext().shareText(text.toString())
                }
            }
        }

        view.tvClearChat.setOnClickListener {
            popupWindow.dismiss()
            if (isTyping.value == false) {
                if (chattingAdapter.dataList.size > 0) {
                    lifecycleScope.launch(Dispatchers.IO) {
                        dbViewModel.deleteMessageRows(historyId)
                        dbViewModel.deleteHistory(historyId)
                        withContext(Dispatchers.Main) {
                            chattingAdapter.dataList.clear()
                            chattingAdapter.notifyDataSetChanged()
                            binding.ivGoToBottom.myVisibility(false)
                            myToast(getString(R.string.chat_cleared))
                        }
                    }
                } else {
                    myToast(getString(R.string.chat_is_already_cleared))
                }
            } else {
                myToast(getString(R.string.please_wait_for_the_response_to_complete))
            }
        }


    }

    private var speakIntentLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            try {
                if (result.resultCode == AppCompatActivity.RESULT_OK) {
                    val dataArray =
                        result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                    if (!dataArray.isNullOrEmpty()) {
                        val data = dataArray[0]
                        if (data.toString().isNotEmpty()) {
                            Handler(Looper.getMainLooper()).postDelayed({
                                if (data != "" && data.trim() != "") {
                                    binding.etChat.setText(data)
                                }
                            }, 50)
                        }

                    }

                }
            } catch (e: Exception) {
                e.printStackTrace()
            } catch (e: java.lang.Exception) {
                e.printStackTrace()
            }
        }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            mTextToSpeech.language = Locale.forLanguageTag("en")
        } else {
            myToast(getString(R.string.initialization_failed))
        }
    }

    fun stopAndRegenerateResponse() {
        if (ioScope.isActive) {
            ioScope.cancel()
        }
        if (!isAddedToDB) {
            dbViewModel.insertHistoryChat(
                HistoryChat(
                    message = chattingAdapter.getItemText(),
                    isSender = false,
                    userId = historyId
                )
            )
        }
        dbViewModel.updateFirstResponse(
            newFirstReceiverMessage = chattingAdapter.getItemText(),
            id = historyId
        )
        isQuestionSubmit = true
        binding.lottieSearch.myVisibility(false)
        binding.lottieSearch.cancelAnimation()
        binding.ivChatSubmit.myVisibility(true)
    }

    fun onFinishCustomTextView() {
        isQuestionSubmit = true
//        binding.lottieSearch.myVisibility(false)
//        binding.lottieSearch.cancelAnimation()
        binding.ivChatSubmit.myVisibility(true)
    }

    private fun detectScrollEnd() {
        binding.recyclerChat.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrollStateChanged(recyclerView: RecyclerView, newState: Int) {
                super.onScrollStateChanged(recyclerView, newState)
                if (isMsgSend) {
                    binding.ivGoToBottom.myVisibility(false)
                } else {
                    if (!recyclerView.canScrollVertically(1)) {
                        binding.ivGoToBottom.myVisibility(false)
                    } else {
                        binding.ivGoToBottom.myVisibility(true)
                    }
                }
            }
        })
        binding.ivGoToBottom.setOnClickListener {
            binding.recyclerChat.scrollToPosition(chattingAdapter.dataList.size - 1)
            binding.ivGoToBottom.myVisibility(false)
        }
    }

    override fun onDestroyView() {
        InterstitialManager.showAndLoadInterstitial(requireActivity(), getString(R.string.normal_interstitial),true) {}
        if (::mTextToSpeech.isInitialized) {
            mTextToSpeech.stop()
            mTextToSpeech.shutdown()
        }
        if (ioScope.isActive) {
            ioScope.cancel()
        }
        RingtonePlayer.releasePlayer()
        super.onDestroyView()
    }


    private fun loadBanner(activity: Activity, nativeContainer: ConstraintLayout, adMobContainer: FrameLayout, adMobId: String) {
//        val bannerAdView = AdView(activity)
//        adMobContainer.removeAllViews()
//        adMobContainer.addView(bannerAdView)
//        bannerAdView.adUnitId = adMobId
////        val extras = Bundle()
////        extras.putString("collapsible", "bottom")
//        val adRequest: AdRequest = AdRequest.Builder().build()
//        val adSize = getAdSize(activity)
//        bannerAdView.setAdSize(adSize)
//        bannerAdView.loadAd(adRequest)
//        val loadingAD = nativeContainer.findViewById<TextView>(R.id.loading_ad_collapsable)
//        loadingAD.visibility = View.VISIBLE
//        bannerAdView.adListener = object : AdListener() {
//            override fun onAdFailedToLoad(loadAdError: LoadAdError) {
//                super.onAdFailedToLoad(loadAdError)
                nativeContainer.visibility = View.GONE
//            }
//
//            override fun onAdLoaded() {
//                super.onAdLoaded()
//                loadingAD.visibility = View.GONE
//                nativeContainer.visibility = View.VISIBLE
//                adMobContainer.visibility = View.VISIBLE
//            }
//        }
    }

//    private fun getAdSize(activity: Activity): AdSize {
//        //Determine the screen width to use for the ad width.
//        val display: Display = activity.windowManager.defaultDisplay
//        val outMetrics = DisplayMetrics()
//        display.getMetrics(outMetrics)
//        val widthPixels = outMetrics.widthPixels.toFloat()
//        val density = outMetrics.density
//
//        //you can also pass your selected width here in dp
//        val adWidth = (widthPixels / density).toInt()
//
//        //return the optimal size depends on your orientation (landscape or portrait)
//        return AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(activity, adWidth)
//    }

}