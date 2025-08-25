package com.example.account

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.ImageView
import android.widget.ListView
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class NewRequest : AppCompatActivity() {

    private lateinit var groupId: String // Store groupId as a class-level variable

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_new_request)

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
                    val group = document.getString("group")
                    if (group != null) {
                        // Retrieve join requests for the group
                        retrieveJoinRequests(group)
                    } else {
                        Log.d("NewRequest", "User's group is null.")
                    }
                } else {
                    Log.d("NewRequest", "No such document")
                }
            }
            .addOnFailureListener { exception ->
                Log.d("NewRequest", "Error getting documents: $exception")
            }
    }

    private fun getGroupIdByName(groupName: String, callback: (String?) -> Unit) {
        val db = FirebaseFirestore.getInstance()
        val groupsRef = db.collection("groups")

        groupsRef.whereEqualTo("group", groupName)
            .get()
            .addOnSuccessListener { documents ->
                if (!documents.isEmpty) {
                    callback(documents.first().id) // Return the first group's ID found
                } else {
                    Log.d("GroupHelper", "No group found with name: $groupName")
                    callback(null)
                }
            }
            .addOnFailureListener { exception ->
                Log.d("GroupHelper", "Error getting group ID: $exception")
                callback(null)
            }
    }

    private fun retrieveJoinRequests(groupName: String) {
        getGroupIdByName(groupName) { groupId ->
            if (groupId != null) {
                this.groupId = groupId // Store groupId in the class-level variable

                val db = FirebaseFirestore.getInstance()
                val joinRequestsRef = db.collection("join_requests")

                // Retrieve join requests where status is "pending" for the given groupId
                joinRequestsRef.whereEqualTo("groupId", groupId)
                    .whereEqualTo("status", "pending")
                    .get()
                    .addOnSuccessListener { documents ->
                        if (!documents.isEmpty) {
                            val joinRequestList = mutableListOf<JoinRequest>()
                            for (document in documents) {
                                val joinRequest = document.toObject(JoinRequest::class.java)
                                joinRequestList.add(joinRequest)
                            }

                            // Fetch user details for each join request
                            fetchUsersForJoinRequests(joinRequestList)
                        } else {
                            Log.d("NewRequest", "No pending join requests for groupId: $groupId")
                        }
                    }
                    .addOnFailureListener { exception ->
                        Log.d("NewRequest", "Error getting join requests: $exception")
                    }
            } else {
                Log.d("NewRequest", "Group ID not found for groupName: $groupName")
            }
        }
    }

    private fun fetchUsersForJoinRequests(joinRequests: List<JoinRequest>) {
        val db = FirebaseFirestore.getInstance()
        val usersRef = db.collection("users")

        val usersList = mutableListOf<User>()
        var fetchedCount = 0

        for (joinRequest in joinRequests) {
            usersRef.document(joinRequest.userId).get()
                .addOnSuccessListener { document ->
                    if (document.exists()) {
                        val user = document.toObject(User::class.java)
                        if (user != null) {
                            usersList.add(user)
                        }
                    }
                    fetchedCount++
                    if (fetchedCount == joinRequests.size) {
                        displayJoinRequests(usersList)
                    }
                }
                .addOnFailureListener { exception ->
                    Log.d("NewRequest", "Error fetching user details: $exception")
                    fetchedCount++
                    if (fetchedCount == joinRequests.size) {
                        displayJoinRequests(usersList)
                    }
                }
        }
    }

    private fun displayJoinRequests(users: List<User>) {
        val requestListView = findViewById<ListView>(R.id.listViewRequests)
        val requestAdapter = NewUserListAdapter(this, users)
        requestListView.adapter = requestAdapter

        requestListView.setOnItemClickListener { parent, view, position, id ->
            val selectedUser = requestAdapter.getItem(position)
            val intent = Intent(this, NewRequestDetails::class.java)
            intent.putExtra("GROUP_ID", groupId)  // Ensure groupId is passed to NewRequestDetails
            intent.putExtra("USER_EXTRA", selectedUser)
            startActivity(intent)
        }
    }
}
