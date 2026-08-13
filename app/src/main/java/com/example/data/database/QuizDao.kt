package com.example.data.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface QuizDao {
    @Query("SELECT * FROM score_records ORDER BY score DESC, timestamp DESC")
    fun getAllScores(): Flow<List<ScoreRecord>>

    @Query("SELECT * FROM score_records ORDER BY score DESC LIMIT :limit")
    fun getTopScores(limit: Int = 20): Flow<List<ScoreRecord>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertScore(scoreRecord: ScoreRecord)

    @Query("SELECT * FROM custom_quizzes ORDER BY createdAt DESC")
    fun getAllCustomQuizzes(): Flow<List<CustomQuizEntity>>

    @Query("SELECT * FROM custom_questions WHERE quizId = :quizId")
    fun getQuestionsForQuiz(quizId: Int): Flow<List<CustomQuestionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomQuiz(quiz: CustomQuizEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomQuestions(questions: List<CustomQuestionEntity>)

    @Query("DELETE FROM custom_quizzes WHERE id = :quizId")
    suspend fun deleteCustomQuiz(quizId: Int)

    @Query("DELETE FROM custom_questions WHERE quizId = :quizId")
    suspend fun deleteCustomQuestionsForQuiz(quizId: Int)
}
