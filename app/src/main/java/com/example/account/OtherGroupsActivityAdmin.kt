package com.example.account

import Group
import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.firebase.firestore.FirebaseFirestore

class OtherGroupsActivityAdmin : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: GroupAdapter
    private val groupsList = mutableListOf<Group>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_other_groups_admin)

        recyclerView = findViewById(R.id.recyclerView)
        recyclerView.layoutManager = LinearLayoutManager(this)
        adapter = GroupAdapter(this, groupsList) // Pass this as the context
        recyclerView.adapter = adapter

        retrieveGroups()

        val bottomNavigationView = findViewById<BottomNavigationView>(R.id.bottom_navigation_admin)

        bottomNavigationView.setOnNavigationItemSelectedListener { menuItem ->
            when (menuItem.itemId) {
                R.id.navigation_home_admin -> {
                    startActivity(Intent(this, HomeAdminPageActivity::class.java))
                    true
                }
                R.id.navigation_about_admin -> {
                    startActivity(Intent(this, AboutActivityAdmin::class.java))
                    true
                }
                R.id.navigation_other_groups_admin -> {
                    true
                }
                else -> false
            }
        }

        bottomNavigationView.selectedItemId = R.id.navigation_other_groups_admin
    }

    private fun retrieveGroups() {
        val db = FirebaseFirestore.getInstance()
        val groupsRef = db.collection("groups")

        groupsRef.get()
            .addOnSuccessListener { result ->
                for (document in result) {
                    val group = Group(
                        id = document.id,
                        name = document.getString("group") ?: "",
                    )
                    groupsList.add(group)
                }
                adapter.notifyDataSetChanged()
            }
            .addOnFailureListener {
                // Handle errors here
            }
    }
}
