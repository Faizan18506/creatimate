package com.ahelps.app.helpers

import com.ahelps.app.model.LanguagesModel

val languages: ArrayList<LanguagesModel>
    get() {
        val arrayList = ArrayList<LanguagesModel>()
        arrayList.add(LanguagesModel("English", "en"))
        arrayList.add(LanguagesModel("Arabic", "ar"))
        arrayList.add(LanguagesModel("Indonesian", "in"))
        arrayList.add(LanguagesModel("Bengali", "bn"))
        arrayList.add(LanguagesModel("Hindi", "hi"))
        arrayList.add(LanguagesModel("Korean", "ko"))
        arrayList.add(LanguagesModel("Japanese", "ja"))
        arrayList.add(LanguagesModel("Chinese", "zh"))
        arrayList.add(LanguagesModel("Polish", "pl"))
        arrayList.add(LanguagesModel("French", "fr"))
        arrayList.add(LanguagesModel("Turkish", "tr"))
        arrayList.add(LanguagesModel("Thai", "th"))
        arrayList.add(LanguagesModel("Portuguese", "pt"))
        arrayList.add(LanguagesModel("Spanish", "es"))
        arrayList.add(LanguagesModel("German", "de"))
        arrayList.add(LanguagesModel("Dutch", "nl"))
        arrayList.add(LanguagesModel("Urdu", "ur"))
        arrayList.sortBy { it.name }
        return arrayList
    }