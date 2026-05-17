package com.osintaria.data.db

import androidx.room.TypeConverter
import kotlinx.serialization.json.Json
import kotlinx.serialization.encodeToString
import kotlinx.serialization.decodeFromString

/**
 * Type converters for Room database to handle complex types.
 */
class Converters {

    @TypeConverter
    fun stringListToJson(value: List<String>?): String? {
        return value?.let { Json.encodeToString(it) }
    }

    @TypeConverter
    fun jsonToStringList(value: String?): List<String>? {
        return value?.let { Json.decodeFromString(it) }
    }

    @TypeConverter
    fun floatArrayToJson(value: FloatArray?): String? {
        return value?.let { Json.encodeToString(it.toList()) }
    }

    @TypeConverter
    fun jsonToFloatArray(value: String?): FloatArray? {
        return value?.let {
            Json.decodeFromString<List<Float>>(it).toFloatArray()
        }
    }
}

