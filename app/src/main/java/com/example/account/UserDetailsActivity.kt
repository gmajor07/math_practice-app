package com.example.account

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.firestore.FirebaseFirestore

class UserDetailsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_user_details)


        // Initialize UI elements
        val backButton = findViewById<ImageView>(R.id.backButton)
        backButton.setOnClickListener { onBackPressed() }

        // Retrieve user object from intent extras
        val user = intent.getParcelableExtra<User>("USER_EXTRA")

        // Display user details in TextViews
        val textViewUserName = findViewById<TextView>(R.id.textViewUserName)
        val textViewFirstName = findViewById<TextView>(R.id.textViewFirstName)
        val textViewLastName = findViewById<TextView>(R.id.textViewLastName)
        val textViewGender = findViewById<TextView>(R.id.textViewGender)
        val textViewNidaId = findViewById<TextView>(R.id.textViewNidaId)
        val textViewPhone = findViewById<TextView>(R.id.textViewPhone)
        val textViewRole = findViewById<TextView>(R.id.textViewRole)

        user?.let {
            textViewUserName.text = getString(R.string.user_names, it.username)
            textViewFirstName.text = getString(R.string.first_names, it.firstName.replaceFirstChar { char -> char.uppercase() })
            textViewLastName.text = getString(R.string.last_names, it.lastName.replaceFirstChar { char -> char.uppercase() })
            textViewGender.text = getString(R.string.genders, it.gender)
            textViewNidaId.text = getString(R.string.nida_ids, it.nidaId)
            textViewPhone.text = getString(R.string.phones, it.phone)
            textViewRole.text = getString(R.string.roles, it.role)
        }

        // Find the approve and disapprove buttons
        val buttonRelease = findViewById<Button>(R.id.buttonRelease)
        val disapproveButton = findViewById<Button>(R.id.buttonDisapprove)

        // Set click listener for the disapprove button
        disapproveButton.setOnClickListener {
            updateUserStatus(user?.id, 2) // Disapprove user
            startActivity(Intent(this, MemberActivity::class.java))
            finish()
        }

        // Set click listener for the release button
        buttonRelease.setOnClickListener {
            user?.let {
                releaseCashForUser(it)
            }
        }
    }
    private fun releaseCashForUser(user: User) {
        val db = FirebaseFirestore.getInstance()

        // Fetch the number of participants
        val participantsRef = db.collection("users")
            .whereEqualTo("status", 1)
            .whereEqualTo("group", user.group)

        participantsRef.get()
            .addOnSuccessListener { querySnapshot ->
                val numberOfParticipants = querySnapshot.size()
                Log.d("UserDetailsActivity", "Number of participants: $numberOfParticipants")

                // Fetch active Mchezo document
                val activeMchezoRef = db.collection("mchezoCollection")
                    .whereEqualTo("group", user.group)
                    .whereEqualTo("status", "started")

                activeMchezoRef.get()
                    .addOnSuccessListener { querySnapshot ->
                        if (querySnapshot.documents.isNotEmpty()) {
                            val currentMchezo = querySnapshot.documents.first()
                            val amountPerMember = currentMchezo.getLong("amount") ?: 0
                            val totalAmount = amountPerMember * numberOfParticipants

                            Log.d("UserDetailsActivity", "Active Mchezo found: ${currentMchezo.id}, Amount per member: $amountPerMember, Total: $totalAmount")

                            // Update cash status for the current user with the total amount
                            updateUserCashStatus(user.id, totalAmount, true) // Set received status to true
                        } else {
                            // Handle case where no active Mchezo documents are found
                            Log.d("UserDetailsActivity", "No active Mchezo data found")
                            Toast.makeText(this, "No active Mchezo data found", Toast.LENGTH_SHORT).show()
                        }
                    }
                    .addOnFailureListener { e ->
                        // Handle failure to retrieve Mchezo documents
                        Log.e("UserDetailsActivity", "Failed to retrieve Mchezo data: ${e.message}", e)
                        Toast.makeText(this, "Failed to retrieve Mchezo data: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
            }
            .addOnFailureListener { e ->
                // Handle failure to retrieve participants
                Log.e("UserDetailsActivity", "Failed to retrieve participants: ${e.message}", e)
                Toast.makeText(this, "Failed to retrieve participants: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun updateUserCashStatus(userId: String?, cashStatus: Long, hasReceived: Boolean) {
        if (userId.isNullOrEmpty()) {
            Toast.makeText(this, "Invalid user ID", Toast.LENGTH_SHORT).show()
            return
        }

        val db = FirebaseFirestore.getInstance()
        val userRef = db.collection("users").document(userId)

        // Update both cashStatus and receivedStatus
        userRef.update("cashStatus", cashStatus, "receivedStatus", hasReceived)
            .addOnSuccessListener {
                // Provide specific success feedback
                Toast.makeText(this, "Mwanachama amepokea $cashStatus asante", Toast.LENGTH_SHORT).show()
                // Navigate to the MemberActivity
                startActivity(Intent(this, MemberActivity::class.java))
                finish()
            }
            .addOnFailureListener { e ->
                // Provide specific error feedback
                Toast.makeText(this, "Failed to update cash status: ${e.message}", Toast.LENGTH_SHORT).show()
                Log.e("UserDetailsActivity", "Error updating cash status: ${e.message}", e)
            }
    }

    private fun updateUserStatus(userId: String?, status: Int) {
        if (userId.isNullOrEmpty()) {
            Toast.makeText(this, "Invalid user ID", Toast.LENGTH_SHORT).show()
            return
        }

        val db = FirebaseFirestore.getInstance()
        val userRef = db.collection("users").document(userId)

        userRef.update("status", status)
            .addOnSuccessListener {
                // Provide specific success feedback
                Toast.makeText(this, "User status updated successfully", Toast.LENGTH_SHORT).show()
                // Navigate to the MemberActivity
                startActivity(Intent(this, MemberActivity::class.java))
                finish()
            }
            .addOnFailureListener { e ->
                // Provide specific error feedback
                Toast.makeText(this, "Failed to update user status: ${e.message}", Toast.LENGTH_SHORT).show()
                Log.e("UserDetailsActivity", "Error updating user status: ${e.message}", e)
            }
    }
}
