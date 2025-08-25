package com.example.account

import CashReleaseWorker
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.TimeUnit

class MchezoDetailsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_mchezo_details) // Main layout

        val textViewAmount = findViewById<TextView>(R.id.textViewAmount)
        val textViewPeriod = findViewById<TextView>(R.id.textViewPeriod)
        val textViewExpectedAmount = findViewById<TextView>(R.id.textViewCashStatus)
        val textViewEndDate = findViewById<TextView>(R.id.textViewEndDate)
        val buttonStartMchezo = findViewById<Button>(R.id.startMchezoButton)
        val buttonTerminateMchezo = findViewById<Button>(R.id.end_mchezo_button)
        val textViewRelease = findViewById<TextView>(R.id.textViewRelease)
        val textViewAuto = findViewById<TextView>(R.id.textViewAuto)
        val textViewCreatedDate = findViewById<TextView>(R.id.textViewCreatedDate)
        val recyclerView: RecyclerView = findViewById(R.id.recyclerViewProgress)

        // Initially hide the RecyclerView
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.visibility = View.GONE

        // Fetch the game ID from the intent
        val gameId = intent.getStringExtra("mchezoId") ?: return

        val db = FirebaseFirestore.getInstance()
        val mchezoRef = db.collection("mchezoCollection").document(gameId)

        mchezoRef.get().addOnSuccessListener { documentSnapshot ->
            if (documentSnapshot.exists()) {
                val amount = documentSnapshot.getDouble("amount") ?: 0.0
                val period = documentSnapshot.getLong("period")?.toInt() ?: 1 // Default to 1 if null
                val release = documentSnapshot.getString("releaseMode") ?: "N/A"
                val auto = documentSnapshot.getString("autoOption") ?: "N/A"
                val createdDate = documentSnapshot.getDate("createdDate")?.let {
                    SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(it)
                } ?: "Unknown"

                // Fetch total number of users in the group
                val group = documentSnapshot.getString("group")
                if (group != null) {
                    val usersRef = db.collection("users").whereEqualTo("group", group)
                        .whereEqualTo("status", 1)

                    usersRef.get().addOnSuccessListener { querySnapshot ->
                        val totalMembers = querySnapshot.size() // Number of members in the group
                        val expectedAmount = totalMembers * amount

                        checkForActiveMchezo()

                        // Set UI values using string resources
                        textViewAmount.text = getString(R.string.text_amount, amount)
                        textViewPeriod.text = getString(R.string.text_period, period)
                        textViewExpectedAmount.text = getString(R.string.text_expected_amount, expectedAmount)
                        textViewRelease.text = getString(R.string.text_release, release)
                        textViewAuto.text = getString(R.string.text_auto, auto)
                        textViewCreatedDate.text = getString(R.string.text_created_date, createdDate)

                        val expectedEndDate = calculateEndDate(period)
                        textViewEndDate.text = getString(R.string.text_end_date, expectedEndDate)
                        // Handle the button actions based on status
                        if (documentSnapshot.getString("status") == "started") {
                            setupButtonForViewingProgress(gameId)
                        } else {
                            buttonStartMchezo.setOnClickListener {
                                if (release == "Auto" && auto != null && period != null && expectedAmount != null) {
                                    scheduleCashRelease(auto, period, expectedAmount)
                                }
                                startMchezo(gameId)
                            }
                        }

                        // Terminate button listener
                        buttonTerminateMchezo.setOnClickListener {
                            terminateMchezo(gameId)
                        }
                    }.addOnFailureListener { e ->
                        Toast.makeText(this, "Failed to retrieve members: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
                }
            } else {
                Toast.makeText(this, "Mchezo haupatikani", Toast.LENGTH_SHORT).show()
            }
        }.addOnFailureListener { e ->
            Toast.makeText(this, "Failed to load Mchezo: ${e.message}", Toast.LENGTH_SHORT).show()
        }


    }

    private fun setupButtonForViewingProgress(mchezoId: String) {
        val buttonStartMchezo = findViewById<Button>(R.id.startMchezoButton)
        buttonStartMchezo.text = "Angalia Mchezo"
        buttonStartMchezo.setOnClickListener {
            // Navigate to the new MchezoProgressActivity
            val intent = Intent(this, MchezoProgressActivity::class.java)
            intent.putExtra("mchezoId", mchezoId)
            startActivity(intent)
        }
    }


    private fun scheduleCashRelease(releaseOption: String, period: Int, expectedAmount: Double) {
        if (period == null) return

        val days = when (period.toInt()) {
            1 -> 1
            7 -> 7
            30 -> 30
            else -> 1
        }

        val workRequest = PeriodicWorkRequestBuilder<CashReleaseWorker>(days.toLong(), TimeUnit.DAYS)
            .build()

        WorkManager.getInstance(this).enqueue(workRequest)

        when (releaseOption) {
            "Alphabetical" -> releaseAlphabetical(expectedAmount)
            "ReverseAlphabetical" -> releaseReverseAlphabetical(expectedAmount)
            "Rotating" -> releaseRotating(expectedAmount)
        }
    }

    private fun releaseAlphabetical(expectedAmount: Double) {
        val db = FirebaseFirestore.getInstance()
        val usersRef = db.collection("users")
            .whereEqualTo("status", 1)
            .orderBy("firstName")

        usersRef.get()
            .addOnSuccessListener { querySnapshot ->
                val users = querySnapshot.documents.mapNotNull { it.toObject(User::class.java) }
                for (user in users) {
                    releaseCashForUser(user, expectedAmount)
                }
            }
            .addOnFailureListener { e ->
                Log.e("ReleaseProcessActivity", "Failed to retrieve users: ${e.message}", e)
                Toast.makeText(this, "Failed to retrieve users", Toast.LENGTH_SHORT).show()
            }
    }

    private fun releaseReverseAlphabetical(expectedAmount: Double) {
        val db = FirebaseFirestore.getInstance()
        val usersRef = db.collection("users")
            .whereEqualTo("status", 1)
            .orderBy("firstName", Query.Direction.DESCENDING)

        usersRef.get()
            .addOnSuccessListener { querySnapshot ->
                val users = querySnapshot.documents.mapNotNull { it.toObject(User::class.java) }
                for (user in users) {
                    releaseCashForUser(user, expectedAmount)
                }
            }
            .addOnFailureListener { e ->
                Log.e("ReleaseProcessActivity", "Failed to retrieve users: ${e.message}", e)
                Toast.makeText(this, "Failed to retrieve users", Toast.LENGTH_SHORT).show()
            }
    }

    private fun releaseRotating(expectedAmount: Double) {
        val db = FirebaseFirestore.getInstance()
        val usersRef = db.collection("users")
            .whereEqualTo("status", 1)

            .orderBy("lastReleaseOrder")

        usersRef.get()
            .addOnSuccessListener { querySnapshot ->
                val users = querySnapshot.documents.mapNotNull { it.toObject(User::class.java) }
                var nextReleaseOrder = determineNextReleaseOrder(users)
                for (user in users) {
                    updateUserReleaseOrder(user.id, nextReleaseOrder)
                    releaseCashForUser(user, expectedAmount)
                    nextReleaseOrder++
                }
            }
            .addOnFailureListener { e ->
                Log.e("ReleaseProcessActivity", "Failed to retrieve users: ${e.message}", e)
                Toast.makeText(this, "Failed to retrieve users", Toast.LENGTH_SHORT).show()
            }
    }

    private fun determineNextReleaseOrder(users: List<User>): Int {
        return (users.maxOfOrNull { it.lastReleaseOrder } ?: 0) + 1
    }

    private fun updateUserReleaseOrder(userId: String, releaseOrder: Int) {
        val db = FirebaseFirestore.getInstance()
        val userRef = db.collection("users").document(userId)
        userRef.update("lastReleaseOrder", releaseOrder)
    }

    private fun releaseCashForUser(user: User, expectedAmount: Double) {
        val db = FirebaseFirestore.getInstance()
        val userRef = db.collection("users").document(user.id)

        userRef.get().addOnSuccessListener { documentSnapshot ->
            if (documentSnapshot.exists()) {
                val currentCashStatus = documentSnapshot.getDouble("cashStatus") ?: 0.0

                // Update the user's cash status by adding the expected amount
                val newCashStatus = currentCashStatus + expectedAmount

                userRef.update("cashStatus", newCashStatus)
                    .addOnSuccessListener {
                        Log.d("ReleaseProcess", "Successfully released cash for ${user.username}")
                    }
                    .addOnFailureListener { e ->
                        Log.e("ReleaseProcess", "Failed to update cashStatus: ${e.message}", e)
                    }
            } else {
                Log.e("ReleaseProcess", "User document not found")
            }
        }.addOnFailureListener { e ->
            Log.e("ReleaseProcess", "Failed to retrieve user data: ${e.message}", e)
        }
    }


    private fun startMchezo(mchezoId: String) {
        val db = FirebaseFirestore.getInstance()
        val currentUserId = FirebaseAuth.getInstance().currentUser?.uid // Get current user ID

        if (currentUserId != null) {
            val usersRef = db.collection("users").document(currentUserId)

            usersRef.get().addOnSuccessListener { userDoc ->
                val group = userDoc.getString("group")
                if (group != null) {
                    val activeMchezoRef = db.collection("mchezoCollection")
                        .whereEqualTo("group", group)
                        .whereEqualTo("status", "started")

                    activeMchezoRef.get().addOnSuccessListener { querySnapshot ->
                        if (querySnapshot.isEmpty) {
                            // No active Mchezo, proceed with starting a new one
                            val mchezoRef = db.collection("mchezoCollection").document(mchezoId)
                            mchezoRef.update("status", "started")
                                .addOnSuccessListener {
                                    Toast.makeText(this, "Mchezo started successfully", Toast.LENGTH_SHORT).show()
                                    val buttonStartMchezo = findViewById<Button>(R.id.startMchezoButton)
                                    buttonStartMchezo.text = "Angalia Mchezo"
                                    buttonStartMchezo.isEnabled = false
                                    setupButtonForViewingProgress(mchezoId)
                                }
                                .addOnFailureListener { e ->
                                    Toast.makeText(this, "Failed to start Mchezo: ${e.message}", Toast.LENGTH_SHORT).show()
                                }
                        } else {
                            // There is already an active Mchezo for this group
                            Toast.makeText(this, "An active Mchezo already exists for this group", Toast.LENGTH_SHORT).show()
                        }
                    }.addOnFailureListener { e ->
                        Toast.makeText(this, "Failed to check active Mchezo: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
                }
            }.addOnFailureListener { e ->
                Toast.makeText(this, "Failed to retrieve user data: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        } else {
            Toast.makeText(this, "User not authenticated", Toast.LENGTH_SHORT).show()
        }
    }

    private fun checkForActiveMchezo() {
        val db = FirebaseFirestore.getInstance()
        val usersRef = db.collection("users").document(/* currentUserId */)

        usersRef.get().addOnSuccessListener { userDoc ->
            val group = userDoc.getString("group")
            if (group != null) {
                val activeMchezoRef = db.collection("mchezoCollection")
                    .whereEqualTo("group", group)
                    .whereEqualTo("status", "started")

                activeMchezoRef.get().addOnSuccessListener { querySnapshot ->
                    if (!querySnapshot.isEmpty) {
                        // There is already an active 'Mchezo' for this group
                        val buttonStartMchezo = findViewById<Button>(R.id.startMchezoButton)
                        buttonStartMchezo.isEnabled = false
                    } else {
                        // No active 'Mchezo' for this group
                        val buttonStartMchezo = findViewById<Button>(R.id.startMchezoButton)
                        buttonStartMchezo.isEnabled = true
                    }
                }.addOnFailureListener { e ->
                    Toast.makeText(this, "Failed to check active Mchezo: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun terminateMchezo(mchezoId: String) {
        val db = FirebaseFirestore.getInstance()
        val mchezoRef = db.collection("mchezoCollection").document(mchezoId)

        // Update the Mchezo status to terminated
        mchezoRef.update("status", "terminated")
            .addOnSuccessListener {
                Toast.makeText(this, "Mchezo terminated successfully", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Failed to terminate Mchezo: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun calculateEndDate(period: Int): String {
        if (period == null) return "Unknown"

        val calendar = Calendar.getInstance()
        calendar.add(Calendar.DAY_OF_YEAR, period.toInt())
        val simpleDateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

        return simpleDateFormat.format(calendar.time)
    }
}
