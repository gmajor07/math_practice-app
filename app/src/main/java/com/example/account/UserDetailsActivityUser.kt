package com.example.account

import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class UserDetailsActivityUser : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_user_details_user)

        // Initialize UI elements
        val backButton = findViewById<ImageView>(R.id.backButton)
        backButton.setOnClickListener { onBackPressed() }

        // Retrieve user object from intent extras
        val user = intent.getParcelableExtra<User>("USER_EXTRA")

        // Display user details in TextViews
        val textViewUserName = findViewById<TextView>(R.id.textViewUserName)
        val textViewFirstName = findViewById<TextView>(R.id.textViewFirstName)
        val textViewLastName = findViewById<TextView>(R.id.textViewLastName)
        val textViewGender = findViewById<TextView>(R.id.textViewGender)
        val textViewNidaId = findViewById<TextView>(R.id.textViewNidaId)
        val textViewPhone = findViewById<TextView>(R.id.textViewPhone)
        val textViewRole = findViewById<TextView>(R.id.textViewRole)

        textViewUserName.text = "${user?.username}"
        textViewFirstName.text = "First Name: ${user?.firstName?.replaceFirstChar { it.uppercase() }}"
        textViewLastName.text = "Last Name: ${user?.lastName?.replaceFirstChar { it.uppercase() }}"
        textViewGender.text = "Gender: ${user?.gender}"
        textViewNidaId.text = "NIDA ID: ${user?.nidaId}"
        textViewPhone.text = "Phone: ${user?.phone}"
        textViewRole.text = "Role: ${user?.role}"

    }
}
