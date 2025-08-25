package com.example.account

import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.firestore.FirebaseFirestore

class CompleteActivityAdmin : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_complete_admin)

        // Get the user's ID from the intent extras
        val userId = intent.getStringExtra("userId")

        // Initialize the Spinner for role selection
        val roleSpinner = findViewById<Spinner>(R.id.roleSpinner)

        // Define a list of roles
        val roles = arrayOf("Mwanaume", "Mwanamke", "Mengine")

        // Create an ArrayAdapter using the string array and a default spinner layout
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, roles)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        roleSpinner.adapter = adapter

        // Set click listener for the save button
        val saveButton = findViewById<Button>(R.id.saveButton)
        saveButton.setOnClickListener {
            if (userId != null) {
                continueProfileCompletion(userId)
            } else {
                showToast("com.example.account.User ID not found.")
            }
        }
    }

    private fun continueProfileCompletion(userId: String) {
        val usernameEditText = findViewById<EditText>(R.id.usernameEditText)
        val groupEditText = findViewById<EditText>(R.id.groupEditText)
        val phoneEditText = findViewById<EditText>(R.id.phoneEditText)
        val nidaEditText = findViewById<EditText>(R.id.nidaEditText)
        val firstNameEditText = findViewById<EditText>(R.id.firstNameEditText)
        val lastNameEditText = findViewById<EditText>(R.id.lastNameEditText)

        val username = usernameEditText.text.toString()
        val group = groupEditText.text.toString()
        val phone = phoneEditText.text.toString()
        val nidaId = nidaEditText.text.toString()
        val firstName = firstNameEditText.text.toString()
        val lastName = lastNameEditText.text.toString()

        // Check if any of the required fields is empty
        if (group.isEmpty() || username.isEmpty() || phone.isEmpty() || nidaId.isEmpty() || firstName.isEmpty() || lastName.isEmpty()) {
            showToast("Jaza nafasi zote.")
            return
        }

        // Validate names and group length
        if (firstName.length < 3 || lastName.length < 3) {
            showToast("Majina hayawezi kuwa na herufi chache kuliko tatu.")
            return
        }

        if (group.length < 3) {
            showToast("Kikundi hiki lazima kiwe na herufi tatu au zaidi.")
            return
        }

        // Validate phone number length
        if (phone.length < 10 || !phone.matches("\\d+".toRegex())) {
            showToast("Nambari ya simu lazima iwe na herufi 10 au zaidi na iwe na nambari pekee.")
            return
        }

        // Validate NIDA length
        if (nidaId.length < 20) {
            showToast("NIDA lazima iwe na herufi 20 au zaidi.")
            return
        }

        // Validate name fields do not contain numbers
        if (containsNumbers(firstName) || containsNumbers(lastName)) {
            showToast("Majina hayawezi kuwa na nambari.")
            return
        }

        // Validate phone and NIDA fields do not contain letters
        if (containsLetters(phone) || containsLetters(nidaId)) {
            showToast("Nambari za simu na NIDA hazipaswi kuwa na herufi.")
            return
        }

        val userData = hashMapOf(
            "id" to userId,
            "username" to username,
            "group" to group,
            "phone" to phone,
            "nidaId" to nidaId,
            "cashStatus" to 0,
            "status" to 1,
            "firstName" to firstName,
            "lastName" to lastName,
            "role" to "Msimamizi"
        )

        val db = FirebaseFirestore.getInstance()
        db.collection("users")
            .document(userId)
            .set(userData)
            .addOnSuccessListener {
                showToast("Profaili imehifadhiwa vizuri!")

                val groupData = hashMapOf(
                    "userId" to userId,
                    "group" to group
                )
                db.collection("groups")
                    .add(groupData)
                    .addOnSuccessListener {
                        // Success
                    }
                    .addOnFailureListener {
                        showToast("Failed to save profile. Please try again.")
                    }

                val sharedPreferences = getSharedPreferences("USER_DATA", MODE_PRIVATE)
                val editor = sharedPreferences.edit()
                editor.putString("USER_GROUP", group)
                editor.putString("USER_ID", userId)
                editor.apply()

                // Clear the EditText fields after successful save
                clearEditTextFields()

                // Navigate to HomeAdminPageActivity
                val intent = Intent(this, HomeAdminPageActivity::class.java)
                intent.putExtra("userId", userId)
                startActivity(intent)
                finish() // Finish the current activity
            }
            .addOnFailureListener {
                showToast("Failed to save profile. Please try again.")
            }
    }

    private fun containsNumbers(str: String): Boolean {
        return str.matches(".*\\d.*".toRegex())
    }

    private fun containsLetters(str: String): Boolean {
        return str.matches(".*[a-zA-Z].*".toRegex())
    }


    private fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    private fun clearEditTextFields() {
        findViewById<EditText>(R.id.usernameEditText)?.setText("")
        findViewById<EditText>(R.id.groupEditText)?.setText("")
        findViewById<EditText>(R.id.phoneEditText)?.setText("")
        findViewById<EditText>(R.id.nidaEditText)?.setText("")
        findViewById<EditText>(R.id.firstNameEditText)?.setText("")
        findViewById<EditText>(R.id.lastNameEditText)?.setText("")
    }
}
