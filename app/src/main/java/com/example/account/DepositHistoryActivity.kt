package com.example.account

import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class DepositHistoryActivity : AppCompatActivity() {

    private val userId: String by lazy {
        intent.getStringExtra("userId") ?: ""
    }

    private val depositList = mutableListOf<Deposit>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_deposit_history)

        // Initialize and set the header text
        val headerTextView = findViewById<TextView>(R.id.textViewHeader)
        headerTextView.text = getString(R.string.my_deposit_history)

        // Fetch and display deposit history for the user with the provided userId
        fetchAndDisplayDepositHistory()
    }

    private fun fetchReceivedCash() {
        val user = FirebaseAuth.getInstance().currentUser
        if (user != null) {
            val userId = user.uid
            val db = FirebaseFirestore.getInstance()

            // Query the "users" collection for the user's cash status and calculate the expected amount
            db.collection("users").document(userId).get()
                .addOnSuccessListener { documentSnapshot ->
                    if (documentSnapshot.exists()) {
                        // Retrieve the user's cash status
                        val cashStatus = documentSnapshot.getLong("cashStatus") ?: 0

                        // Retrieve other relevant fields for the calculation (e.g., contribution, total members)
                        val contribution = documentSnapshot.getDouble("contribution") ?: 0.0
                        val totalMembers = documentSnapshot.getLong("totalMembers") ?: 1L
                        val expectedAmount = contribution * totalMembers

                        // Display the user's cash status and expected amount
                        val expectedAmountTextView = findViewById<TextView>(R.id.textViewExpectedAmount)
                        expectedAmountTextView?.let {
                            it.visibility = View.VISIBLE
                            it.text = "Expected Amount: $cashStatus"
                        }
                    } else {
                        Toast.makeText(this, "No user data found", Toast.LENGTH_SHORT).show()
                    }
                }
                .addOnFailureListener { e ->
                    // Handle failure to retrieve the user's cash status
                    Toast.makeText(this, "Failed to fetch cash status: ${e.message}", Toast.LENGTH_SHORT).show()
                }
        } else {
            // Handle the case where the current user is null
            Toast.makeText(this, "Current user is null", Toast.LENGTH_SHORT).show()
        }
    }

    private fun fetchAndDisplayDepositHistory() {
        val db = FirebaseFirestore.getInstance()

        db.collection("deposits")
            .whereEqualTo("userId", userId)
            .get()
            .addOnSuccessListener { querySnapshot ->
                depositList.clear() // Clear previous data
                for (document in querySnapshot) {
                    val amount = document.getDouble("amount")
                    val paymentMethod = document.getString("paymentMethod")
                    val timestamp = document.getTimestamp("timestamp")

                    val deposit = Deposit(amount, timestamp, paymentMethod)
                    depositList.add(deposit)
                }

                // Calculate the total deposit amount and interest
                var totalDepositAmount = 0.0
                for (deposit in depositList) {
                    totalDepositAmount += deposit.amount ?: 0.0
                }

                val formattedTotalDeposit = String.format("%.2f", totalDepositAmount)
                val totalDepositTextView = findViewById<TextView>(R.id.textViewTotalDeposit)
                val totalDepositText = getString(R.string.total_deposit_amount, formattedTotalDeposit)
                totalDepositTextView.text = totalDepositText

                val recyclerView = findViewById<RecyclerView>(R.id.recyclerViewDepositHistory)
                val adapter = DepositAdapter(depositList)
                recyclerView.layoutManager = LinearLayoutManager(this)
                recyclerView.adapter = adapter

                if (depositList.isEmpty()) {
                    val noHistoryMessage = "Hukufanya muamala wowote."
                    val noHistoryTextView = findViewById<TextView>(R.id.textViewNoHistory)
                    noHistoryTextView.text = noHistoryMessage
                    noHistoryTextView.visibility = View.VISIBLE
                } else {
                    // Fetch and display the user's cash status only if deposit history is found
                    fetchReceivedCash()
                }
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Imeshindwa kupata historia ya muamala: $e", Toast.LENGTH_SHORT).show()
            }
    }
}
