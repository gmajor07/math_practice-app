package com.example.account

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.firestore.FirebaseFirestore

class MchezoProgressActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_mchezo_progress) // Your new layout

        val recyclerView: RecyclerView = findViewById(R.id.recyclerViewProgress)
        recyclerView.layoutManager = LinearLayoutManager(this)

        // Fetch the game ID passed from the previous activity
        val gameId = intent.getStringExtra("mchezoId") ?: return

        val db = FirebaseFirestore.getInstance()
        val mchezoRef = db.collection("mchezoCollection").document(gameId)

        // Retrieve Mchezo details to get the group
        mchezoRef.get().addOnSuccessListener { documentSnapshot ->
            if (documentSnapshot.exists()) {
                val group = documentSnapshot.getString("group")
                if (group != null) {
                    fetchUsersInGroup(group) // Call the function to fetch users
                } else {
                    Toast.makeText(this, "Group not found", Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(this, "Mchezo not found", Toast.LENGTH_SHORT).show()
            }
        }.addOnFailureListener { e ->
            Toast.makeText(this, "Failed to load Mchezo details: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }
    private fun fetchUsersInGroup(group: String) {
        val db = FirebaseFirestore.getInstance()
        val usersRef = db.collection("users")
            .whereEqualTo("group", group)
            .whereEqualTo("status", 1)

        usersRef.addSnapshotListener { snapshot, e ->
            if (e != null) {
                Toast.makeText(this, "Failed to retrieve users: ${e.message}", Toast.LENGTH_SHORT).show()
                return@addSnapshotListener
            }

            val users = snapshot?.documents?.mapNotNull { document ->
                val user = document.toObject(User::class.java)
                user?.id = document.id // Set document ID to user object
                user
            } ?: emptyList()

            // Call the method to display the data only after users have been fetched
            if (users.isNotEmpty()) {
                displayUserProgress(users)
            } else {
                Toast.makeText(this, "No users found", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun displayUserProgress(users: List<User>) {
        val recyclerView: RecyclerView = findViewById(R.id.recyclerViewProgress)

        // Create the adapter with the users list
        val adapter = UsersProgressAdapter(users)

        // Set the adapter to the RecyclerView
        recyclerView.adapter = adapter
    }



}
