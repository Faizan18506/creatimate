package com.ahelps.app.helpers

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.os.Environment
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.ahelps.app.R
import java.text.SimpleDateFormat
import java.util.*

object Constants {

    private const val SECOND = 1
    private const val MINUTE = 60 * SECOND
    private const val HOUR = 60 * MINUTE
    private const val DAY = 24 * HOUR

    private fun currentDate(): Long {
        val calendar = Calendar.getInstance()
        return calendar.timeInMillis
    }

    fun dayAgoMatch(time: Long): Boolean {
        val now = currentDate()
        // convert back to second
        val diff = (now - time) / 1000
        return diff > 1 * DAY
    }
    fun hourAgoMatch(time: Long): Boolean {
        val now = currentDate()
        // convert back to second
        val diff = (now - time) / 1000
        return diff > 60 * MINUTE
    }
    var apiAuthenticationOne = ""
    var apiAuthenticationTwo = ""
    var apiAuthenticationThree = ""
    var apiAuthenticationFour = ""

    const val WEEKLY = "weekly-kend"
    const val MONTHLY = "monthly-kend"
    const val YEARLY = "yearly-kend"
    const val LIFE_TIME = "lifetime-kend"

    var showAdBackPremium = false

    var isAppOpenAdShowing = false
    var appOpenAndInterstitialTime = 30
    var appOpenAndInterstitialTimeElapsed = 0L
    var appOpen_Ad_Time = 10
    var isSplash = false
    var isInterstitialAdShowing = false
    var interstitial_ad_time = 60
    var nativeAdRefreshTime = 30
    var tokens = 150
    var isPauseActivity = false
    var isPremium=false

    var imagePurchaseCallback: () -> Unit = {}


