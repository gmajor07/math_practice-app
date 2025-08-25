package com.example.account

import android.app.AlertDialog
import android.app.Dialog
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.fragment.app.DialogFragment
import com.google.firebase.firestore.FirebaseFirestore

class EditProfileDialogFragmentAdmin : DialogFragment() {

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val builder = AlertDialog.Builder(requireActivity())
        val inflater = requireActivity().layoutInflater
        val dialogView = inflater.inflate(R.layout.fragment_edit_profile_admin, null)

        // Find views from inflated layout
        val usernameEditText = dialogView.findViewById<EditText>(R.id.usernameEditText)
        val firstnameEditText = dialogView.findViewById<EditText>(R.id.firstnameEditText)
        val lastnameEditText = dialogView.findViewById<EditText>(R.id.lastnameEditText)
        val phonenumberEditText = dialogView.findViewById<EditText>(R.id.phoneNumberEditText)
        val nidaIdEditText = dialogView.findViewById<EditText>(R.id.nidaIdEditText)
        val saveButton = dialogView.findViewById<Button>(R.id.saveButton)
        val cancelButton = dialogView.findViewById<Button>(R.id.cancelButton)
        val userId: String = requireArguments().getString("userId") ?: ""

        // Fetch user's profile data from Firestore
        val db = FirebaseFirestore.getInstance()
        val userDocument = db.collection("users").document(userId)

        userDocument.get()
            .addOnSuccessListener { document ->
                if (document != null && document.exists()) {
                    val username = document.getString("username")
                    val firstName = document.getString("firstName")
                    val lastName = document.getString("lastName")
                    val phone = document.getString("phone")
                    val nidaId = document.getString("nidaId")

                    usernameEditText.setText(username)
                    firstnameEditText.setText(firstName)
                    lastnameEditText.setText(lastName)
                    phonenumberEditText.setText(phone)
                    nidaIdEditText.setText(nidaId)
                } else {
                    showToast("com.example.account.User profile not found.")
                }
            }
            .addOnFailureListener {
                showToast("Failed to fetch user profile.")
            }

        // Set click listeners for buttons
        saveButton.setOnClickListener {
            // Update user's profile data in Firestore
            val userRef = FirebaseFirestore.getInstance().collection("users").document(userId)
            userRef.update(
                "username", usernameEditText.text.toString(),
                "firstName", firstnameEditText.text.toString(),
                "lastName", lastnameEditText.text.toString(),
                "phone", phonenumberEditText.text.toString(),
                "nidaId", nidaIdEditText.text.toString()
            )
                .addOnSuccessListener {
                    showToast("Profile updated successfully.")
                    // Start the ViewProfileActivity
                    val intent = Intent(requireContext(), ViewProfileActivity::class.java)
                    startActivity(intent)
                    dismiss()
                }
                .addOnFailureListener {
                    showToast("Failed to update profile.")
                }
        }

        cancelButton.setOnClickListener {
            dismiss()
        }

        builder.setView(dialogView)
            .setTitle("Edit Profile")

        return builder.create()
    }

    private fun showToast(message: String) {
        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
    }
}
