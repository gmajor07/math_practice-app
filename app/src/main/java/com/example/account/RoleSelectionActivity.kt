package com.example.account

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.DocumentSnapshot


class RoleSelectionActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_role_selection)

        val adminButton = findViewById<Button>(R.id.adminButton)
        val userButton = findViewById<Button>(R.id.userButton)

        // Retrieve the userId from the intent extras
        val userId = intent.getStringExtra("userId")

        // Check if the user has completed their profile
        checkProfileCompletion(userId)

        adminButton.setOnClickListener {
            // Navigate to CompleteActivityAdmin and pass the userId
            val intent = Intent(this, CompleteActivityAdmin::class.java)
            intent.putExtra("userId", userId)
            startActivity(intent)
        }

        userButton.setOnClickListener {
            // Navigate to CompleteProfileUser and pass the userId
            val intent = Intent(this, CompleteProfileUser::class.java)
            intent.putExtra("userId", userId)
            startActivity(intent)
        }
    }

    private fun checkProfileCompletion(userId: String?) {
        if (userId == null) {
            return
        }

        val db = FirebaseFirestore.getInstance()
        val userDocument = db.collection("users").document(userId)

        userDocument.get()
            .addOnSuccessListener { document ->
                if (document != null && document.exists()) {
                    val firstName = document.getString("firstName")
                    val lastName = document.getString("lastName")
                    val username = document.getString("username")
                    val phone = document.getString("phone")
                    val nidaId = document.getString("nidaId")
                    val gender = document.getString("gender")
                    val groups = document.get("groups") as? List<*>

                    // Check if the profile is complete
                    if (firstName == null || lastName == null || username == null || phone == null ||
                        nidaId == null || gender == null || groups == null) {
                        // Redirect to RoleSelectionActivity if profile is incomplete
                        val intent = Intent(this, RoleSelectionActivity::class.java)
                        intent.putExtra("userId", userId)
                        startActivity(intent)
                        finish() // Close the current activity
                    } else {
                        // Navigate to appropriate activity based on role
                        navigateToAppropriateActivity(document)
                    }
                } else {
                    Toast.makeText(this, "Profile does not exist", Toast.LENGTH_SHORT).show()
                }
            }
            .addOnFailureListener { exception ->
                Toast.makeText(this, "Failed to fetch user profile: ${exception.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun navigateToAppropriateActivity(document: DocumentSnapshot) {
        val userRole = document.getString("role")
        when (userRole) {
            "Mwanachama" -> {
                val intent = Intent(this, HomePageActivity::class.java)
                startActivity(intent)
                finish()
            }
            "Msimamizi" -> {
                val intent = Intent(this, HomeAdminPageActivity::class.java)
                startActivity(intent)
                finish()
            }
            else -> {
                // Handle unknown role
                Toast.makeText(this, "Unknown user role", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
