package com.aksharadeep.tutor.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.aksharadeep.tutor.data.local.entity.SubjectEntity
import com.aksharadeep.tutor.data.local.entity.ChapterEntity
import com.aksharadeep.tutor.data.local.entity.QuestionEntity
import com.aksharadeep.tutor.data.local.entity.QuizResultEntity
import com.aksharadeep.tutor.data.local.entity.DailyGoalEntity
import kotlinx.coroutines.flow.Flow

@Dao interface SubjectDao {
    @Query("SELECT * FROM subjects") fun getAllSubjects(): Flow<List<SubjectEntity>>
    @Query("SELECT * FROM subjects WHERE isSelected = 1") fun getSelectedSubjects(): Flow<List<SubjectEntity>>
    @Query("SELECT * FROM subjects WHERE id = :id") suspend fun getSubjectById(id: String): SubjectEntity?
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insertAll(subjects: List<SubjectEntity>)
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insert(subject: SubjectEntity)
    @Query("UPDATE subjects SET isSelected = :selected WHERE id = :subjectId") suspend fun updateSelection(subjectId: String, selected: Boolean)
}

@Dao interface ChapterDao {
    @Query("SELECT * FROM chapters WHERE subjectId = :subjectId") fun getChaptersBySubject(subjectId: String): Flow<List<ChapterEntity>>
    @Query("SELECT COUNT(*) FROM chapters WHERE subjectId = :subjectId") suspend fun getChapterCountForSubject(subjectId: String): Int
    @Query("SELECT * FROM chapters WHERE id = :id") suspend fun getChapterById(id: String): ChapterEntity?
    @Query("SELECT * FROM chapters") fun getAllChapters(): Flow<List<ChapterEntity>>
    
    @Query("SELECT chapters.* FROM chapters INNER JOIN subjects ON chapters.subjectId = subjects.id WHERE subjects.isSelected = 1") 
    fun getChaptersOfSelectedSubjects(): Flow<List<ChapterEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insertAll(chapters: List<ChapterEntity>)
    @Query("UPDATE chapters SET isCompleted = :isCompleted WHERE id = :chapterId") suspend fun markChapterCompleted(chapterId: String, isCompleted: Boolean)
    
    @Query("SELECT COUNT(*) FROM chapters INNER JOIN subjects ON chapters.subjectId = subjects.id WHERE subjects.isSelected = 1 AND chapters.isCompleted = 1") 
    fun getCompletedChaptersCountOfSelected(): Flow<Int>
    
    @Query("SELECT COUNT(*) FROM chapters INNER JOIN subjects ON chapters.subjectId = subjects.id WHERE subjects.isSelected = 1") 
    fun getTotalChaptersCountOfSelected(): Flow<Int>

    @Query("SELECT COUNT(*) FROM chapters WHERE isCompleted = 1") fun getCompletedChaptersCount(): Flow<Int>
    @Query("SELECT COUNT(*) FROM chapters") fun getTotalChaptersCount(): Flow<Int>
}

@Dao interface QuestionDao {
    @Query("SELECT * FROM questions WHERE chapterId = :chapterId") fun getQuestionsByChapter(chapterId: String): Flow<List<QuestionEntity>>
    @Query("SELECT * FROM questions WHERE chapterId = :chapterId") suspend fun getQuestionsByChapterOnce(chapterId: String): List<QuestionEntity>
    @Query("SELECT * FROM questions") suspend fun getAllQuestionsOnce(): List<QuestionEntity>
    @Query("SELECT COUNT(*) FROM questions") suspend fun getQuestionCount(): Int
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insertAll(questions: List<QuestionEntity>)
    @Insert(onConflict = OnConflictStrategy.IGNORE) suspend fun insertAllIgnore(questions: List<QuestionEntity>)
}

@Dao interface QuizResultDao {
    @Query("SELECT * FROM quiz_results ORDER BY timestamp DESC") fun getAllQuizResults(): Flow<List<QuizResultEntity>>
    @Query("SELECT * FROM quiz_results ORDER BY timestamp DESC LIMIT :limit") fun getRecentQuizResults(limit: Int): Flow<List<QuizResultEntity>>
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insert(quizResult: QuizResultEntity)
}

@Dao interface DailyGoalDao {
    @Query("SELECT * FROM daily_goals WHERE date = :date") fun getDailyGoal(date: String): Flow<DailyGoalEntity?>
    @Query("SELECT * FROM daily_goals WHERE date = :date") suspend fun getDailyGoalOnce(date: String): DailyGoalEntity?
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insert(dailyGoal: DailyGoalEntity)
    @Query("UPDATE daily_goals SET completedChapters = :completed, isGoalMet = :isGoalMet WHERE date = :date") suspend fun updateProgress(date: String, completed: Int, isGoalMet: Boolean)
    @Query("UPDATE daily_goals SET targetChapters = :target, isGoalMet = (completedChapters >= :target) WHERE date = :date") suspend fun updateTarget(date: String, target: Int)
}
