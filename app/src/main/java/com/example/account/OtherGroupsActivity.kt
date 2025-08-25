package com.example.account

import Group
import android.content.ContentValues.TAG
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class OtherGroupsActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: GroupAdapter
    private val groupsList = mutableListOf<Group>()
    private var currentUserGroupId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_other_groups)

        recyclerView = findViewById(R.id.recyclerView)
        recyclerView.layoutManager = LinearLayoutManager(this)
        adapter = GroupAdapter(this, groupsList)
        recyclerView.adapter = adapter

        // Fetch and display groups excluding the current user's group
        fetchAndDisplayGroups()

        val bottomNavigationView = findViewById<BottomNavigationView>(R.id.bottom_navigation)
        bottomNavigationView.setOnNavigationItemSelectedListener { menuItem ->
            when (menuItem.itemId) {
                R.id.navigation_home -> {
                    startActivity(Intent(this, HomePageActivity::class.java))
                    true
                }

                R.id.navigation_about -> {
                    startActivity(Intent(this, AboutActivity::class.java))
                    true
                }

                R.id.navigation_other_groups -> {
                    true
                }

                else -> false
            }
        }

        bottomNavigationView.selectedItemId = R.id.navigation_other_groups
    }

    private fun fetchAndDisplayGroups() {
        // Get the current user's group ID
        getCurrentUserGroupId { groupId ->
            currentUserGroupId = groupId
            if (groupId != null) {
                Log.d(TAG, "Current com.example.account.User Group ID: $groupId")
            } else {
                Log.e(TAG, "Current com.example.account.User Group ID is null")
            }
            // Once we have the groupId, fetch groups excluding the current user's group
            retrieveGroups()
        }
    }

    private fun getCurrentUserGroupId(callback: (String?) -> Unit) {
        val user = FirebaseAuth.getInstance().currentUser
        if (user != null) {
            val db = FirebaseFirestore.getInstance()
            val userRef = db.collection("users").document(user.uid)

            userRef.get()
                .addOnSuccessListener { document ->
                    if (document.exists()) {
                        val group = document.getString("group")
                        callback(group)
                    } else {
                        callback(null)
                    }
                }
                .addOnFailureListener { exception ->
                    Toast.makeText(
                        this,
                        "Failed to retrieve user data: ${exception.message}",
                        Toast.LENGTH_SHORT
                    ).show()
                    Log.e(TAG, "Failed to retrieve user data: ${exception.message}", exception)
                    callback(null)
                }
        } else {
            callback(null)
            Log.e(TAG, "Current user is null")
        }
    }

    private fun retrieveGroups() {
        val db = FirebaseFirestore.getInstance()
        val groupsRef = db.collection("groups")

        groupsRef.get()
            .addOnSuccessListener { result ->
                groupsList.clear()
                Log.d(TAG, "Number of groups fetched: ${result.size()}")
                for (document in result) {
                    val groupId = document.id
                    val groupName = document.getString("group") ?: ""

                    // Log each group for debugging
                    Log.d(TAG, "Group ID: $groupId, Group Name: $groupName")

                    // Exclude the current user's group from the list
                    if (groupId != currentUserGroupId) {
                        val group = Group(groupId, groupName)
                        groupsList.add(group)
                    }
                }
                adapter.notifyDataSetChanged() // Notify adapter of data change
                Log.d(TAG, "Filtered groups fetched: ${groupsList.size}")
            }
            .addOnFailureListener { exception ->
                Toast.makeText(
                    this,
                    "Failed to retrieve groups: ${exception.message}",
                    Toast.LENGTH_SHORT
                ).show()
                Log.e(TAG, "Error retrieving groups: ${exception.message}", exception)
            }

    }
}