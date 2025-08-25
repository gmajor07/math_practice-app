package com.example.account

import android.os.Bundle
import android.util.Log
import android.widget.ArrayAdapter
import android.widget.ListView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.gms.tasks.Task
import com.google.android.gms.tasks.Tasks
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore

class SwitchGroupActivity : AppCompatActivity() {

    private lateinit var db: FirebaseFirestore
    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_switch_group)

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        val user = auth.currentUser
        if (user != null) {
            fetchUserGroups()
        } else {
            Toast.makeText(this, "User not logged in.", Toast.LENGTH_SHORT).show()
        }
    }

    private fun fetchUserGroups() {
        val userId = auth.currentUser?.uid ?: return

        val joinRequestsRef = db.collection("join_requests")
        joinRequestsRef
            .whereEqualTo("userId", userId)
            .whereEqualTo("status", "approved")
            .get()
            .addOnSuccessListener { querySnapshot ->
                val groupIds = querySnapshot.documents.mapNotNull { it.getString("groupId") }
                if (groupIds.isNotEmpty()) {
                    fetchGroupNames(groupIds)
                } else {
                    Log.d("SwitchGroupActivity", "No approved join requests found.")
                    Toast.makeText(this, "No approved groups found.", Toast.LENGTH_SHORT).show()
                }
            }
            .addOnFailureListener { exception ->
                Log.e("SwitchGroupActivity", "Error fetching join requests: ", exception)
            }
    }

    private fun fetchGroupNames(groupIds: List<String>) {
        val groupsRef = db.collection("groups")
        val fetchTasks = mutableListOf<Task<DocumentSnapshot>>() // Collecting tasks to wait for

        for (groupId in groupIds) {
            val task: Task<DocumentSnapshot> = groupsRef.document(groupId).get()
            fetchTasks.add(task)
        }

        // Wait for all tasks to complete, specify the type parameter as Task<DocumentSnapshot>
        Tasks.whenAllSuccess<DocumentSnapshot>(fetchTasks).addOnSuccessListener { tasks ->
            val groupNames = tasks.mapNotNull { task ->
                val document = task as DocumentSnapshot // Cast to DocumentSnapshot
                val groupName = document.getString("group")
                if (groupName != null) {
                    Pair(document.id, groupName) // Use document.id for groupId
                } else null
            }
            displayGroups(groupNames)
        }.addOnFailureListener { exception ->
            Log.e("SwitchGroupActivity", "Error waiting for tasks: ", exception)
        }
    }

    private fun displayGroups(groups: List<Pair<String, String>>) {
        val listView = findViewById<ListView>(R.id.groupsListView)
        val groupNames = groups.map { it.second } // Extracting the group names

        val adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, groupNames)
        listView.adapter = adapter

        listView.setOnItemClickListener { _, _, position, _ ->
            val selectedGroupId = groups[position].first // Get the group ID
            switchToGroup(selectedGroupId)
        }
    }

    private fun switchToGroup(groupId: String?) {
        if (groupId != null) {
            val userId = auth.currentUser?.uid
            if (userId != null) {
                db.collection("users").document(userId)
                    .update("currentGroup", groupId)
                    .addOnSuccessListener {
                        Toast.makeText(this, "Switched to new group.", Toast.LENGTH_SHORT).show()
                        finish() // Close the activity after switching
                    }
                    .addOnFailureListener { e ->
                        Toast.makeText(this, "Failed to switch group: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
            }
        }
    }
}
