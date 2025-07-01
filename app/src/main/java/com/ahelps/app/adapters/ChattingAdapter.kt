package com.ahelps.app.adapters

import android.app.AlertDialog
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.AnimationUtils
import android.widget.TextView
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.google.firebase.database.ktx.database
import com.google.firebase.ktx.Firebase
import com.ahelps.app.R
import com.ahelps.app.api.model.Report
import com.ahelps.app.databinding.ItemReceiverChatBinding
import com.ahelps.app.databinding.ItemSenderChatBinding
import com.ahelps.app.databinding.ReportDialogBinding
import com.ahelps.app.helpers.BillingUtil
import com.ahelps.app.helpers.Extensions.copiedText
import com.ahelps.app.helpers.Extensions.myVisibility
import com.ahelps.app.helpers.Extensions.setOnOneClickListener
import com.ahelps.app.helpers.SharePref
import com.ahelps.app.model.ChatResponse
import com.ahelps.app.ui.ChattingFragment
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class ChattingAdapter(private val chattingFragment: ChattingFragment) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    val dataList: ArrayList<ChatResponse> = ArrayList()
    var characterImage: Int = 0
    val mHandler = Handler(Looper.getMainLooper())
    var mTextView: TextView? = null
    var indexStart = 0
    var mText = ""
    var isRequest = 0
    var blink = false
    var animateOnce = false

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return if (viewType == 2) {
            ViewHolderReceiver(ItemReceiverChatBinding.inflate(LayoutInflater.from(parent.context), parent, false))
        } else {
            ViewHolderSender(ItemSenderChatBinding.inflate(LayoutInflater.from(parent.context), parent, false))
        }
    }

    override fun getItemCount(): Int {
        return dataList.size
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        if (holder.itemViewType == 2) {
            (holder as ViewHolderReceiver).bindView(dataList[position])
        } else {
            (holder as ViewHolderSender).bindView(dataList[position])
        }
    }

    override fun getItemViewType(position: Int): Int {
        return if (dataList[position].isSender) {
            1
        } else {
            2
        }
    }

    inner class ViewHolderReceiver(private val itemBinding: ItemReceiverChatBinding) : RecyclerView.ViewHolder(itemBinding.root) {
        fun bindView(receiverItem: ChatResponse) {
                itemBinding.loadingLottie.myVisibility(false)
                itemBinding.layout1.myVisibility(true)
                itemBinding.tvReceiver.myVisibility(true)
                itemBinding.tvReceiverTwo.myVisibility(true)
                itemBinding.ivSpeak.myVisibility(true)
                itemBinding.tvStop.myVisibility(true)
                itemBinding.ivCopy.myVisibility(true)

                if (chattingFragment.isCharacter) {
                    Glide.with(itemBinding.root).load(characterImage).into(itemBinding.ivReceiver)
                } else if (chattingFragment.isFriend) {
                    Glide.with(itemBinding.root).load(characterImage).into(itemBinding.ivReceiver)
                }

                if (receiverItem.isTyping) {
                    itemBinding.tvReceiverTwo.myVisibility(false)
                    itemBinding.tvReceiver.myVisibility(true)
                    itemBinding.tvReport.visibility = View.INVISIBLE
                    mTextView = itemBinding.tvReceiver
                    mText = receiverItem.text.toString()
                    mHandler.removeCallbacks(mCharacterAdder)
                    mHandler.postDelayed(mCharacterAdder, 30)
                    itemBinding.tvStop.myVisibility(true)
                    itemBinding.tvStop.text = itemBinding.root.context.getString(R.string.stop_generating)
                    if (receiverItem.text == chattingFragment.getString(R.string.max_limit_warning)) {
                        itemBinding.tvStop.myVisibility(true)
                        itemBinding.tvStop.text = chattingFragment.getString(R.string.remove_limit)
                        itemBinding.tvStop.setCompoundDrawablesWithIntrinsicBounds(R.drawable.stop_ic, 0, 0, 0)
                    } else {
                        itemBinding.tvStop.setCompoundDrawablesWithIntrinsicBounds(R.drawable.stop_ic, 0, 0, 0)
                    }
                } else {
                    itemBinding.tvReceiverTwo.text = receiverItem.text
                    itemBinding.tvReceiverTwo.myVisibility(true)
                    itemBinding.ivSpeak.myVisibility(true)
                    itemBinding.ivCopy.myVisibility(true)
                    itemBinding.tvReceiver.myVisibility(false)
                    itemBinding.tvReport.visibility = View.VISIBLE

                    if (chattingFragment.isFriendChatInitiate) {
                        itemBinding.tvStop.myVisibility(false)
                    } else {
                        if (adapterPosition == dataList.size - 1) {
                            itemBinding.tvStop.myVisibility(true)
                            if (receiverItem.text == chattingFragment.getString(R.string.max_limit_warning)) {
                                itemBinding.tvStop.text = chattingFragment.getString(R.string.remove_limit)
                                itemBinding.tvStop.setCompoundDrawablesWithIntrinsicBounds(R.drawable.stop_ic, 0, 0, 0)
                            } else {
                                itemBinding.tvStop.text = itemBinding.root.context.getString(R.string.regenerate_response)
                                itemBinding.tvStop.setCompoundDrawablesWithIntrinsicBounds(R.drawable.re_generate, 0, 0, 0)
                            }
                        } else {
                            itemBinding.tvStop.myVisibility(false)
                        }
                    }
                }

                itemBinding.root.setOnLongClickListener {
                    itemBinding.root.context.copiedText(receiverItem.text.toString())
                    true
                }

                itemBinding.tvStop.setOnOneClickListener(600) {
                    if (itemBinding.tvStop.text == itemBinding.root.context.getString(R.string.stop_generating)) {
                        isRequest = 0
                        finishTyping()
                        chattingFragment.stopAndRegenerateResponse()
                    } else if (itemBinding.tvStop.text == chattingFragment.getString(R.string.remove_limit)) {
                        chattingFragment.goToPremium()
                    } else {
                        if (BillingUtil(chattingFragment.requireActivity()).isPremium()) {
                            if (dataList.size > 1) {
                                chattingFragment.getChatResponse(dataList[dataList.size - 2].text.toString())
                            }
                        } else {
                            if (chattingFragment.pref.getInt(SharePref.messageCount, 5) > 0) {
                                chattingFragment.getChatResponse(dataList[dataList.size - 2].text.toString())
                            } else {
                                chattingFragment.goToPremium()
                            }
                        }
                    }
                }

                itemBinding.ivCopy.setOnClickListener {
                    itemBinding.root.context.copiedText(receiverItem.text.toString())
                }

//                itemBinding.ivShare.setOnClickListener {
//                    itemBinding.root.context.shareText(receiverItem.text.toString())
//                }

                itemBinding.ivSpeak.setOnClickListener {
                    chattingFragment.apply {
                        if (!mTextToSpeech.isSpeaking) {
                            mTextToSpeech.speak(receiverItem.text, TextToSpeech.QUEUE_FLUSH, null, "")
                        } else {
                            mTextToSpeech.stop()
                            // Already Speaking
                        }
                    }
                }
            itemBinding.tvReport.setOnClickListener {
                val reportBinding: ReportDialogBinding = ReportDialogBinding.inflate(chattingFragment.layoutInflater)
                val builder: AlertDialog.Builder =
                    AlertDialog.Builder(itemBinding.root.context, R.style.CustomAlertDialog).setView(reportBinding.root)
                val reportDialog = builder.create()
                reportDialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
                reportDialog.setCancelable(true)
                reportDialog.show()

                reportBinding.btnSubmit.setOnClickListener {
                    if (reportBinding.reportTxt.text.isNullOrBlank()) {
                        Toast.makeText(itemBinding.root.context,"Please enter your feedback!",Toast.LENGTH_LONG).show()
                    } else {
                        reportBinding.btnSubmit.isEnabled = false
                        val database = Firebase.database
                        database.getReference("report/${if (chattingFragment.historyId == "") System.currentTimeMillis().toString() else chattingFragment.historyId}").setValue(
                            if (receiverItem.isTyping)
                                Report(itemBinding.tvReceiver.text.toString(),reportBinding.reportTxt.text.toString(),System.currentTimeMillis())
                            else
                                Report(itemBinding.tvReceiverTwo.text.toString(),reportBinding.reportTxt.text.toString(),System.currentTimeMillis())
                        ).addOnSuccessListener {
                            reportDialog.dismiss()
                            Toast.makeText(itemBinding.root.context,"Thanks for your feedback.",Toast.LENGTH_LONG).show()
                        } .addOnFailureListener {
                            reportBinding.btnSubmit.isEnabled = true
                            Toast.makeText(itemBinding.root.context,"Something went wrong please try later!",Toast.LENGTH_LONG).show()
                        }
                    }
                }
                reportBinding.btnReportCancel.setOnClickListener {
                    reportDialog.dismiss()
                }
            }
        }


    }

    private fun finishTyping() {
        mText = ""
        mTextView = null
        mHandler.removeCallbacks(mCharacterAdder)
        dataList[dataList.size - 1].isTyping = false
        chattingFragment.onFinishCustomTextView()
        chattingFragment.isTyping.value = false
        notifyItemChanged(dataList.size - 1)
    }

    val mCharacterAdder: Runnable = object : Runnable {
        override fun run() {
            if (indexStart <= mText.length) {
                val s = mText.subSequence(0, indexStart)
                mTextView?.text = s.toString() + "_"
                indexStart+=6
                mHandler.postDelayed(this, 60)
                chattingFragment.isTyping.value = true
            } else {
                if (isRequest == 0) {
                    finishTyping()
                } else {
                    try {
                        val s = if (indexStart - 1 <= mText.length) {
                            mText.subSequence(0, indexStart - 1).toString()
                        } else {
                            mText
                        }
                        if (!blink) {
                            mTextView?.text = s + "_"
                            blink = true
                        } else {
                            blink = false
                            mTextView?.text = s
                        }
                    } catch (_: Exception) {
                    } catch (_: java.lang.Exception) {
                    }
                    mHandler.postDelayed(this, 300)
                }

            }
        }
    }

    inner class ViewHolderSender(private val itemBinding: ItemSenderChatBinding) : RecyclerView.ViewHolder(itemBinding.root) {
        fun bindView(senderItem: ChatResponse) {
            try {
                if (animateOnce) {
                    if (dataList.size - adapterPosition < 6) {
                        itemBinding.root.startAnimation(AnimationUtils.loadAnimation(itemBinding.root.context, R.anim.rv_slide_to_left))
                    }
                }
            } catch (_: Exception) {
            } catch (_: java.lang.Exception) {
            }
            itemBinding.apply {
                tvSender.text = senderItem.text?.trim()

                ivSpeak.setOnClickListener {
                    chattingFragment.apply {
                        if (!mTextToSpeech.isSpeaking) {
                            mTextToSpeech.speak(senderItem.text, TextToSpeech.QUEUE_FLUSH, null, "")
                        } else {
                            mTextToSpeech.stop()
                            // Already Speaking
                        }
                    }
                }

                ivCopy.setOnClickListener {
                    itemBinding.root.context.copiedText(senderItem.text.toString())
                }


            }
        }

    }

    fun submitList(list: List<ChatResponse>) {
        dataList.clear()
        dataList.addAll(list)
        if (!animateOnce) {
            animateOnce = true
        }
        notifyDataSetChanged()
        chattingFragment.lifecycleScope.launch(Dispatchers.Main) {
            delay(500)
            animateOnce = false
        }
    }

    fun submitItem(chatResponse: ChatResponse) {
        dataList.add(chatResponse)
        notifyItemRangeChanged(dataList.size - 2, 2)
    }

    fun submitItemTwo(chatResponse: ChatResponse) {
        dataList[dataList.size - 1] = chatResponse

    }

    fun getItemText(): String {
        return dataList[dataList.size - 1].text.toString()
    }

    fun addLoadingItem() {
        dataList.add(ChatResponse("-1", "-1", false, isTyping = false))
        notifyItemInserted(dataList.size - 1)
        chattingFragment.binding.recyclerChat.smoothScrollToPosition(dataList.size - 1)
    }

    fun removeLoadingItem() {
        dataList.removeAt(dataList.size - 1)

    }

}