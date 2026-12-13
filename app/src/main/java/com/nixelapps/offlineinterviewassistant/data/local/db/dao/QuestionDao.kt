package com.nixelapps.offlineinterviewassistant.data.local.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.nixelapps.offlineinterviewassistant.data.local.db.entity.QuestionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface QuestionDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuestions(questions: List<QuestionEntity>)

    @Query("SELECT * FROM questions WHERE section_id = :sectionId")
    fun getQuestionsForSection(sectionId: Long): Flow<List<QuestionEntity>>

    // DEC-011: Confirmed questions only eligible for Topic Practice & Basic Mock Interview
    @Query("""
        SELECT q.* FROM questions q 
        INNER JOIN sections s ON q.section_id = s.id 
        INNER JOIN documents d ON s.document_id = d.id 
        WHERE d.is_active = 1 AND (q.classification = 'CONFIRMED_QUESTION' OR q.is_user_confirmed = 1)
    """)
    fun getConfirmedPracticeQuestions(): Flow<List<QuestionEntity>>

    @Query("""
        SELECT q.* FROM questions q 
        WHERE q.section_id = :sectionId AND (q.classification = 'CONFIRMED_QUESTION' OR q.is_user_confirmed = 1)
    """)
    fun getConfirmedQuestionsForSection(sectionId: Long): Flow<List<QuestionEntity>>

    @Query("UPDATE questions SET is_user_confirmed = 1 WHERE id = :questionId")
    suspend fun confirmPossibleQuestion(questionId: Long)
}
