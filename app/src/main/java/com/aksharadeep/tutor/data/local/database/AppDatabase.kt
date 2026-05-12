package com.aksharadeep.tutor.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.aksharadeep.tutor.data.local.dao.*
import com.aksharadeep.tutor.data.local.entity.*

@Database(
    entities = [
        SubjectEntity::class,
        ChapterEntity::class,
        QuestionEntity::class,
        QuizResultEntity::class,
        DailyGoalEntity::class
    ],
    version = 6,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun subjectDao(): SubjectDao
    abstract fun chapterDao(): ChapterDao
    abstract fun questionDao(): QuestionDao
    abstract fun quizResultDao(): QuizResultDao
    abstract fun dailyGoalDao(): DailyGoalDao
}

// Safe migration: adds 3 new subjects + 9 new chapters. No data is lost.
val MIGRATION_5_6 = object : Migration(5, 6) {
    override fun migrate(db: SupportSQLiteDatabase) {
        // Enable Social Studies, CS, and GK subjects
        db.execSQL("INSERT OR IGNORE INTO subjects (id,name,iconName,isSelected) VALUES ('6','Social Studies','social_icon',1)")
        db.execSQL("INSERT OR IGNORE INTO subjects (id,name,iconName,isSelected) VALUES ('7','Computer Science','cs_icon',1)")
        db.execSQL("INSERT OR IGNORE INTO subjects (id,name,iconName,isSelected) VALUES ('8','General Knowledge','gk_icon',1)")
        db.execSQL("UPDATE subjects SET isSelected=1 WHERE id IN ('6','7','8')")

        // Social Studies chapters
        db.execSQL("INSERT OR IGNORE INTO chapters (id,subjectId,name,contentUrl,summary,isCompleted) VALUES ('c15','6','Democracy and Government',NULL,NULL,0)")
        db.execSQL("INSERT OR IGNORE INTO chapters (id,subjectId,name,contentUrl,summary,isCompleted) VALUES ('c16','6','Indian Constitution',NULL,NULL,0)")
        db.execSQL("INSERT OR IGNORE INTO chapters (id,subjectId,name,contentUrl,summary,isCompleted) VALUES ('c17','6','Poverty and Development',NULL,NULL,0)")

        // Computer Science chapters
        db.execSQL("INSERT OR IGNORE INTO chapters (id,subjectId,name,contentUrl,summary,isCompleted) VALUES ('c18','7','Introduction to Computers',NULL,NULL,0)")
        db.execSQL("INSERT OR IGNORE INTO chapters (id,subjectId,name,contentUrl,summary,isCompleted) VALUES ('c19','7','Programming Basics',NULL,NULL,0)")
        db.execSQL("INSERT OR IGNORE INTO chapters (id,subjectId,name,contentUrl,summary,isCompleted) VALUES ('c20','7','Internet and Networks',NULL,NULL,0)")

        // General Knowledge chapters
        db.execSQL("INSERT OR IGNORE INTO chapters (id,subjectId,name,contentUrl,summary,isCompleted) VALUES ('c21','8','Indian History',NULL,NULL,0)")
        db.execSQL("INSERT OR IGNORE INTO chapters (id,subjectId,name,contentUrl,summary,isCompleted) VALUES ('c22','8','Geography of India',NULL,NULL,0)")
        db.execSQL("INSERT OR IGNORE INTO chapters (id,subjectId,name,contentUrl,summary,isCompleted) VALUES ('c23','8','Science and Technology',NULL,NULL,0)")
    }
}
