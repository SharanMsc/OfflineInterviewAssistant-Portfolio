package com.nixelapps.offlineinterviewassistant.data.local.db.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "mock_interview_log",
    foreignKeys = [
        ForeignKey(
            entity = MockSessionEntity::class,
            parentColumns = ["session_id"],
            childColumns = ["session_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = QuestionEntity::class,
            parentColumns = ["id"],
            childColumns = ["question_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["session_id"]),
        Index(value = ["question_id"])
    ]
)
data class MockAttemptEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    @ColumnInfo(name = "session_id")
    val sessionId: Long,
    @ColumnInfo(name = "question_id")
    val questionId: Long,
    @ColumnInfo(name = "user_response_text")
    val userResponseText: String? = null,
    @ColumnInfo(name = "self_review_result")
    val selfReviewResult: String, // CORRECT or NEEDS_REVIEW
    @ColumnInfo(name = "attempted_at")
    val attemptedAt: Long = System.currentTimeMillis()
)
