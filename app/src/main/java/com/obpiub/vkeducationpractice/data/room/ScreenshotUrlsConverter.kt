package com.obpiub.vkeducationpractice.data.room

import androidx.room.TypeConverter
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class ScreenshotUrlsConverter {
    private val gson = Gson()
    private val listType = object : TypeToken<List<String>>() {}.type

    @TypeConverter
    fun encode(urls: List<String>): String = gson.toJson(urls, listType)

    @TypeConverter
    fun decode(value: String): List<String> = gson.fromJson(value, listType)
}
