package com.example.account

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.firestore.FirebaseFirestore

class NewUserDetailsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_new_user_details)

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

        textViewUserName.text = "${user?.username}"
        textViewFirstName.text = getString(R.string.firstname, user?.firstName?.replaceFirstChar { it.uppercase() })
        textViewLastName.text = "Jina la Mwisho: ${user?.lastName?.replaceFirstChar { it.uppercase() }}"
        textViewGender.text = "Jinsia: ${user?.gender}"
        textViewNidaId.text = "NIDA ID: ${user?.nidaId}"
        textViewPhone.text = "Simu: ${user?.phone}"
        textViewRole.text = "Wajibu: ${user?.role}"


        // Find the approve and disapprove buttons
        val approveButton = findViewById<Button>(R.id.buttonApprove)
        val disapproveButton = findViewById<Button>(R.id.buttonDisapprove)

        // Set click listeners for the buttons
        approveButton.setOnClickListener {
            updateUserStatus(user?.id, 1) // Approve user
            // Navigate to the MemberActivity
            startActivity(Intent(this, MemberActivity::class.java))
            // Close the current activity
            finish()

        }

        disapproveButton.setOnClickListener {
            updateUserStatus(user?.id, 2) // Disapprove user
            // Navigate to the MemberActivity
            startActivity(Intent(this, MemberActivity::class.java))
            // Close the current activity
            finish()

        }
    }
    private fun updateUserStatus(userId: String?, status: Int) {
        // Update user status in the database
        val db = FirebaseFirestore.getInstance()
        val userRef = db.collection("users").document(userId ?: "")

        userRef.update("status", status)
            .addOnSuccessListener {
                // Show a success message to the user
                Toast.makeText(this, "Status yako imebadilishwa kikamilifu", Toast.LENGTH_SHORT).show()
                // You can also navigate back to the previous activity if needed
            }
            .addOnFailureListener { e ->
                // Show an error message to the user
                Toast.makeText(this, "Imeshindwa kubadilisha status yako: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }
}
