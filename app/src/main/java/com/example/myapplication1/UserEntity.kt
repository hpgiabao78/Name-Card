package com.example.myapplication1

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverter
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val phone: String,
    val email: String = "",
    val jobTitle: String,
    val company: String = "",
    val location: String,
    val interests: List<String> = emptyList(),
    val isSavedByUser: Boolean = false,
    val tfidfVector: FloatArray? = null
)

class Converters {
    @TypeConverter
    fun fromStringToList(value: String): List<String> {
        val listType = object : TypeToken<List<String>>() {}.type
        return Gson().fromJson(value, listType)
    }

    @TypeConverter
    fun fromListToString(list: List<String>): String {
        return Gson().toJson(list)
    }

    @TypeConverter
    fun fromFloatArrayToString(array: FloatArray?): String? {
        return Gson().toJson(array)
    }

    @TypeConverter
    fun fromStringToFloatArray(value: String?): FloatArray? {
        return Gson().fromJson(value, FloatArray::class.java)
    }
}
