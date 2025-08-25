package com.example.account

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore

class NewRequestDetails : AppCompatActivity() {

    private lateinit var currentGroupId: String // Variable to hold the current group ID

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_new_request_details)

        // Initialize UI elements
        val backButton = findViewById<ImageView>(R.id.backButton)
        backButton.setOnClickListener { onBackPressed() }

        // Retrieve user object and group ID from intent extras
        val user = intent.getParcelableExtra<User>("USER_EXTRA")
        currentGroupId = intent.getStringExtra("GROUP_ID") ?: ""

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
            textViewFirstName.text =
                getString(R.string.firstname, it.firstName.replaceFirstChar { it.uppercase() })
            textViewLastName.text =
                getString(R.string.last_names, it.lastName.replaceFirstChar { it.uppercase() })
            textViewGender.text =
                getString(R.string.genders, it.gender.replaceFirstChar { it.uppercase() })
            textViewNidaId.text = getString(R.string.nida_ids, it.nidaId)
            textViewPhone.text = getString(R.string.phones, it.phone)
            textViewRole.text = getString(R.string.roles, it.role)
        } ?: run {
            Toast.makeText(this, "Failed to load user details", Toast.LENGTH_SHORT).show()
        }

        // Find the approve and disapprove buttons
        val approveButton = findViewById<Button>(R.id.buttonApprove)
        val disapproveButton = findViewById<Button>(R.id.buttonDisapprove)

        // Set click listeners for the buttons
        approveButton.setOnClickListener {
            updateJoinRequestStatus(user?.id, "approved") // Approve the join request
        }

        disapproveButton.setOnClickListener {
            updateJoinRequestStatus(user?.id, "disapproved") // Disapprove the join request
        }
    }

    private fun approveJoinRequest(userId: String, groupId: String) {
        val db = FirebaseFirestore.getInstance()
        val userRef = db.collection("users").document(userId)

        userRef.update("groups", FieldValue.arrayUnion(groupId))
            .addOnSuccessListener {
                Log.d("ApproveJoinRequest", "User's groups updated successfully.")
            }
            .addOnFailureListener { exception ->
                Log.d("ApproveJoinRequest", "Error updating user's groups: $exception")
            }
    }

    private fun updateJoinRequestStatus(userId: String?, status: String) {
        if (userId == null) {
            Toast.makeText(this, "Invalid user ID", Toast.LENGTH_SHORT).show()
            return
        }

        val db = FirebaseFirestore.getInstance()
        val joinRequestsRef = db.collection("join_requests")

        // Find the join request for this user and group and update its status
        joinRequestsRef
            .whereEqualTo("userId", userId)
            .whereEqualTo("groupId", currentGroupId)
            .get()
            .addOnSuccessListener { documents ->
                if (documents.isEmpty) {
                    Log.d("NewRequestDetails", "No matching join request found for userId: $userId and groupId: $currentGroupId")
                    Toast.makeText(this, "No matching join request found", Toast.LENGTH_SHORT).show()
                } else {
                    for (document in documents) {
                        Log.d("NewRequestDetails", "Join request found: ${document.id}")
                        joinRequestsRef.document(document.id)
                            .update("status", status)
                            .addOnSuccessListener {
                                Toast.makeText(this, "Join request $status successfully", Toast.LENGTH_SHORT).show()

                                if (status == "approved") {
                                    // Approve the user and add them to the group
                                    approveJoinRequest(userId, currentGroupId)
                                }

                                // Navigate back to the member activity after status update
                                startActivity(Intent(this, MemberActivity::class.java).apply {
                                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                                })
                                finish()
                            }
                            .addOnFailureListener { e ->
                                Toast.makeText(this, "Failed to update join request: ${e.message}", Toast.LENGTH_SHORT).show()
                            }
                    }
                }
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Failed to retrieve join request: ${e.message}", Toast.LENGTH_SHORT).show()
                Log.d("NewRequestDetails", "Error fetching join requests: $e")
            }
    }


}
