package com.example.account

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.ImageView
import android.widget.ListView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class NewMemberActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_new_member)

        // Initialize UI elements
        val backButton = findViewById<ImageView>(R.id.backButton)
        backButton.setOnClickListener { onBackPressed() }
        // Call the function to retrieve the current user's group
        retrieveCurrentUserGroup()
    }

    private fun retrieveCurrentUserGroup() {
        val auth = FirebaseAuth.getInstance()
        val currentUser = auth.currentUser

        val db = FirebaseFirestore.getInstance()
        val userRef = db.collection("users").document(currentUser!!.uid)

        userRef.get()
            .addOnSuccessListener { document ->
                if (document != null) {
                    val groups = document.get("groups") as? List<String> // Changed to fetch groups array
                    if (!groups.isNullOrEmpty()) {
                        // Retrieve users based on the first group (or modify as needed)
                        retrieveUsersByGroup(groups[0])
                    } else {
                        Log.d("MemberActivity", "User's groups are empty.")
                    }
                } else {
                    Log.d("MemberActivity", "No such document")
                }
            }
            .addOnFailureListener { exception ->
                Log.d("MemberActivity", "Error getting documents: $exception")
            }
    }
    private fun retrieveUsersByGroup(currentGroup: String) {
        val db = FirebaseFirestore.getInstance()
        val usersRef = db.collection("users")

        // Retrieve users with status 0 and exclude the current user
        usersRef.whereArrayContains("groups", currentGroup) // Changed to query groups array
            .whereEqualTo("status", 0)
            .get()
            .addOnSuccessListener { documents ->
                val userList = mutableListOf<User>()
                val currentUser = FirebaseAuth.getInstance().currentUser
                for (document in documents) {
                    val user = document.toObject(User::class.java)
                    // Exclude the current user
                    if (user.id != currentUser?.uid) {
                        userList.add(user)
                    }
                }
                // Pass the group name and filtered user list to the displayUserList function
                displayUserList(currentGroup, userList)
            }
            .addOnFailureListener { exception ->
                Log.d("NewMemberActivity", "Error getting documents: $exception")
            }
    }

    private fun displayUserList(groupName: String, users: List<User>) {
        // Set the group name as the heading above the list of users
        val groupHeadingTextView = findViewById<TextView>(R.id.groupHeadingTextView)
        val capitalizedGroupName = groupName.replaceFirstChar { it.uppercase() }
        groupHeadingTextView.text = "$capitalizedGroupName"

        // Display the users in the ListView
        val listViewUsers = findViewById<ListView>(R.id.listViewUsers)
        val adapter = NewUserListAdapter(this, users)
        listViewUsers.adapter = adapter

        // Handle tap event on user item
        listViewUsers.setOnItemClickListener { parent, view, position, id ->
            // Get the selected user from the adapter
            val selectedUser = adapter.getItem(position)

            // Start the details activity for the selected user
            val intent = Intent(this, NewUserDetailsActivity::class.java)
            intent.putExtra("USER_EXTRA", selectedUser)
            startActivity(intent)
        }
    }

}
