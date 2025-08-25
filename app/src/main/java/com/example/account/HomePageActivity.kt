package com.example.account

import android.content.Intent
import android.os.Bundle
import android.view.MenuItem
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.cardview.widget.CardView
import androidx.core.content.ContextCompat
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
import androidx.fragment.app.Fragment
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.navigation.NavigationView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import java.util.Locale

class HomePageActivity : AppCompatActivity(), NavigationView.OnNavigationItemSelectedListener {

    private lateinit var drawerLayout: DrawerLayout


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home_page)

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

        // Fetch and display user data in the main UI and navigation header
        setupUserInfo()
        setupNavigationHeader()
        setupNavigationButtons()

        val auth = FirebaseAuth.getInstance()
        val user = auth.currentUser
        val userId = user?.uid
        // Set up bottom navigation view
        val bottomNavigationView = findViewById<BottomNavigationView>(R.id.bottom_navigation)
        // Set up bottom navigation listener
        bottomNavigationView.setOnNavigationItemSelectedListener { menuItem ->
            when (menuItem.itemId) {
                R.id.navigation_home -> {
                    true
                }
                R.id.navigation_about -> {
                    startActivity(Intent(this, AboutActivity::class.java))
                    true
                }
                R.id.navigation_other_groups -> {
                    val intent = Intent(this, OtherGroupsActivity::class.java)

                    intent.putExtra("userId", userId) // Pass userId to OtherGroupsActivity
                    startActivity(Intent(this, OtherGroupsActivity::class.java))
                    true
                }
                else -> false
            }
        }

        // Set default selection
        bottomNavigationView.selectedItemId = R.id.navigation_home
    }

    private fun setupUserInfo() {
        val auth = FirebaseAuth.getInstance()
        val user = auth.currentUser
        val userId = user?.uid

        if (userId != null) {
            fetchUserData(userId,
                { document ->
                    val username = document.getString("username") ?: "com.example.account.User"
                    val userGroup = document.getString("group")?.uppercase(Locale.ROOT) ?: "Group"
                    val userRole = document.getString("role")
                    val status = document.getLong("status")

                    updateUI(username, userGroup, userRole, status)
                },
                { exception ->
                    Toast.makeText(this, "Error getting user data: ${exception.message}", Toast.LENGTH_SHORT).show()
                }
            )
        } else {
            Toast.makeText(this, "Error: com.example.account.User ID is null", Toast.LENGTH_SHORT).show()
        }
    }

    private fun fetchUserData(userId: String, onSuccess: (DocumentSnapshot) -> Unit, onFailure: (Exception) -> Unit) {
        val db = FirebaseFirestore.getInstance()
        val userDocRef = db.collection("users").document(userId)

        userDocRef.get()
            .addOnSuccessListener(onSuccess)
            .addOnFailureListener(onFailure)
    }

    private fun updateUI(username: String?, userGroup: String?, userRole: String?, status: Long?) {
        val toolbarTitle = "$username ($userRole)"
        supportActionBar?.title = toolbarTitle

        val groupTextView: TextView = findViewById(R.id.groupTextView)
        groupTextView.text = userGroup
        groupTextView.setTextColor(ContextCompat.getColor(this, R.color.Blue))

        val statusTextView = findViewById<TextView>(R.id.statusTextView)
        status?.let {
            when (it.toInt()) {
                0 -> {
                    statusTextView.setTextColor(ContextCompat.getColor(this, R.color.orange))
                    statusTextView.text = "Pending"
                }
                1 -> {
                    statusTextView.setTextColor(ContextCompat.getColor(this, R.color.green))
                    statusTextView.text = "Approved"
                }
                2 -> {
                    statusTextView.setTextColor(ContextCompat.getColor(this, R.color.red))
                    statusTextView.text = "Rejected"
                }
                else -> statusTextView.text = "Unknown"
            }
        }
    }

    private fun setupNavigationHeader() {
        val navigationView: NavigationView = findViewById(R.id.navigation_view)
        val headerView = navigationView.getHeaderView(0)
        val textViewUsername = headerView.findViewById<TextView>(R.id.textViewUsername)
        val textViewEmail = headerView.findViewById<TextView>(R.id.textViewEmail)
        val textViewPhone = headerView.findViewById<TextView>(R.id.textViewPhone)

        fetchAndDisplayUserData(textViewUsername, textViewEmail, textViewPhone)
    }

    private fun fetchAndDisplayUserData(usernameTextView: TextView, emailTextView: TextView, phoneTextView: TextView) {
        val user = FirebaseAuth.getInstance().currentUser
        val userId = user?.uid

        if (userId != null) {
            fetchUserData(userId,
                { document ->
                    val username = document.getString("username")
                    val email = document.getString("email")
                    val phone = document.getString("phone")

                    usernameTextView.text = username
                    emailTextView.text = email
                    phoneTextView.text = phone
                },
                { exception ->
                    Toast.makeText(this, "Error getting user data: ${exception.message}", Toast.LENGTH_SHORT).show()
                }
            )
        } else {
            Toast.makeText(this, "Error: com.example.account.User ID is null", Toast.LENGTH_SHORT).show()
        }
    }

    private fun setupNavigationButtons() {
        findViewById<CardView>(R.id.depositButton).setOnClickListener {
            navigateToActivity(DepositActivity::class.java)
        }

        findViewById<CardView>(R.id.viewDepositHistoryButton).setOnClickListener {
            navigateToActivity(DepositHistoryActivity::class.java)
        }

        findViewById<CardView>(R.id.memberButton).setOnClickListener {
            navigateToActivity(MemberActivityUser::class.java)
        }
        // Set up the click listener for the viewMchezoButton
        findViewById<CardView>(R.id.viewMchezoButton).setOnClickListener {
            navigateToViewMchezoActivity()
        }

        // For example, when navigating to DepositActivity
        findViewById<CardView>(R.id.depositButton).setOnClickListener {
            navigateToActivity(DepositActivity::class.java, FirebaseAuth.getInstance().currentUser?.uid)
        }

// Similarly for other activities

    }

    private fun navigateToActivity(activityClass: Class<*>) {
        val user = FirebaseAuth.getInstance().currentUser
        user?.let { currentUser ->
            val intent = Intent(this, activityClass)
            intent.putExtra("userId", currentUser.uid)
            startActivity(intent)
        }
    }

    override fun onNavigationItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            R.id.nav_complete_profile -> navigateToCompleteProfile()
            R.id.nav_deposit -> navigateToActivity(DepositActivity::class.java)
            R.id.nav_view_deposit_history -> navigateToActivity(DepositHistoryActivity::class.java)
            R.id.nav_view_member -> navigateToActivity(MemberActivityUser::class.java)
            R.id.nav_logout -> {
                FirebaseAuth.getInstance().signOut()
                val intent = Intent(this, LoginActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                finish()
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

    private fun navigateToCompleteProfile() {
        val user = FirebaseAuth.getInstance().currentUser
        val userId = user?.uid

        if (userId != null) {
            checkProfileCompletion(userId)
        } else {
            Toast.makeText(this, "com.example.account.User ID not found.", Toast.LENGTH_SHORT).show()
        }
    }

    private fun checkProfileCompletion(userId: String) {
        fetchUserData(userId,
            { document ->
                if (document.exists()) {
                    val firstName = document.getString("firstName")
                    val lastName = document.getString("lastName")
                    val username = document.getString("username")
                    val phone = document.getString("phone")
                    val nidaId = document.getString("nidaId")
                    val gender = document.getString("gender")
                    val groups = document.get("groups") as? List<*>

                    // Check if all necessary fields are filled
                    if (firstName == null || lastName == null || username == null || phone == null ||
                        nidaId == null || gender == null || groups == null) {
                        // Navigate to RoleSelectionActivity for completing profile
                        val intent = Intent(this, RoleSelectionActivity::class.java)
                        intent.putExtra("userId", userId)
                        startActivity(intent)
                        finish()
                    } else {
                        // Profile is complete, proceed to home page
                        val intent = Intent(this, HomePageActivity::class.java)
                        intent.putExtra("userId", userId)
                        startActivity(intent)
                        finish()
                    }
                } else {
                    Toast.makeText(this, "User profile does not exist.", Toast.LENGTH_SHORT).show()
                }
            },
            { exception ->
                Toast.makeText(this, "Failed to fetch user profile: ${exception.message}", Toast.LENGTH_SHORT).show()
            }
        )
    }

    private fun navigateToActivity(activityClass: Class<*>, userId: String? = null) {
        val intent = Intent(this, activityClass)
        userId?.let {
            intent.putExtra("userId", it)
        }
        startActivity(intent)
    }


    private fun navigateToViewMchezoActivity() {
        val user = FirebaseAuth.getInstance().currentUser
        user?.let { currentUser ->
            val intent = Intent(this, ViewMchezoActivityUser::class.java)
            intent.putExtra("userId", currentUser.uid)
            startActivity(intent)
        }
    }


}
