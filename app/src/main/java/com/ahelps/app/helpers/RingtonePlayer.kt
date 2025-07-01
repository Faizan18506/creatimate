package com.ahelps.app.helpers

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.Uri
import android.util.Log


object RingtonePlayer {

    private var mp: MediaPlayer? = null

    fun playSound(context: Context?, uri: Uri?) {
        mp = MediaPlayer()
        if (!mp!!.isPlaying) {
            if (context != null && uri != null) {
                mp!!.setAudioAttributes(AudioAttributes.Builder().setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build())
                try {
                    mp?.setDataSource(context, uri)
                } catch (e: Exception) {
                    e.printStackTrace()
                }

                try {
                    mp?.prepare()
                } catch (E: Exception) {
                    Log.d("Tone", "Exception: ${E.message}")
                    E.printStackTrace()
                }


                mp?.isLooping = false
                mp?.start()

            }
        }

    }

    fun releasePlayer() {
        try {
            if (mp != null) {
                mp?.release()
            }
        } catch (E: Exception) {
            E.printStackTrace()
        }

    }
}