package com.example.account

import android.content.ContentValues.TAG
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.ktx.auth
import com.google.firebase.ktx.Firebase


class Register : AppCompatActivity() {
    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        auth = Firebase.auth

        val emailField = findViewById<EditText>(R.id.email)
        val passwordField = findViewById<EditText>(R.id.password)

        val registerButton = findViewById<Button>(R.id.registerButton)

        registerButton.setOnClickListener {
            val email = emailField.text.toString()
            val password = passwordField.text.toString()

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Emaili na neno siri haviweki kuachwa wazi", Toast.LENGTH_SHORT).show()
            } else {
                // Inside the registerButton.setOnClickListener block
                auth.createUserWithEmailAndPassword(email, password)
                    .addOnCompleteListener(this) { task ->
                        if (task.isSuccessful) {
                            // Registration is successful, display a success message
                            Toast.makeText(this, "Ahsante Usajili wako umekamilika!", Toast.LENGTH_SHORT).show()

                            // Navigate to login activity
                            navigateToLogin()
                        } else {
                            // If sign in fails, display a message to the user.
                            Log.w(TAG, "createUserWithEmail:failure", task.exception)
                            val exceptionMessage = task.exception?.message

                            // Check if the exception message indicates email already in use
                            if (exceptionMessage?.contains("Barua Pepe hii tayari ipo") == true) {
                                Toast.makeText(this, "Barua Pepe hii tayari ipo. Tafadhali tumia Barua Pepe nyingine.", Toast.LENGTH_SHORT).show()
                            } else {
                                Toast.makeText(this, "Usajili umeshidikana. Tafadhali jaribu tena.", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
            }
        }

        // Set up click listener for the login link
        val loginLink = findViewById<TextView>(R.id.tvLoginLink)
        loginLink.setOnClickListener {
            navigateToLogin()
        }
    }

    // Function to navigate to the login activity
    private fun navigateToLogin() {
        val intent = Intent(this, LoginActivity::class.java)
        startActivity(intent)
    }
}
