package com.example.account

import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class GroupDetailsActivity : AppCompatActivity() {

    private lateinit var groupNameTextView: TextView
    private lateinit var adminNameTextView: TextView
    private lateinit var requestJoinButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_group_details)

        // Initialize UI elements
        val backButton = findViewById<ImageView>(R.id.backButton)
        backButton.setOnClickListener { onBackPressed() }

        groupNameTextView = findViewById(R.id.groupNameTextView)
        adminNameTextView = findViewById(R.id.adminNameTextView)
        requestJoinButton = findViewById(R.id.requestJoinButton)

        val groupId = intent.getStringExtra("groupId") // Retrieve group ID passed from previous activity

        // Fetch group details from Firestore
        val db = FirebaseFirestore.getInstance()
        val groupRef = db.collection("groups").document(groupId ?: "")

        groupRef.get()
            .addOnSuccessListener { document ->
                if (document != null) {
                    val groupName = document.getString("group") ?: ""
                    val adminId = document.getString("userId") ?: ""

                    groupNameTextView.text = groupName

                    // Fetch admin user details from Firestore
                    val usersRef = db.collection("users").document(adminId)
                    usersRef.get()
                        .addOnSuccessListener { userDoc ->
                            if (userDoc != null) {
                                val adminName = userDoc.getString("username") ?: ""
                                adminNameTextView.text = "Msimamizi: $adminName"
                            }
                        }
                }
            }

        // Handle join request button click
        requestJoinButton.setOnClickListener {
            // Request to join the group
            val userId = FirebaseAuth.getInstance().currentUser?.uid
            if (userId != null) {
                requestJoinGroup(userId, groupId)
            } else {
                Toast.makeText(this, "Please log in to request to join the group", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun requestJoinGroup(userId: String, groupId: String?) {
        val db = FirebaseFirestore.getInstance()
        val joinRequest = hashMapOf(
            "userId" to userId,
            "groupId" to groupId,
            "status" to "pending" // Initial status can be "pending"
        )

        db.collection("join_requests")
            .add(joinRequest)
            .addOnSuccessListener {
                Toast.makeText(this, "Join request sent successfully!", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Failed to send join request: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }
}

