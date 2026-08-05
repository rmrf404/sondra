package com.example.sondra.domain.repository

import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.flow.Flow

class AccountLinkingRequiredException(val email: String, val googleIdToken: String)
    : Exception("Account exists with different credential")

interface AuthRepository {
    val currentUser: Flow<FirebaseUser?>
    fun getCurrentUser(): FirebaseUser?
    suspend fun signInWithEmail(email: String, password: String): Result<FirebaseUser>
    suspend fun signUpWithEmail(email: String, password: String): Result<FirebaseUser>
    suspend fun signInWithGoogle(idToken: String): Result<FirebaseUser>
    suspend fun signOut()
    suspend fun deleteAccount(): Result<Unit>
    suspend fun linkGoogleToExistingAccount(email: String, password: String, googleIdToken: String): Result<FirebaseUser>
    suspend fun sendPasswordResetEmail(email: String): Result<Unit>
}
