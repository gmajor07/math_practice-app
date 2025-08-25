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

class CompleteProfileUser : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_complete_profile_user)

        // Initialize UI elements
        val genderSpinner = findViewById<Spinner>(R.id.genderSpinner)
        val saveButton = findViewById<Button>(R.id.saveButton)

        // Define a list of genders
        val genders = arrayOf("Mwanaume", "Mwanamke", "Mengine")

        // Create an ArrayAdapter for the gender Spinner
        val genderAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, genders)
        genderAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        genderSpinner.adapter = genderAdapter

        // Populate the group Spinner
        fetchGroupsAndPopulateSpinner()
        // Migrate existing users to multiple group support
        migrateToMultipleGroups()


        // Set click listener for the save button
        saveButton.setOnClickListener {
            val userId = intent.getStringExtra("userId")
            if (userId != null) {
                continueProfileCompletion(userId)
            } else {
                showToast("com.example.account.User ID not found.")
            }
        }
    }

    // Centralized function for migrating single group to multiple groups
    private fun migrateUserToMultipleGroups(userId: String, currentGroup: String) {
        val db = FirebaseFirestore.getInstance()
        val groupsArray = arrayListOf(currentGroup) // Convert single group to array

        // Update the user document with the new groups array
        db.collection("users").document(userId)
            .update("groups", groupsArray)
            .addOnSuccessListener {
                println("User $userId updated with multiple group support.")
            }
            .addOnFailureListener { e ->
                println("Error updating user $userId: ${e.message}")
            }
    }

    // Function to trigger the migration for all users
    fun migrateToMultipleGroups() {
        val db = FirebaseFirestore.getInstance()

        db.collection("users").get()
            .addOnSuccessListener { documents ->
                for (document in documents) {
                    val userId = document.id
                    val currentGroup = document.getString("group") // Get the single group

                    // If user has a group field, convert it to an array and update
                    if (currentGroup != null) {
                        migrateUserToMultipleGroups(userId, currentGroup)
                    }
                }
            }
            .addOnFailureListener { e ->
                println("Error fetching users: ${e.message}")
            }
    }


    // Function to fetch groups from Firestore and populate the group Spinner
    private fun fetchGroupsAndPopulateSpinner() {
        val db = FirebaseFirestore.getInstance()

        // Query the groups collection to get all documents
        db.collection("groups")
            .get()
            .addOnSuccessListener { documents ->
                val groupNames = ArrayList<String>()
                for (document in documents) {
                    val groupName = document.getString("group")
                    if (groupName != null) {
                        groupNames.add(groupName)
                    }
                }
                val spinner = findViewById<Spinner>(R.id.groupSpinner)
                val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, groupNames)
                adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                spinner.adapter = adapter
            }
            .addOnFailureListener { exception ->
                Toast.makeText(this, "Failed to fetch groups: ${exception.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun continueProfileCompletion(userId: String) {
        val usernameEditText = findViewById<EditText>(R.id.usernameEditText)
        val phoneEditText = findViewById<EditText>(R.id.phoneEditText)
        val nidaEditText = findViewById<EditText>(R.id.nidaEditText)
        val firstNameEditText = findViewById<EditText>(R.id.firstNameEditText)
        val lastNameEditText = findViewById<EditText>(R.id.lastNameEditText)
        val groupSpinner = findViewById<Spinner>(R.id.groupSpinner)
        val genderSpinner = findViewById<Spinner>(R.id.genderSpinner)

        val username = usernameEditText.text.toString()
        val firstName = firstNameEditText.text.toString()
        val lastName = lastNameEditText.text.toString()
        val phone = phoneEditText.text.toString()
        val nidaId = nidaEditText.text.toString()
        val selectedGroup = groupSpinner.selectedItem?.toString()
        val selectedGender = genderSpinner.selectedItem.toString()

        // Validate inputs
        if (username.isEmpty() || firstName.isEmpty() || lastName.isEmpty() ||
            phone.isEmpty() || nidaId.isEmpty() || selectedGender.isEmpty()) {
            Toast.makeText(this, "Jaza nafasi zote.", Toast.LENGTH_SHORT).show()
            return
        }

        // Validate names and group length
        if (firstName.length < 3 || lastName.length < 3) {
            Toast.makeText(this, "Majina hayawezi kuwa na herufi chache kuliko tatu.", Toast.LENGTH_SHORT).show()
            return
        }

        if (selectedGroup.isNullOrEmpty() || selectedGroup.length < 3) {
            Toast.makeText(this, "Kikundi hiki lazima kiwe na herufi tatu au zaidi.", Toast.LENGTH_SHORT).show()
            return
        }

        // Validate phone number length and format
        if (phone.length < 10 || !phone.matches("\\d+".toRegex())) {
            Toast.makeText(this, "Nambari ya simu lazima iwe na herufi 10 au zaidi na iwe na nambari pekee.", Toast.LENGTH_SHORT).show()
            return
        }

        // Validate NIDA length
        if (nidaId.length < 20) {
            Toast.makeText(this, "NIDA lazima iwe na herufi 20 au zaidi.", Toast.LENGTH_SHORT).show()
            return
        }

        // Validate name fields do not contain numbers
        if (containsNumbers(firstName) || containsNumbers(lastName)) {
            Toast.makeText(this, "Majina hayawezi kuwa na nambari.", Toast.LENGTH_SHORT).show()
            return
        }

        // Validate phone and NIDA fields do not contain letters
        if (containsLetters(phone) || containsLetters(nidaId)) {
            Toast.makeText(this, "Nambari za simu na NIDA hazipaswi kuwa na herufi.", Toast.LENGTH_SHORT).show()
            return
        }

        val role = "Mwanachama"
        val status = 0
        val cashStatus = 0

        val userData = hashMapOf(
            "id" to userId,
            "username" to username,
            "firstName" to firstName,
            "lastName" to lastName,
            "phone" to phone,
            "nidaId" to nidaId,
            "role" to role,
            "cashStatus" to cashStatus,
            "status" to status,
            "groups" to arrayListOf(selectedGroup), // Store group as an array for multiple group support
            "gender" to selectedGender,
        )

        FirebaseFirestore.getInstance().collection("users")
            .document(userId)
            .set(userData)
            .addOnSuccessListener {
                Toast.makeText(this, "Umefanikiwa kukamilisha profaili yako", Toast.LENGTH_SHORT).show()
                clearEditTextFields()
                checkProfileCompletion(userId)

                val sharedPreferences = getSharedPreferences("USER_DATA", MODE_PRIVATE)
                val editor = sharedPreferences.edit()
                editor.putString("USER_GROUP", selectedGroup)
                editor.putString("USER_ID", userId)
                editor.apply()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Failed to save profile: ${e.message}", Toast.LENGTH_SHORT).show()
            }


        FirebaseFirestore.getInstance().collection("users")
            .document(userId)
            .set(userData)
            .addOnSuccessListener {
                Toast.makeText(this, "Umefanikiwa kukamilisha profaili yako", Toast.LENGTH_SHORT).show()
                clearEditTextFields()
                checkProfileCompletion(userId)

                val sharedPreferences = getSharedPreferences("USER_DATA", MODE_PRIVATE)
                val editor = sharedPreferences.edit()
                editor.putString("USER_GROUP", selectedGroup)
                editor.putString("USER_ID", userId)
                editor.apply()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Failed to save profile: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun containsNumbers(str: String): Boolean {
        return str.matches(".*\\d.*".toRegex())
    }

    private fun containsLetters(str: String): Boolean {
        return str.matches(".*[a-zA-Z].*".toRegex())
    }


    private fun clearEditTextFields() {
        findViewById<EditText>(R.id.usernameEditText)?.setText("")
        findViewById<EditText>(R.id.phoneEditText)?.setText("")
        findViewById<EditText>(R.id.nidaEditText)?.setText("")
        findViewById<EditText>(R.id.firstNameEditText)?.setText("")
        findViewById<EditText>(R.id.lastNameEditText)?.setText("")
    }

    private fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    private fun checkProfileCompletion(userId: String?) {
        if (userId == null) {
            showToast("Tafadhali maliza usajili kuendelea")
            return
        }

        val db = FirebaseFirestore.getInstance()
        val userDocument = db.collection("users").document(userId)

        userDocument.get()
            .addOnSuccessListener { document ->
                if (document != null && document.exists()) {
                    val isProfileComplete = document.getBoolean("profileComplete") ?: false
                    if (isProfileComplete) {
                        val intent = Intent(this, HomePageActivity::class.java)
                        intent.putExtra("userId", userId)
                        startActivity(intent)
                        finish() // Finish current activity
                    } else {
                        showToast("Tafadhali kamilisha profaili yako")
                    }
                } else {
                    showToast("Profile not found.")
                }
            }
            .addOnFailureListener {
                showToast("Failed to fetch user profile.")
            }
    }



}