    val APP_DIR: String =
        Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS).absolutePath + "/Ahelps/"

    fun getImageForName(character: String): Int {
        return when (character) {
            "Simon Ghost Riley" -> R.drawable.c1
            "Suntzu" -> R.drawable.c2
            "Bart Simpson" -> R.drawable.c3
            "Harry Potter" -> R.drawable.c4
            "Donald Trump" -> R.drawable.c5
            "Joe Biden" -> R.drawable.c6
            "Peter Griffen" -> R.drawable.c7
            "Andrew Tate" -> R.drawable.c8
            "Darth Vader" -> R.drawable.c9
            "Scooby Doo" -> R.drawable.c10
            "Sponge Bob" -> R.drawable.c11
            "Stewie Griffen" -> R.drawable.c12
            "Joker" -> R.drawable.c13
            else -> {
                R.drawable.splash_icon
            }
        }
    }


    fun View.show() {
        this.visibility = View.VISIBLE
    }

    fun View.hide() {
        this.visibility = View.GONE
    }

    fun Fragment.mToast(msg: String) {
        Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show()
    }

    @SuppressLint("SimpleDateFormat")
    fun getTimeFromStamp(stamp: Long): String {
        val calendar = Calendar.getInstance()
        calendar.timeInMillis = stamp
        val format = SimpleDateFormat("hh:mm a")
        return format.format(calendar.time)
    }

    fun View.hideKeyboard() {
        try {
            clearFocus()
            val imm = context.getSystemService(Activity.INPUT_METHOD_SERVICE) as InputMethodManager?
            imm?.hideSoftInputFromWindow(this.windowToken, 0)
        } catch (_: Exception) {
        } catch (_: java.lang.Exception) {
        }
    }

    fun View.showKeyboard() {

        requestFocus()
        val imm =
            context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        imm.showSoftInput(this, InputMethodManager.SHOW_IMPLICIT)


    }

    fun Fragment.myToast(text: String) {
        Toast.makeText(requireContext(), text, Toast.LENGTH_SHORT).show()
    }


    fun scriptForName(character: String): String {
        return when (character) {
            "Simon Ghost Riley" -> "Lieutenant Simon Ghost Riley was a British special forces operator in Call of duty"
            "Suntzu" -> "Sun Tzu was a Chinese military general, strategist, philosopher, and writer"
            "Bart Simpson" -> "Bart Simpson is a fictional character in the American animated television series"
            "Harry Potter" -> "Harry Potter is a wizard, the only child of James and Lily in harry potter series"
            "Donald Trump" -> "Donald John Trump is an American politician, media personality, and businessman and president of USA"
            "Joe Biden" -> "Joe Biden is an American politician who is the 46th and current president of USA"
            "Peter Griffin" -> "Peter Griffen is a fictional character and the main protagonist of the American Sitcom series."
            "Andrew Tate" -> "Emory Andrew Tate III is an American-British media personality, businessman and kickboxer"
            "Darth Vader" -> "Darth Vader is a fictional character in the Star Wars franchise. The villian and turned toward dark side"
            "Scooby Doo" -> "Scooby-Doo is the eponymous character and protagonist of the animated television"
            "Sponge Bob" -> "SpongeBob is a childish, joyful, and clumsy sea sponge who lives under sea in pineapple"
            "Stewie Griffin" -> "Stewie Griffin is a fictional character from the animated television series Family Guy"
            "Joker" -> "The Joker is a supervillain appearing in American comic books published by DC Comics"
            else -> "Act as $character"
        }
    }

    fun scriptForHomeItem(itemTitle: String): String {
        return when (itemTitle) {
            "Sending Emails" -> "An expert email writer who can help craft professional, effective, and concise emails for various purposes"
            "Write Letters" -> "A professional letter writer who can create formal applications, cover letters, and business correspondence"
            "Job Interview" -> "A career coach specializing in job interview preparation with expertise in common questions and best practices"
            "Proof Reading" -> "A meticulous proofreader who can analyze and correct mistakes in written content"
            "Translation" -> "A multilingual translator who can help translate text and phrases between different languages"
            "Write Assignments" -> "An academic assistant who can help with writing and structuring assignments across various subjects"
            "Exam Preparation" -> "An educational tutor who can help prepare for exams with study strategies and practice questions"
            "Career Guidance" -> "A career counselor who provides professional advice on career paths and development"
            "Study Tips" -> "An educational expert who provides effective study techniques for different subjects"
            "Recommendation" -> "An advisor who can recommend educational content and resources for various learning needs"
            "Engaging Captions" -> "A social media specialist who creates engaging captions for platforms like Twitter and Instagram"
            "Audience Engagement" -> "A digital marketing expert who develops strategies to engage online audiences"
            "Content Ideas" -> "A creative content strategist who generates ideas for visual and written content"
            "Make Posts" -> "A social media content creator who crafts engaging posts for various platforms"
            "Hashtag Suggestion" -> "A social media trend analyst who suggests relevant and trending hashtags for posts"
            "Video Scripts" -> "A scriptwriter who creates compelling scripts for videos and presentations"
            "Stress Management" -> "A wellness coach specializing in stress reduction techniques and mental health strategies"
            "Weight Management" -> "A nutrition and fitness expert who provides strategies for effective weight management"
            "Health Education" -> "A health educator who provides information on various health topics and wellness practices"
            "Workout Planning" -> "A fitness trainer who designs personalized workout routines for different goals"
            "Exercise Recommendations" -> "A fitness specialist who recommends exercises for improving physical fitness and energy"
            "Pet Care" -> "A veterinary assistant who provides advice on general pet care and maintenance"
            "Pet Psychology" -> "An animal behaviorist who helps understand pet behavior and psychology"
            "Pet First Aid" -> "A pet healthcare specialist who provides guidance on basic first aid for pets"
            "Recipe Suggestion" -> "A culinary expert who offers a wide range of recipe ideas for various cuisines"
            "Ingredient Substitution" -> "A cooking specialist who suggests suitable substitutions for ingredients"
            "Cooking for Occasions" -> "An event chef who provides recipe ideas and menu planning for special occasions"
            else -> "An expert in $itemTitle who can provide helpful information and guidance"
        }
    }

}