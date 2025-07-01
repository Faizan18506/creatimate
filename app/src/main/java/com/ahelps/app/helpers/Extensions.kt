package com.ahelps.app.helpers

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.fragment.app.Fragment
import com.ahelps.app.BuildConfig
import com.ahelps.app.R
import com.ahelps.app.api.model.ChatRequest
import com.ahelps.app.api.model.Message
import com.ahelps.app.model.ChatResponse

object Extensions {

    fun View.myVisibility(setVisible: Boolean) {
        visibility = if (setVisible) {
            View.VISIBLE
        } else {
            View.GONE
        }
    }

    fun requestSimpleResponse(question: String, token: Int = Constants.tokens): ChatRequest {
        return ChatRequest(
            messages = listOf(Message("user", question)),
            max_tokens = token
        )
    }

    fun requestWithQuery(
        list: List<ChatResponse>,
        question: String,
        token: Int = Constants.tokens,
        character: String? = null,
        homeItem: String? = null,
        isFriend: Boolean
    ): ChatRequest {
        val msgList = ArrayList<Message>()
        
        // Add system prompt based on character or home item
        if (character != null) {
            msgList.add(Message("system", "Act as "+ Constants.scriptForName(character)))
        } else if (homeItem != null) {
            msgList.add(Message("system", "Act as "+ Constants.scriptForHomeItem(homeItem)))
        }
        
        // Add previous messages
        list.forEach {
            if (it.isSender) {
                msgList.add(Message("user", it.text?.take(70).toString()))
            }
        }
        
        // Add current query
        if (character != null) {
            if (isFriend) {
                msgList.add(
                    Message(
                        "user",
                        "Act as my ${getRandomFriendCall()} $character and answer to this query: $question, complete answer in 50 words"
                    )
                )
            } else {
                msgList.add(
                    Message(
                        "user",
                        "Act as $character and answer to this query: $question, complete answer in 50 words"
                    )
                )
            }
        } else if (homeItem != null) {
            msgList.add(
                Message(
                    "user",
                    "Answer this query about $homeItem: $question, complete answer in 50 words, answer should be complete"
                )
            )
        } else {
            msgList.add(Message("user", "Answer this query: $question, complete answer in 50 words"))
        }
        
        return ChatRequest(messages = msgList.toList(), max_tokens = token)
    }

    private fun getRandomFriendCall(): String {
        val rand = 1..7
        return when (rand.random()) {
            1 -> "friend"
            2 -> "buddy"
            3 -> "mate"
            4 -> "bro"
            5 -> "pal"
            6 -> "best friend"
            7 -> "bestie"
            else -> "friend"
        }
    }

    fun requestBodyAgain(
        question: String,
        oldText: String,
        character: String? = null,
        isFriend: Boolean,
        token: Int = Constants.tokens
    ): ChatRequest {
        var oldTextPrefix = ""
        oldTextPrefix = if (isFriend) {
            "Act as my ${getRandomFriendCall()} $character and answer to this query: $oldText, complete answer in 50 words"
        } else {
            "Act as $character and answer to this query: $oldText, complete answer in 50 words"
        }

        return ChatRequest(
            messages = listOf(
                Message("user", question),
                Message("assistant", oldTextPrefix),
                Message("user", "Continue")
            ), max_tokens = token
        )
    }

    fun Context.checkInternet(): Boolean {
        val connectivityManager =
            this.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val nw = connectivityManager.activeNetwork ?: return false
        val actNw = connectivityManager.getNetworkCapabilities(nw) ?: return false
        return when {
            actNw.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> true
            actNw.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> true
            actNw.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> true
            else -> false
        }
    }

    fun Fragment.myToast(message: String) {
        activity?.let {
            Toast.makeText(it, message, Toast.LENGTH_SHORT).show()
        }
    }

    fun EditText.hideKeyboard() {
        try {
            clearFocus()
            val imm = context.getSystemService(Activity.INPUT_METHOD_SERVICE) as InputMethodManager?
            imm?.hideSoftInputFromWindow(this.windowToken, 0)
        } catch (_: Exception) {
        } catch (_: java.lang.Exception) {
        }
    }

    fun EditText.showKeyboard() {
        post {
            Handler(Looper.getMainLooper()).postDelayed({
                requestFocus()
                val imm =
                    context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
                imm.showSoftInput(this, InputMethodManager.SHOW_IMPLICIT)
            }, 200)
        }
    }

    private var lastClickTime: Long = 0
    fun View.setOnOneClickListener(debounceTime: Long = 200L, action: () -> Unit) {
        this.setOnClickListener(object : View.OnClickListener {
            override fun onClick(v: View) {
                if (SystemClock.elapsedRealtime() - lastClickTime < debounceTime) return
                else action()
                lastClickTime = SystemClock.elapsedRealtime()
            }
        })
    }

    fun Context.isDarkThemeOn(): Boolean {
        return resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK == Configuration.UI_MODE_NIGHT_YES
    }
     fun Context.isRtl(): Boolean {
        return this.resources.configuration.layoutDirection == ViewCompat.LAYOUT_DIRECTION_RTL
    }

    fun Context.copiedText(text: String) {
        try {
            val clipboard =
                getSystemService(AppCompatActivity.CLIPBOARD_SERVICE) as ClipboardManager
            val clip = ClipData.newPlainText("ASKI Text", text)
            clipboard.setPrimaryClip(clip)
            Toast.makeText(this, getString(R.string.text_copied), Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            e.printStackTrace()
        } catch (e: java.lang.Exception) {
            e.printStackTrace()
        }
    }

    fun Context.shareText(text: String) {
        val shareIntent = Intent(Intent.ACTION_SEND)
        shareIntent.type = "text/plain"
        shareIntent.putExtra(Intent.EXTRA_SUBJECT, resources.getString(R.string.app_name))
        shareIntent.putExtra(Intent.EXTRA_TEXT, text)
        startActivity(Intent.createChooser(shareIntent, "Choose one"))
    }

    fun Context.shareApp() {
        try {

            val shareIntent = Intent(Intent.ACTION_SEND)
            shareIntent.type = "text/plain"
            var shareMessage = buildString {
                append("\n")
                append("Check this ASKI application")
                append("\n\n")
                append("Application link:")
                append("\n")
            }
            shareMessage =
                "${shareMessage}https://play.google.com/store/apps/details?id=${BuildConfig.APPLICATION_ID}".trimIndent()
            shareIntent.putExtra(Intent.EXTRA_TEXT, shareMessage)
            startActivity(Intent.createChooser(shareIntent, "choose one"))
        } catch (e: Exception) {
            //e.toString();
        }
    }
     fun Context.launchMarket() {
        val uri = Uri.parse("market://details?id=$packageName")
        val myAppLinkToMarket = Intent(Intent.ACTION_VIEW, uri)
        try {
            this.startActivity(myAppLinkToMarket)
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(this, getString(R.string.unable_to_find_market_app), Toast.LENGTH_LONG)
                .show()
        }
    }

}