package com.example.account

import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.*

class MchezoDetailsActivityUser : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_mchezo_details_user)

        // Get Mchezo ID from intent
        val mchezoId = intent.getStringExtra("mchezoId")

        // Initialize UI elements
        val textViewAmount = findViewById<TextView>(R.id.textViewAmount)
        val textViewPeriod = findViewById<TextView>(R.id.textViewPeriod)
        val textViewExpectedAmount = findViewById<TextView>(R.id.textViewCashStatus)
        val textViewEndDate = findViewById<TextView>(R.id.textViewEndDate)
        findViewById<TextView>(R.id.textViewNumberOfParticipants)


        if (mchezoId != null) {
            val db = FirebaseFirestore.getInstance()
            val mchezoRef = db.collection("mchezoCollection").document(mchezoId)

            // Retrieve Mchezo details
            mchezoRef.get().addOnSuccessListener { documentSnapshot ->
                if (documentSnapshot.exists()) {
                    val amount = documentSnapshot.getDouble("amount")
                    val period = documentSnapshot.getLong("period")
                    val expectedAmount = documentSnapshot.getDouble("expectedAmount") // Assumes the expected amount per member is stored

                    textViewAmount.text = "Kiasi kwa kila mwanachama: $amount Tsh/="
                    textViewPeriod.text = "Muda kwa siku: $period"
                    textViewExpectedAmount.text = "Kiasi tarajiwa kupokea kwa kila mwanachama: $expectedAmount Tsh/="

                    // Calculate and display the expected end date
                    val expectedEndDate = calculateEndDate(period)
                    textViewEndDate.text = "Siku tarajiwa mchezo kuisha: $expectedEndDate"

                    // Fetch and display cash status
                    fetchCashStatus()


                } else {
                    Toast.makeText(this, "Mchezo haupatikani", Toast.LENGTH_SHORT).show()
                }
            }.addOnFailureListener { e ->
                Toast.makeText(this, "Failed to load Mchezo: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }

    }

    // Fetch user's cash status
    private fun fetchCashStatus() {
        val user = FirebaseAuth.getInstance().currentUser
        if (user != null) {
            val userId = user.uid
            val db = FirebaseFirestore.getInstance()

            // Fetch the user's group from Firestore
            db.collection("users")
                .document(userId)
                .get()
                .addOnSuccessListener { documentSnapshot ->
                    // Retrieve the user's group
                    val userGroup = documentSnapshot.getString("group")

                    if (userGroup != null) {
                        // Query Firestore to count users in the same group
                        db.collection("users")
                            .whereEqualTo("group", userGroup)
                            .get()
                            .addOnSuccessListener { querySnapshot ->
                                // Count the number of participants in the group
                                val numberOfParticipants = querySnapshot.size()

                                // Retrieve Mchezo details to get amount per participant
                                val mchezoId = intent.getStringExtra("mchezoId")
                                if (mchezoId != null) {
                                    val mchezoRef = db.collection("mchezoCollection").document(mchezoId)
                                    mchezoRef.get().addOnSuccessListener { mchezoSnapshot ->
                                        if (mchezoSnapshot.exists()) {
                                            val amount = mchezoSnapshot.getDouble("amount")

                                            if (amount != null) {
                                                // Calculate expected cash per participant
                                                val expectedCash = amount * numberOfParticipants

                                                // Display expected cash
                                                runOnUiThread {
                                                    // Update a TextView or show Toast
                                                    val cashStatusTextView = findViewById<TextView>(R.id.textViewCashStatus)
                                                    cashStatusTextView.text = "Kiasi tarajiwa kupokea kwa kila mwanachama: $expectedCash Tsh/="
                                                    cashStatusTextView.visibility = View.VISIBLE


                                                    val participantTextView = findViewById<TextView>(R.id.textViewNumberOfParticipants)
                                                    participantTextView.text = "Jumla ya wanachama: $numberOfParticipants"
                                                    participantTextView.visibility = View.VISIBLE

                                                    // Optionally, show Toast for expected cash
                                                    Toast.makeText(this, "Expected Cash per Participant: $expectedCash Tsh/=", Toast.LENGTH_SHORT).show()
                                                }
                                            } else {
                                                Toast.makeText(this, "Failed to retrieve amount per participant.", Toast.LENGTH_SHORT).show()
                                            }
                                        } else {
                                            Toast.makeText(this, "Mchezo not found", Toast.LENGTH_SHORT).show()
                                        }
                                    }.addOnFailureListener { e ->
                                        Toast.makeText(this, "Failed to fetch Mchezo details: ${e.message}", Toast.LENGTH_SHORT).show()
                                    }
                                } else {
                                    Toast.makeText(this, "Mchezo ID not provided", Toast.LENGTH_SHORT).show()
                                }
                            }
                            .addOnFailureListener { e ->
                                // Handle failure to query Firestore for participants
                                Toast.makeText(this, "Failed to fetch number of participants: ${e.message}", Toast.LENGTH_SHORT).show()
                            }
                    } else {
                        Toast.makeText(this, "com.example.account.User does not have a group assigned.", Toast.LENGTH_SHORT).show()
                    }
                }
                .addOnFailureListener { e ->
                    // Handle failure to fetch user document
                    Toast.makeText(this, "Failed to fetch user document: ${e.message}", Toast.LENGTH_SHORT).show()
                }
        } else {
            // Handle the case where the current user is null
            Toast.makeText(this, "Current user is null", Toast.LENGTH_SHORT).show()
        }
    }

    // Calculate End Date based on period
    private fun calculateEndDate(period: Long?): String {
        if (period == null) return "Unknown"

        val calendar = Calendar.getInstance()
        calendar.add(Calendar.DAY_OF_YEAR, period.toInt())

        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        return dateFormat.format(calendar.time)
    }
}
