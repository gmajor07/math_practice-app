package com.example.account

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatButton
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.util.Date

class SetMchezoActivity : AppCompatActivity() {

    private lateinit var amountEditText: EditText
    private lateinit var editTextNumber: EditText
    private lateinit var spinnerDuration: Spinner
    private lateinit var startMchezoButton: Button
    private lateinit var spinnerReleaseMode: Spinner
    private lateinit var spinnerAutoOptions: Spinner

    private lateinit var viewMchezoButton: AppCompatButton // Declare the button


    // Convert duration to days based on selected unit
    private fun convertDurationToDays(period: Int, unit: String): Int {
        return when (unit) {
            "Siku" -> period
            "Wiki" -> period * 7
            "Miezi" -> period * 30 // Approximate months as 30 days
            else -> period
        }
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_set_mchezo)

        // Initialize UI elements
        amountEditText = findViewById(R.id.amountEditText)
        editTextNumber = findViewById(R.id.editTextNumber)
        spinnerDuration = findViewById(R.id.spinnerDuration)
        spinnerReleaseMode = findViewById(R.id.spinnerReleaseMode)
        spinnerAutoOptions = findViewById(R.id.spinnerAutoOptions)
        startMchezoButton = findViewById(R.id.startMchezoButton)
        viewMchezoButton = findViewById(R.id.view_mchezo_button)

        // Populate spinnerDuration with duration units
        val durationUnits = arrayOf("Siku", "Wiki", "Miezi")
        spinnerDuration.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, durationUnits)

        // Populate spinnerReleaseMode
        val releaseModes = arrayOf("Manual", "Auto")
        spinnerReleaseMode.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, releaseModes)

        viewMchezoButton.setOnClickListener {
            val user = FirebaseAuth.getInstance().currentUser
            if (user != null) {
                val intent = Intent(this, ViewMchezoActivity::class.java)
                intent.putExtra("userId", user.uid) // Pass userId to the next activity
                startActivity(intent)
            } else {
                Toast.makeText(this, "User not authenticated. Please log in.", Toast.LENGTH_SHORT).show()
                // Redirect to login or authentication screen if necessary
            }
        }


        // Show or hide spinnerAutoOptions based on selection
        spinnerReleaseMode.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                if (releaseModes[position] == "Auto") {
                    spinnerAutoOptions.visibility = View.VISIBLE
                    val autoOptions = arrayOf("Alphabetical", "Reverse Alphabetical", "Rotating")
                    spinnerAutoOptions.adapter = ArrayAdapter(this@SetMchezoActivity, android.R.layout.simple_spinner_dropdown_item, autoOptions)
                } else {
                    spinnerAutoOptions.visibility = View.GONE
                }
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {
                // Do nothing
            }
        }

        // Set up startMchezoButton click listener
        startMchezoButton.setOnClickListener {
            val amount = amountEditText.text.toString().toDoubleOrNull()
            val period = editTextNumber.text.toString().toIntOrNull()
            val releaseMode = spinnerReleaseMode.selectedItem.toString()
            val autoOption = if (releaseMode == "Auto" && spinnerAutoOptions.selectedItem != null) {
                spinnerAutoOptions.selectedItem.toString()
            } else {
                "None"
            }
            val durationUnit = spinnerDuration.selectedItem.toString()

            if (amount == null) {
                Toast.makeText(this, "Please enter a valid amount", Toast.LENGTH_SHORT).show()
            } else if (period == null) {
                Toast.makeText(this, "Please enter a valid period", Toast.LENGTH_SHORT).show()
            } else {
                val convertedPeriod = convertDurationToDays(period, durationUnit)
                startMchezo(amount, convertedPeriod, releaseMode, autoOption)
            }
        }
    }


    private fun startMchezo(amount: Double, period: Int, releaseMode: String, autoOption: String) {
        val auth = FirebaseAuth.getInstance()
        val db = FirebaseFirestore.getInstance()

        val userId = auth.currentUser?.uid

        if (userId != null) {
            // Retrieve user data from Firestore
            db.collection("users").document(userId)
                .get()
                .addOnSuccessListener { documentSnapshot ->
                    if (documentSnapshot.exists()) {
                        val userGroup = documentSnapshot.getString("group")
                        if (userGroup != null) {
                            // User group found, create Mchezo in Firestore
                            val mchezoData = hashMapOf(
                                "userId" to userId,
                                "group" to userGroup,
                                "amount" to amount,
                                "period" to period,
                                "releaseMode" to releaseMode,
                                "autoOption" to autoOption,
                                "createdDate" to Date() // Set the current date and time

                            )
                            db.collection("mchezoCollection")
                                .add(mchezoData)
                                .addOnSuccessListener { documentReference ->
                                    Toast.makeText(this, "Mchezo umetengenezwa kikamilifu!", Toast.LENGTH_SHORT).show()
                                    clearInputFields()
                                    // Pass the document ID or other necessary data
                                    intent.putExtra("Mchezo_ID", documentReference.id)
                                    startActivity(intent)
                                    finish()  // Optional: Finish the current activity
                                }
                                .addOnFailureListener { e ->
                                    // Handle failure to create Mchezo
                                    Toast.makeText(this, "Failed to create Mchezo. Please try again.", Toast.LENGTH_SHORT).show()
                                }
                        } else {
                            // User group not found in Firestore
                            Toast.makeText(this, "User group not found", Toast.LENGTH_SHORT).show()
                        }
                    } else {
                        // Document does not exist
                        Toast.makeText(this, "User data not found", Toast.LENGTH_SHORT).show()
                    }
                }
                .addOnFailureListener { e ->
                    // Handle failure to retrieve user data
                    Toast.makeText(this, "Failed to retrieve user data", Toast.LENGTH_SHORT).show()
                }
        } else {
            // User not authenticated
            Toast.makeText(this, "User not authenticated", Toast.LENGTH_SHORT).show()
        }
    }



    // Function to clear the input fields after successful completion
    private fun clearInputFields() {
        amountEditText.setText("")
        editTextNumber.setText("")
        spinnerDuration.setSelection(0)
        spinnerReleaseMode.setSelection(0)
        spinnerAutoOptions.setSelection(0)
    }
}
