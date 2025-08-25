package com.example.account

import android.content.Intent
import android.os.Bundle
import android.view.MenuItem
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
import com.google.android.material.navigation.NavigationView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.util.Locale
import android.graphics.Color
import android.util.Log
import android.view.View
import androidx.cardview.widget.CardView
import com.google.android.material.bottomnavigation.BottomNavigationView

class HomeAdminPageActivity : AppCompatActivity(), NavigationView.OnNavigationItemSelectedListener {

    private lateinit var drawerLayout: DrawerLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home_admin_page)

        // Set up toolbar and navigation drawer toggle
        val toolbar: Toolbar = findViewById(R.id.toolbar)
        setSupportActionBar(toolbar)
        drawerLayout = findViewById(R.id.drawer_layout)
        val navigationView: NavigationView = findViewById(R.id.navigation_view)
        val toggle = ActionBarDrawerToggle(
            this, drawerLayout, toolbar,
            R.string.navigation_drawer_open, R.string.navigation_drawer_close
        )
        drawerLayout.addDrawerListener(toggle)
        toggle.syncState()

        navigationView.setNavigationItemSelectedListener(this)

        val auth = FirebaseAuth.getInstance()
        val user = auth.currentUser

        // Get the user's username, group, and role from Firestore
        val userId = user?.uid
        val db = FirebaseFirestore.getInstance()
        val userDocRef = db.collection("users").document(userId!!)

        userDocRef.get()
            .addOnSuccessListener { document ->
                if (document != null) {
                    val username = document.getString("username")
                    val userGroup = document.getString("group")?.uppercase(Locale.ROOT)
                    val userRole = document.getString("role")

                    if (username != null) {
                        // Display the user's username, role, and group in the toolbar
                        val toolbarTitle = "$username ($userRole)"
                        supportActionBar?.title = toolbarTitle

                        // Display group and role in TextViews
                        val groupTextView: TextView = findViewById(R.id.groupTextView)

                        groupTextView.text = userGroup

                        // Set text color to white
                        groupTextView.setTextColor(Color.BLUE)
                    }
                } else {
                    Toast.makeText(this, "Kuna tatizo katika kupatika kwa taarifa zako", Toast.LENGTH_SHORT).show()
                }
            }
            .addOnFailureListener { exception ->
                Toast.makeText(this, "Kuna tatizo katika kupatika kwa taarifa zako: ${exception.message}", Toast.LENGTH_SHORT).show()
            }

        // Fetch and display user data in navigation header
        setupNavigationHeader()

        // Fetch and display cash status
        fetchCashStatus()

        // Set click listeners for navigation buttons
        setupNavigationButtons()

        // Set up bottom navigation view
        val bottomNavigationView = findViewById<BottomNavigationView>(R.id.bottom_navigation_admin)
        // Set up bottom navigation listener
        bottomNavigationView.setOnNavigationItemSelectedListener { menuItem ->
            when (menuItem.itemId) {
                R.id.navigation_home_admin -> {
                    true
                }
                R.id.navigation_about_admin -> {
                    startActivity(Intent(this, AboutActivityAdmin::class.java))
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
        bottomNavigationView.selectedItemId = R.id.navigation_home_admin
    }

    private fun setupNavigationHeader() {
        val navigationView: NavigationView = findViewById(R.id.navigation_view)
        val headerView = navigationView.getHeaderView(0)

        val textViewPhone = headerView.findViewById<TextView>(R.id.textViewPhone)
        val textViewUsername = headerView.findViewById<TextView>(R.id.textViewUsername)
        val textViewEmail = headerView.findViewById<TextView>(R.id.textViewEmail)

        fetchAndDisplayUserData(textViewUsername, textViewEmail, textViewPhone)
    }


    private fun setupNavigationButtons() {
        findViewById<CardView>(R.id.depositButton).setOnClickListener {
            navigateToDepositActivity()
        }

        findViewById<CardView>(R.id.viewDepositHistoryButton).setOnClickListener {
            navigateToDepositHistoryActivity()
        }

        findViewById<CardView>(R.id.memberButton).setOnClickListener {
            navigateToMemberActivity()
        }

        findViewById<CardView>(R.id.newMemberButton).setOnClickListener {
            navigateToNewRequestActivity()
        }

        findViewById<CardView>(R.id.setButton).setOnClickListener {
            navigateToSetMchezoActivity()
        }
        // Set up the click listener for the viewMchezoButton
        findViewById<CardView>(R.id.viewMchezoButton).setOnClickListener {
            navigateToViewMchezoActivity()
        }
    }
    override fun onNavigationItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            R.id.nav_complete_profile -> navigateToCompleteProfile()
            R.id.nav_deposit -> navigateToDepositActivity()
            R.id.nav_view_deposit_history -> navigateToDepositHistoryActivity()
            R.id.nav_view_member -> navigateToMemberActivity()
            R.id.nav_view_new_member -> navigateToNewMemberActivity()
            R.id.nav_set_mchezo -> navigateToSetMchezoActivity()
            R.id.nav_switch_group -> {
                startActivity(Intent(this, SwitchGroupActivity::class.java))
            }            R.id.nav_logout -> {
                // Sign out the user
                FirebaseAuth.getInstance().signOut()

                // Navigate to the login screen
                val intent = Intent(this, LoginActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                finish() // Finish the current activity
            }
        }
        drawerLayout.closeDrawer(GravityCompat.START)
        return true
    }


    override fun onBackPressed() {
        if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawer(GravityCompat.START)
        } else {
            super.onBackPressed()
        }
    }

    private fun fetchCashStatus() {
        val user = FirebaseAuth.getInstance().currentUser
        if (user != null) {
            val userId = user.uid
            val db = FirebaseFirestore.getInstance()
            val userRef = db.collection("users").document(userId)

            userRef.addSnapshotListener { documentSnapshot, e ->
                if (e != null) {
                    Log.w("HomeAdminPageActivity", "Listen failed.", e)
                    return@addSnapshotListener
                }

                if (documentSnapshot != null && documentSnapshot.exists()) {
                    // Retrieve the user's cash status
                    val cashStatus = documentSnapshot.getLong("cashStatus") ?: 0

                    // Retrieve other relevant fields for the calculation (e.g., contribution, total members)
                    val contribution = documentSnapshot.getDouble("contribution") ?: 0.0
                    val totalMembers = documentSnapshot.getLong("totalMembers") ?: 1L
                    val expectedAmount = contribution * totalMembers

                    // Display the user's cash status and expected amount
                    val expectedAmountTextView = findViewById<TextView>(R.id.textViewExpectedAmount)
                    expectedAmountTextView.visibility = View.VISIBLE
                    expectedAmountTextView.text = "Kiasi Kilichopokelewa: $cashStatus"  // Set text with calculated amount

                    // Optionally, handle cashStatus display or logic here
                    // e.g., update UI based on cashStatus if needed
                } else {
                    Toast.makeText(this, "No user data found", Toast.LENGTH_SHORT).show()
                }
            }
        } else {
            // Handle the case where the current user is null
            Toast.makeText(this, "Current user is null", Toast.LENGTH_SHORT).show()
        }
    }

    private fun fetchAndDisplayUserData(textViewUsername: TextView, textViewEmail: TextView, textViewPhone: TextView) {
        val auth = FirebaseAuth.getInstance()
        val user = auth.currentUser

        user?.let {
            val userId = it.uid
            val db = FirebaseFirestore.getInstance()
            val userDocRef = db.collection("users").document(userId)

            userDocRef.get()
                .addOnSuccessListener { document ->
                    if (document != null) {
                        val username = document.getString("username")
                        val email = it.email
                        val phone = document.getString("phone")

                        textViewUsername.text = username
                        textViewEmail.text = email
                        textViewPhone.text = phone


                    } else {
                        Toast.makeText(this, "Kuna tatizo katika kupatika kwa taarifa zako", Toast.LENGTH_SHORT).show()
                    }
                }
                .addOnFailureListener { exception ->
                    Toast.makeText(
                        this,
                        "Kuna tatizo katika kupatika kwa taarifa zako: ${exception.message}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
        }
    }

    private fun checkProfileCompletion(userId: String) {
        val db = FirebaseFirestore.getInstance()
        val userDocument = db.collection("users").document(userId)

        userDocument.get()
            .addOnSuccessListener { document ->
                if (document != null && document.exists()) {
                    // com.example.account.User has completed the profile, navigate to ViewProfileAdminActivity
                    val intent = Intent(this, ViewProfileAdminActivity::class.java)
                    intent.putExtra("userId", userId)
                    startActivity(intent)
                } else {
                    // com.example.account.User profile does not exist or incomplete, show a message or take appropriate action
                    Toast.makeText(this, "Mtumiaji profaili yake haipo kwenye system au haijakamilika", Toast.LENGTH_SHORT).show()
                }
            }
            .addOnFailureListener { exception ->
                // Handle failure to fetch user profile without logging out
                Toast.makeText(this, "Imeshindwa kuapata taarifa za mtumiaji: ${exception.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun navigateToCompleteProfile() {
        val user = FirebaseAuth.getInstance().currentUser
        val userId = user?.uid

        if (userId != null) {
            // Check if the user has completed their profile
            checkProfileCompletion(userId)
        } else {
            Toast.makeText(this, "com.example.account.User ID not found.", Toast.LENGTH_SHORT).show()
        }
    }

    private fun navigateToDepositActivity() {
        val user = FirebaseAuth.getInstance().currentUser
        user?.let { currentUser ->
            val intent = Intent(this, DepositActivity::class.java)
            intent.putExtra("userId", currentUser.uid)
            startActivity(intent)
        }
    }

    private fun navigateToDepositHistoryActivity() {
        val user = FirebaseAuth.getInstance().currentUser
        user?.let { currentUser ->
            val intent = Intent(this, DepositHistoryActivity::class.java)
            intent.putExtra("userId", currentUser.uid)
            startActivity(intent)
        }
    }

    private fun navigateToMemberActivity() {
        val user = FirebaseAuth.getInstance().currentUser
        user?.let { currentUser ->
            val intent = Intent(this, MemberActivity::class.java)
            intent.putExtra("userId", currentUser.uid)
            startActivity(intent)
        }
    }

    private fun navigateToNewMemberActivity() {
        val user = FirebaseAuth.getInstance().currentUser
        user?.let { currentUser ->
            val intent = Intent(this, NewMemberActivity::class.java)
            intent.putExtra("userId", currentUser.uid)
            startActivity(intent)
        }
    }

    private fun navigateToNewRequestActivity() {
        val user = FirebaseAuth.getInstance().currentUser
        user?.let { currentUser ->
            val intent = Intent(this, NewRequest::class.java)
            intent.putExtra("userId", currentUser.uid)
            startActivity(intent)
        }
    }

    private fun navigateToSetMchezoActivity() {
        val user = FirebaseAuth.getInstance().currentUser
        user?.let { currentUser ->
            val intent = Intent(this, SetMchezoActivity::class.java)
            intent.putExtra("userId", currentUser.uid)
            startActivity(intent)
        }
    }

    private fun navigateToViewMchezoActivity() {
        val user = FirebaseAuth.getInstance().currentUser
        user?.let { currentUser ->
            val intent = Intent(this, ViewMchezoActivity::class.java)
            intent.putExtra("userId", currentUser.uid)
            startActivity(intent)
        }
    }

}
