package com.example.account

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.bottomnavigation.BottomNavigationView

class AboutActivityAdmin : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_about_admin)


        // Setup bottom navigation
        val bottomNavigationView = findViewById<BottomNavigationView>(R.id.bottom_navigation_admin)
        bottomNavigationView.setOnNavigationItemSelectedListener { menuItem ->
            when (menuItem.itemId) {
                R.id.navigation_home_admin -> {
                    startActivity(Intent(this, HomeAdminPageActivity::class.java))
                    true
                }
                R.id.navigation_about_admin -> {
                    // Already in AboutActivity, no need to do anything
                    true
                }
                R.id.navigation_other_groups_admin -> {
                    startActivity(Intent(this, OtherGroupsActivityAdmin::class.java))
                    true
                }
                else -> false
            }
        }

        // Set default selection
        bottomNavigationView.selectedItemId = R.id.navigation_about_admin
    }
}
