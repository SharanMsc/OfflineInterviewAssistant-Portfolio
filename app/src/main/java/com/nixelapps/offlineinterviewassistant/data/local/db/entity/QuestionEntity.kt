package com.nixelapps.offlineinterviewassistant.data.local.db.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "questions",
    foreignKeys = [
        ForeignKey(
            entity = SectionEntity::class,
            parentColumns = ["id"],
            childColumns = ["section_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["section_id"])]
)
data class QuestionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    @ColumnInfo(name = "section_id")
    val sectionId: Long,
    @ColumnInfo(name = "question_text")
    val questionText: String,
    @ColumnInfo(name = "reference_answer")
    val referenceAnswer: String,
    @ColumnInfo(name = "classification")
    val classification: String, // CONFIRMED_QUESTION or POSSIBLE_QUESTION
    @ColumnInfo(name = "is_user_confirmed")
    val isUserConfirmed: Boolean = false
)
