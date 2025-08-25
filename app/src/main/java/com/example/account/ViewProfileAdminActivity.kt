package com.example.account

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

    class ViewProfileAdminActivity : AppCompatActivity() {



        override fun onCreate(savedInstanceState: Bundle?) {


            super.onCreate(savedInstanceState)
            setContentView(R.layout.activity_view_profile_admin)



            // Get the user ID from the intent extras
            val userId = intent.getStringExtra("userId")

            // Fetch the user's profile from Firestore
            val db = FirebaseFirestore.getInstance()
            val userDocument = db.collection("users").document(userId!!)

            userDocument.get()
                .addOnSuccessListener { document ->
                    if (document != null && document.exists()) {
                        // The document was found, handle the document snapshot...

                        // Access the individual profile fields
                        val firstName = document.getString("firstName")
                        val lastName = document.getString("lastName")
                        val nidaId = document.getString("nidaId")
                        val phone = document.getString("phone")
                        val username = document.getString("username")
                        val group = document.getString("group")

                        // Display the profile details
                        val profileDetails = "First Name: $firstName\n" +
                                "Last Name: $lastName\n" +
                                "NIDA ID: $nidaId\n" +
                                "Phone: $phone\n" +
                                "Group: $group\n" +
                                "Username: $username"

                        val profileTextView = findViewById<TextView>(R.id.profileTextView)
                        profileTextView.text = profileDetails
                    } else {
                        // No such document, handle the error...
                        Toast.makeText(this, "com.example.account.User profile not found.", Toast.LENGTH_SHORT).show()
                    }
                }
                .addOnFailureListener {
                    // Handle failure here (e.g., show an error message)
                    Toast.makeText(this, "Failed to fetch user profile.", Toast.LENGTH_SHORT).show()
                }


            // Fetch and display the user's email from Firebase Authentication
            val auth = FirebaseAuth.getInstance()
            val user = auth.currentUser
            val email = user?.email

            val emailTextView = findViewById<TextView>(R.id.emailTextView)
            emailTextView.text = "Email: $email"

            // Find the "Edit Profile" Button in your layout
            val editProfileButton = findViewById<Button>(R.id.editProfileButton)

            editProfileButton.setOnClickListener {
                // Show the edit profile dialog
                val dialog = EditProfileDialogFragment()

                // Pass the user ID to the EditProfileDialogFragment
                dialog.arguments = Bundle().apply {
                    putString("userId", userId)
                }

                dialog.show(supportFragmentManager, "EditProfileDialogFragmentAdmin")
            }

            val deactivateButton = findViewById<Button>(R.id.deactivateAccountButton)
            deactivateButton.setOnClickListener {
                // Show confirmation dialog or directly proceed to deactivation
                showDeactivationConfirmationDialog()
            }

        }

        // Function to show confirmation dialog
        private fun showDeactivationConfirmationDialog() {
            AlertDialog.Builder(this)
                .setTitle("Deactivate Account")
                .setMessage("Are you sure you want to deactivate your account?")
                .setPositiveButton("Yes") { _, _ ->
                    deactivateAccount()
                }
                .setNegativeButton("No", null)
                .show()
        }

        // Function to deactivate the account
        private fun deactivateAccount() {
            val userId = intent.getStringExtra("userId")
            if (userId == null) {
                Toast.makeText(this, "com.example.account.User ID is not available.", Toast.LENGTH_SHORT).show()
                return
            }

            // Inside deactivateAccount() method
            FirebaseAuth.getInstance().signOut()
            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)
            finish() // Close the current activity

            val db = FirebaseFirestore.getInstance()
            db.collection("users").document(userId)
                .delete()
                .addOnSuccessListener {
                    Toast.makeText(this, "Account deactivated successfully.", Toast.LENGTH_SHORT).show()
                    // Log out and redirect
                    FirebaseAuth.getInstance().signOut()
                    val intent = Intent(this, LoginActivity::class.java)
                    startActivity(intent)
                    finish() // Close the current activity
                }
                .addOnFailureListener {
                    Toast.makeText(this, "Failed to deactivate account. Please try again.", Toast.LENGTH_SHORT).show()
                }
        }
    }


