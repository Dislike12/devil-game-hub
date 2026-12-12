package com.devilgamehub.util

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.Log
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.AuthResult
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

class GoogleAuthManager private constructor(context: Context) {
    private val appContext = context.applicationContext
    private val firebaseAuth: FirebaseAuth = FirebaseAuth.getInstance()
    private var preparedCredentialManager: CredentialManager? = null

    // Web Client ID from app/google-services.json
    val webClientId = "553954180567-fbr4258vibnohuc087ipu66o9l0e82fh.apps.googleusercontent.com"

    // Pre-warmed Google ID Option & Request for instant launcher response
    private val googleIdOption by lazy {
        GetGoogleIdOption.Builder()
            .setFilterByAuthorizedAccounts(false)
            .setServerClientId(webClientId)
            .setAutoSelectEnabled(false)
            .build()
    }

    private val credentialRequest by lazy {
        GetCredentialRequest.Builder()
            .addCredentialOption(googleIdOption)
            .build()
    }

    fun prepare(context: Context) {
        val activity = findActivity(context) ?: context
        if (preparedCredentialManager == null) {
            preparedCredentialManager = CredentialManager.create(activity)
        }
    }

    private fun findActivity(context: Context): Activity? {
        var currentContext = context
        while (currentContext is ContextWrapper) {
            if (currentContext is Activity) return currentContext
            currentContext = currentContext.baseContext
        }
        return null
    }

    suspend fun signInWithGoogle(context: Context): Result<AuthResult> {
        val activity = findActivity(context) ?: context
        val manager = preparedCredentialManager ?: CredentialManager.create(activity).also {
            preparedCredentialManager = it
        }

        return withContext(Dispatchers.Main) {
            try {
                // 1. Launch system Google Account Chooser immediately on Activity window (<1s)
                val response = manager.getCredential(
                    context = activity,
                    request = credentialRequest
                )

                val credential = response.credential
                val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)

                withContext(Dispatchers.IO) {
                    signInWithFirebaseIdToken(googleIdTokenCredential.idToken)
                }
            } catch (e: GetCredentialCancellationException) {
                Log.d("GoogleAuthManager", "User canceled Google Sign-In request")
                Result.failure<AuthResult>(Exception("Google Sign-In canceled by user."))
            } catch (e: Exception) {
                Log.w("GoogleAuthManager", "CredentialManager failed, attempting GoogleSignIn fallback", e)
                signInWithLegacyGoogleOptions(activity)
            }
        }
    }

    private suspend fun signInWithLegacyGoogleOptions(context: Context): Result<AuthResult> {
        return withContext(Dispatchers.IO) {
            try {
                val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                    .requestIdToken(webClientId)
                    .requestEmail()
                    .build()

                val lastAccount = GoogleSignIn.getLastSignedInAccount(context)

                if (lastAccount?.idToken != null) {
                    signInWithFirebaseIdToken(lastAccount.idToken!!)
                } else {
                    Result.failure<AuthResult>(Exception("Please complete Google Sign-In."))
                }
            } catch (e: Exception) {
                Result.failure<AuthResult>(e)
            }
        }
    }

    suspend fun signInWithFirebaseIdToken(idToken: String): Result<AuthResult> {
        return try {
            val firebaseCredential = GoogleAuthProvider.getCredential(idToken, null)
            val authResult = firebaseAuth.signInWithCredential(firebaseCredential).await()
            Log.d("GoogleAuthManager", "Firebase Auth successful for user: ${authResult.user?.displayName} (${authResult.user?.email})")
            Result.success(authResult)
        } catch (e: Exception) {
            Log.e("GoogleAuthManager", "Firebase signInWithCredential failed", e)
            Result.failure<AuthResult>(e)
        }
    }

    fun signOut() {
        try {
            firebaseAuth.signOut()
        } catch (e: Exception) {
            Log.w("GoogleAuthManager", "Error during sign out", e)
        }
    }

    companion object {
        @Volatile
        private var INSTANCE: GoogleAuthManager? = null

        fun getInstance(context: Context): GoogleAuthManager {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: GoogleAuthManager(context.applicationContext).also { INSTANCE = it }
            }
        }
    }
}
