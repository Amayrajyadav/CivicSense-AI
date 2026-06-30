package com.example.auth

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class AuthRepository(private val context: Context) {
    private var firebaseAuth: FirebaseAuth? = null
    private val sharedPrefs: SharedPreferences = context.getSharedPreferences("civic_sense_auth_prefs", Context.MODE_PRIVATE)

    private val _isFirebaseActive = MutableStateFlow(false)
    val isFirebaseActive: StateFlow<Boolean> = _isFirebaseActive

    private val _currentUserEmail = MutableStateFlow<String?>(null)
    val currentUserEmail: StateFlow<String?> = _currentUserEmail

    init {
        try {
            // Try to initialize Firebase safely
            val apps = FirebaseApp.getApps(context)
            if (apps.isEmpty()) {
                FirebaseApp.initializeApp(context)
            }
            firebaseAuth = FirebaseAuth.getInstance()
            _isFirebaseActive.value = firebaseAuth != null
            Log.d("AuthRepository", "Firebase Auth successfully initialized.")
        } catch (e: Exception) {
            Log.w("AuthRepository", "Firebase Auth initialization skipped/failed (possibly missing google-services.json). Using Demo Mode.", e)
            _isFirebaseActive.value = false
        }

        // Initialize session state
        syncSessionState()
    }

    private fun syncSessionState() {
        val auth = firebaseAuth
        if (_isFirebaseActive.value && auth != null) {
            _currentUserEmail.value = auth.currentUser?.email
        } else {
            // Demo mode: read from SharedPreferences
            _currentUserEmail.value = sharedPrefs.getString("demo_user_email", null)
        }
    }

    fun isLoggedIn(): Boolean {
        syncSessionState()
        return _currentUserEmail.value != null
    }

    fun loginWithEmail(
        email: String,
        password: CharSequence,
        onSuccess: () -> Unit,
        onFailure: (String) -> Unit
    ) {
        val auth = firebaseAuth
        if (_isFirebaseActive.value && auth != null) {
            auth.signInWithEmailAndPassword(email, password.toString())
                .addOnSuccessListener {
                    syncSessionState()
                    onSuccess()
                }
                .addOnFailureListener { exception ->
                    onFailure(exception.localizedMessage ?: "Sign in failed")
                }
        } else {
            // Demo Mode
            if (email.contains("@") && password.length >= 6) {
                sharedPrefs.edit().putString("demo_user_email", email).apply()
                syncSessionState()
                onSuccess()
            } else if (!email.contains("@")) {
                onFailure("Invalid email address format.")
            } else {
                onFailure("Password must be at least 6 characters.")
            }
        }
    }

    fun signUpWithEmail(
        email: String,
        password: CharSequence,
        onSuccess: () -> Unit,
        onFailure: (String) -> Unit
    ) {
        val auth = firebaseAuth
        if (_isFirebaseActive.value && auth != null) {
            auth.createUserWithEmailAndPassword(email, password.toString())
                .addOnSuccessListener {
                    syncSessionState()
                    onSuccess()
                }
                .addOnFailureListener { exception ->
                    onFailure(exception.localizedMessage ?: "Sign up failed")
                }
        } else {
            // Demo Mode
            if (email.contains("@") && password.length >= 6) {
                sharedPrefs.edit().putString("demo_user_email", email).apply()
                syncSessionState()
                onSuccess()
            } else if (!email.contains("@")) {
                onFailure("Invalid email address format.")
            } else {
                onFailure("Password must be at least 6 characters.")
            }
        }
    }

    fun loginWithGoogle(
        idToken: String,
        onSuccess: () -> Unit,
        onFailure: (String) -> Unit
    ) {
        val auth = firebaseAuth
        if (_isFirebaseActive.value && auth != null) {
            val credential = com.google.firebase.auth.GoogleAuthProvider.getCredential(idToken, null)
            auth.signInWithCredential(credential)
                .addOnSuccessListener {
                    syncSessionState()
                    onSuccess()
                }
                .addOnFailureListener { exception ->
                    onFailure(exception.localizedMessage ?: "Google sign in failed")
                }
        } else {
            // Demo Mode
            sharedPrefs.edit().putString("demo_user_email", "google.user@example.com").apply()
            syncSessionState()
            onSuccess()
        }
    }

    fun signOut(onSuccess: () -> Unit) {
        val auth = firebaseAuth
        if (_isFirebaseActive.value && auth != null) {
            auth.signOut()
        }
        sharedPrefs.edit().remove("demo_user_email").apply()
        syncSessionState()
        onSuccess()
    }
}
