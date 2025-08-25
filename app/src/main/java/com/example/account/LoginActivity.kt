package com.example.account

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.Space
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class LoginActivity : AppCompatActivity() {
    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        // Initialize FirebaseAuth instance
        auth = FirebaseAuth.getInstance()

        // Find and set up UI elements
        val emailField = findViewById<EditText>(R.id.email)
        val passwordField = findViewById<EditText>(R.id.password)
        val loginButton = findViewById<Button>(R.id.loginButton)
        val registerLink = findViewById<TextView>(R.id.registerLink)

        // Set up the register link click listener
        registerLink.setOnClickListener {
            // Navigate to RegistrationActivity
            val intent = Intent(this, MainActivity::class.java)
            startActivity(intent)
        }

        // Set up the login button click listener
        loginButton.setOnClickListener {
            val email = emailField.text.toString()
            val password = passwordField.text.toString()

            if (email.isNotEmpty() && password.isNotEmpty()) {
                signIn(email, password)
            } else {
                Toast.makeText(this, "Tafadhali jaza barua pepe yako na neno siri", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun signIn(email: String, password: String) {
        auth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener(this) { task ->
                if (task.isSuccessful) {
                    // Sign-in successful
                    val user = auth.currentUser
                    val db = FirebaseFirestore.getInstance()
                    val userDocRef = db.collection("users").document(user?.uid ?: "")

                    userDocRef.get()
                        .addOnSuccessListener { documentSnapshot ->
                            val userRole = documentSnapshot.getString("role")
                            val username = documentSnapshot.getString("username")
                            val group = documentSnapshot.getString("group")

                            // Store the user's role information in shared preferences
                            val sharedPreferences = getSharedPreferences("USER_DATA", MODE_PRIVATE)
                            val editor = sharedPreferences.edit()
                            editor.putString("USER_ROLE", userRole)
                            editor.apply()


                            // Check if the user profile is complete
                            if (username == null || group == null) {
                                // Safely get the current user
                                val user = FirebaseAuth.getInstance().currentUser

                                // Check if the user is not null
                                if (user != null) {
                                    val intent = Intent(this, RoleSelectionActivity::class.java)
                                    intent.putExtra("userId", user.uid)
                                    startActivity(intent)
                                    finish() // Optional: close the current activity
                                } else {
                                    // Handle the case where the user is null
                                    Toast.makeText(this, "com.example.account.User is not authenticated. Please log in again.", Toast.LENGTH_SHORT).show()
                                }
                            }
                            else {
                                // Navigate to different activities based on user role
                                when (userRole) {
                                    "Msimamizi" -> {
                                        val adminIntent = Intent(this, HomeAdminPageActivity::class.java)
                                        startActivity(adminIntent)
                                        finish() // Close LoginActivity
                                    }
                                    else -> {
                                        val userIntent = Intent(this, HomePageActivity::class.java)
                                        startActivity(userIntent)
                                        finish() // Close LoginActivity
                                    }
                                }
                            }
                        }
                        .addOnFailureListener { exception ->
                            // Handle failure to fetch user's role
                            Toast.makeText(this, "Failed to fetch user's role: $exception", Toast.LENGTH_SHORT).show()
                        }
                } else {
                    // Sign-in failed
                    Toast.makeText(this, "Imeshindwa kuingia. Tafadhali hakikisha emaili yako na neno siri ni sahihi.", Toast.LENGTH_SHORT).show()
                }
            }
    }
}
