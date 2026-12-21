package com.example.rowex.data.local.converter

import androidx.room.TypeConverter
import com.example.rowex.domain.model.Difficulty
import com.example.rowex.domain.model.Mechanics
import com.example.rowex.domain.model.SetType
import com.example.rowex.domain.model.TrackingType

class RoomTypeConverters {

    @TypeConverter
    fun fromStringList(list: List<String>?): String {
        return list?.joinToString(",") ?: ""
    }

    @TypeConverter
    fun toStringList(data: String?): List<String> {
        if (data == null || data.trim().isEmpty()) return emptyList()
        return data.split(",").map { it.trim() }.filter { it.isNotEmpty() }
    }

    @TypeConverter
    fun fromMechanics(mechanics: Mechanics?): String {
        return mechanics?.name ?: Mechanics.COMPOUND.name
    }

    @TypeConverter
    fun toMechanics(data: String?): Mechanics {
        return try {
            if (data.isNullOrBlank()) Mechanics.COMPOUND else Mechanics.valueOf(data)
        } catch (e: Exception) {
            Mechanics.COMPOUND
        }
    }

    @TypeConverter
    fun fromDifficulty(difficulty: Difficulty?): String {
        return difficulty?.name ?: Difficulty.BEG.name
    }

    @TypeConverter
    fun toDifficulty(data: String?): Difficulty {
        return try {
            if (data.isNullOrBlank()) Difficulty.BEG else Difficulty.valueOf(data)
        } catch (e: Exception) {
            Difficulty.BEG
        }
    }

    @TypeConverter
    fun fromTrackingType(trackingType: TrackingType?): String {
        return trackingType?.name ?: TrackingType.WEIGHT_REPS.name
    }

    @TypeConverter
    fun toTrackingType(data: String?): TrackingType {
        return try {
            if (data.isNullOrBlank()) TrackingType.WEIGHT_REPS else TrackingType.valueOf(data)
        } catch (e: Exception) {
            TrackingType.WEIGHT_REPS
        }
    }

    @TypeConverter
    fun fromSetType(setType: SetType?): String {
        return setType?.name ?: SetType.WORKING.name
    }

    @TypeConverter
    fun toSetType(data: String?): SetType {
        return try {
            if (data.isNullOrBlank()) SetType.WORKING else SetType.valueOf(data)
        } catch (e: Exception) {
            SetType.WORKING
        }
    }
}
