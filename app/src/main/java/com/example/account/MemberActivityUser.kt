package com.example.account

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.ImageView
import android.widget.ListView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldPath
import com.google.firebase.firestore.FirebaseFirestore

class MemberActivityUser : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_member_user)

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
                    val groupName = document.getString("group") // Retrieve the group name
                    if (groupName != null) {
                        // Fetch the group ID and pass both groupName and groupId
                        fetchGroupIdFromGroupsCollection(groupName)
                    } else {
                        Log.d("MemberActivityUser", "User's group is null.")
                    }
                } else {
                    Log.d("MemberActivityUser", "No such document")
                }
            }
            .addOnFailureListener { exception ->
                Log.d("MemberActivityUser", "Error getting documents: $exception")
            }
    }

    private fun fetchGroupIdFromGroupsCollection(groupName: String) {
        val db = FirebaseFirestore.getInstance()
        val groupsRef = db.collection("groups")

        // Query the groups collection to find the document where the group name matches
        groupsRef.whereEqualTo("group", groupName)
            .get()
            .addOnSuccessListener { documents ->
                if (!documents.isEmpty) {
                    // Assuming group names are unique and we only get one result
                    val groupId = documents.documents[0].id
                    Log.d("MemberActivityUser", "Fetched group ID: $groupId")

                    // Use both groupName (for display) and groupId (for internal logic)
                    retrieveUsersAndJoinRequests(groupName, groupId)
                } else {
                    Log.d("MemberActivityUser", "No group found with name: $groupName")
                }
            }
            .addOnFailureListener { exception ->
                Log.d("MemberActivityUser", "Error fetching group ID: $exception")
            }
    }

    private fun retrieveUsersAndJoinRequests(groupName: String, groupId: String) {
        val db = FirebaseFirestore.getInstance()
        val usersRef = db.collection("users")
        val userList = mutableListOf<User>()

        // Step 1: Retrieve all users in the group who are already members (status: 1)
        usersRef.whereEqualTo("group", groupName) // Using groupName here
            .whereEqualTo("status", 1)
            .get()
            .addOnSuccessListener { documents ->
                for (document in documents) {
                    val user = document.toObject(User::class.java)
                    userList.add(user) // Add existing members to the list
                }

                // Step 2: Retrieve users from approved join requests and combine with the list
                retrieveApprovedJoinRequests(groupId, groupName, userList)
            }
            .addOnFailureListener { exception ->
                Log.d("MemberActivityUser", "Error getting users: $exception")
            }
    }

    private fun retrieveApprovedJoinRequests(groupId: String, groupName: String, existingUsers: MutableList<User>) {
        val db = FirebaseFirestore.getInstance()

        // Query approved join requests for the current group by groupId
        db.collection("join_requests")
            .whereEqualTo("groupId", groupId)
            .whereEqualTo("status", "approved")
            .get()
            .addOnSuccessListener { documents ->
                val userIds = documents.mapNotNull { it.getString("userId") } // Retrieve all approved user IDs
                Log.d("MemberActivityUser", "Approved join request userIds: $userIds")

                if (userIds.isNotEmpty()) {
                    fetchUsersFromJoinRequests(userIds, existingUsers, groupName)
                } else {
                    // If no approved join requests, directly display existing users
                    displayUserList(groupName, existingUsers)
                }
            }
            .addOnFailureListener { exception ->
                Log.d("MemberActivityUser", "Error retrieving join requests: $exception")
            }
    }

    private fun fetchUsersFromJoinRequests(userIds: List<String>, existingUsers: MutableList<User>, groupName: String) {
        val db = FirebaseFirestore.getInstance()
        val usersRef = db.collection("users")

        // Fetch users based on the IDs from approved join requests
        usersRef.whereIn(FieldPath.documentId(), userIds)
            .get()
            .addOnSuccessListener { documents ->
                for (document in documents) {
                    val user = document.toObject(User::class.java)
                    // Add users only if they are not already in the existing user list (to avoid duplicates)
                    if (!existingUsers.any { it.id == user.id }) {
                        existingUsers.add(user)
                    }
                }

                // Now we have a combined list of group members and approved join request users
                displayUserList(groupName, existingUsers)
            }
            .addOnFailureListener { exception ->
                Log.d("MemberActivityUser", "Error fetching users from join requests: $exception")
            }
    }

    private fun displayUserList(groupName: String, users: List<User>) {
        // Set the group name as the heading above the list of users
        val groupHeadingTextView = findViewById<TextView>(R.id.groupHeadingTextView)
        val capitalizedGroupName = groupName.replaceFirstChar { it.uppercase() }
        groupHeadingTextView.text = "$capitalizedGroupName Members" // Display group name, not ID

        // Display the users in the ListView
        val listViewUsers = findViewById<ListView>(R.id.listViewUsers)
        val adapter = UserListAdapter(this, users)
        listViewUsers.adapter = adapter

        // Handle tap event on user item
        listViewUsers.setOnItemClickListener { parent, view, position, id ->
            // Get the selected user from the adapter
            val selectedUser = adapter.getItem(position)

            // Check if the selected user is the current user
            val currentUser = FirebaseAuth.getInstance().currentUser
            if (selectedUser?.id == currentUser?.uid) {
                // If the selected user is the current user, display "Me" instead of their first and last names
                val intent = Intent(this, UserDetailsActivityUser::class.java)
                intent.putExtra("USER_EXTRA", selectedUser)
                startActivity(intent)
            } else {
                // If the selected user is not the current user, display their details as usual
                val intent = Intent(this, UserDetailsActivityUser::class.java)
                intent.putExtra("USER_EXTRA", selectedUser)
                startActivity(intent)
            }
        }
    }

}
