package com.aksharadeep.tutor.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeout
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepository @Inject constructor() {
    private val auth = FirebaseAuth.getInstance()

    val currentUser: FirebaseUser? get() = auth.currentUser
    val isLoggedIn: Boolean get() = currentUser != null
    val isAnonymous: Boolean get() = currentUser?.isAnonymous == true
    val userName: String get() = currentUser?.displayName ?: "Student"
    val userEmail: String get() = currentUser?.email ?: ""
    val userPhotoUrl: String get() = currentUser?.photoUrl?.toString() ?: ""

    suspend fun signInWithGoogle(idToken: String): Result<FirebaseUser> = runCatching {
        withTimeout(15_000) {
            val credential = GoogleAuthProvider.getCredential(idToken, null)
            auth.signInWithCredential(credential).await().user!!
        }
    }

    suspend fun signInAnonymously(): Result<FirebaseUser> = runCatching {
        withTimeout(10_000) {
            auth.signInAnonymously().await().user!!
        }
    }

    fun signOut() = auth.signOut()
}
