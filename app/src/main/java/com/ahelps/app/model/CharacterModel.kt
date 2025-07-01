package com.ahelps.app.model

import com.google.errorprone.annotations.Keep

@Keep
data class CharacterModel(val name:String, val desc:String, val img:Int)
