package com.aksharadeep.tutor.data.repository

import com.aksharadeep.tutor.data.local.dao.QuestionDao
import com.aksharadeep.tutor.data.local.entity.QuestionEntity
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FirestoreSync @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val questionDao: QuestionDao,
    private val preferencesRepository: PreferencesRepository
) {
    companion object {
        private const val COLLECTION_QUESTIONS = "questions"
        private const val ONE_DAY_MS = 24 * 60 * 60 * 1000L
    }

    suspend fun syncIfNeeded() {
        try {
            val lastSync = preferencesRepository.lastSyncMs.first()
            if (System.currentTimeMillis() - lastSync < ONE_DAY_MS) return

            val snapshot = firestore.collection(COLLECTION_QUESTIONS).get().await()

            if (snapshot.isEmpty) {
                // Firestore has no questions yet — seed it from the local Room data
                seedFirestore()
            } else {
                // Pull Firestore questions into Room (IGNORE keeps existing user progress)
                val entities = snapshot.documents.mapNotNull { doc ->
                    try {
                        QuestionEntity(
                            id = doc.id,
                            chapterId = doc.getString("chapterId") ?: return@mapNotNull null,
                            question  = doc.getString("question")  ?: return@mapNotNull null,
                            optionA   = doc.getString("optionA")   ?: return@mapNotNull null,
                            optionB   = doc.getString("optionB")   ?: return@mapNotNull null,
                            optionC   = doc.getString("optionC")   ?: return@mapNotNull null,
                            optionD   = doc.getString("optionD")   ?: return@mapNotNull null,
                            correctAnswer = doc.getString("correctAnswer") ?: return@mapNotNull null,
                            explanation   = doc.getString("explanation")   ?: ""
                        )
                    } catch (e: Exception) { null }
                }
                if (entities.isNotEmpty()) questionDao.insertAllIgnore(entities)
            }

            preferencesRepository.setLastSyncMs(System.currentTimeMillis())
        } catch (e: Exception) {
            // Network unavailable or Firebase not yet configured — app works fully offline
        }
    }

    // Uploads all local questions to Firestore so all new users get them on sync
    private suspend fun seedFirestore() {
        val allQuestions = questionDao.getAllQuestionsOnce()
        if (allQuestions.isEmpty()) return

        // Firestore batch limit is 500 documents
        allQuestions.chunked(400).forEach { chunk ->
            val batch = firestore.batch()
            chunk.forEach { q ->
                val ref = firestore.collection(COLLECTION_QUESTIONS).document(q.id)
                batch.set(ref, mapOf(
                    "chapterId"     to q.chapterId,
                    "question"      to q.question,
                    "optionA"       to q.optionA,
                    "optionB"       to q.optionB,
                    "optionC"       to q.optionC,
                    "optionD"       to q.optionD,
                    "correctAnswer" to q.correctAnswer,
                    "explanation"   to q.explanation
                ))
            }
            batch.commit().await()
        }
    }
}
