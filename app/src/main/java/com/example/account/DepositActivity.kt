package com.example.account

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FieldValue

class DepositActivity : AppCompatActivity() {
    private lateinit var spinnerPaymentMethod: Spinner
    private lateinit var editTextAmount: EditText
    private lateinit var textViewAdminPhone: TextView // Add this line

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_deposit)

        // Initialize Mobile Ads SDK
        MobileAds.initialize(this)

        // Initialize UI elements
        val backButton = findViewById<ImageView>(R.id.backButton)
        backButton.setOnClickListener { onBackPressed() }

        editTextAmount = findViewById(R.id.editTextAmount)
        val buttonDeposit = findViewById<Button>(R.id.buttonDeposit)
        spinnerPaymentMethod = findViewById(R.id.spinnerPaymentMethod)
        textViewAdminPhone = findViewById(R.id.textViewAdminPhone) // Initialize TextView for Admin's phone number

        buttonDeposit.setOnClickListener {
            makeDeposit()
        }

        // Fetch and display the admin's phone number
        fetchAdminPhoneNumber()
    }

    private fun makeDeposit() {
        val user = FirebaseAuth.getInstance().currentUser
        val amountText = editTextAmount.text.toString()
        val amount = amountText.toDoubleOrNull()
        val selectedPaymentMethod = spinnerPaymentMethod.selectedItem.toString()

        if (user == null) {
            showToast("You must be logged in to make a deposit.")
            return
        }

        // Check if the user has completed their profile
        checkProfileCompletion(user.uid) { hasCompletedProfile ->
            if (hasCompletedProfile) {
                if (amount != null) {
                    if (amount < 50) {
                        showToast("Kiasi cha chini ni 50")
                        return@checkProfileCompletion
                    }

                    val db = FirebaseFirestore.getInstance()
                    val depositData = hashMapOf(
                        "userId" to user.uid,
                        "amount" to amount,
                        "paymentMethod" to selectedPaymentMethod,
                        "timestamp" to FieldValue.serverTimestamp()
                    )

                    // Add a new document with a generated ID
                    db.collection("deposits")
                        .add(depositData)
                        .addOnSuccessListener {
                            showToast("Umefanikiwa kuweka pesa!")
                            editTextAmount.setText("")
                        }
                        .addOnFailureListener {
                            showToast("Deposit failed. Please try again.")
                        }
                } else {
                    showToast("Invalid input. Please try again.")
                }
            } else {
                showToast("Tafadhali kamilisha usajili kwanza.")
                val intent = Intent(this, RoleSelectionActivity::class.java)
                intent.putExtra("userId", user.uid)
                startActivity(intent)
            }
        }
    }

    private fun fetchAdminPhoneNumber() {
        val user = FirebaseAuth.getInstance().currentUser
        if (user != null) {
            val userId = user.uid
            val db = FirebaseFirestore.getInstance()
            val userDocRef = db.collection("users").document(userId)

            userDocRef.get()
                .addOnSuccessListener { document ->
                    val userGroup = document?.getString("group")
                    if (userGroup != null) {
                        // Query to find the admin in the user's group
                        db.collection("users")
                            .whereEqualTo("group", userGroup)
                            .whereEqualTo("role", "Msimamizi")
                            .get()
                            .addOnSuccessListener { querySnapshot ->
                                if (!querySnapshot.isEmpty) {
                                    val adminDoc = querySnapshot.documents.firstOrNull()
                                    val adminPhone = adminDoc?.getString("phone")
                                    textViewAdminPhone.text = "Namba ya Msimamizi: $adminPhone"
                                } else {
                                    textViewAdminPhone.text = "No admin found for this group."
                                }
                            }
                            .addOnFailureListener { exception ->
                                textViewAdminPhone.text = "Failed to fetch admin phone: ${exception.message}"
                            }
                    } else {
                        textViewAdminPhone.text = "com.example.account.User group not found."
                    }
                }
                .addOnFailureListener { exception ->
                    textViewAdminPhone.text = "Failed to fetch user group: ${exception.message}"
                }
        } else {
            textViewAdminPhone.text = "Current user is null"
        }
    }

    private fun checkProfileCompletion(userId: String, completion: (Boolean) -> Unit) {
        val db = FirebaseFirestore.getInstance()
        val userDocument = db.collection("users").document(userId)

        userDocument.get()
            .addOnSuccessListener { document ->
                val id = document?.getString("id")
                completion(!id.isNullOrEmpty())
            }
            .addOnFailureListener {
                completion(false)
            }
    }

    private fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }



}
