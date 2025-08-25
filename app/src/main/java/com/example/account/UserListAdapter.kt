package com.example.account

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.TextView
import com.google.firebase.auth.FirebaseAuth

class UserListAdapter(context: Context, private val users: List<User>) :
    ArrayAdapter<User>(context, 0, users) {

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        var itemView = convertView
        if (itemView == null) {
            itemView = LayoutInflater.from(context).inflate(R.layout.user_list_item, parent, false)
        }

        val currentUser = getItem(position)

        val textViewSerialNumber = itemView!!.findViewById<TextView>(R.id.textViewSerialNumber)
        val textViewUserName = itemView.findViewById<TextView>(R.id.textViewUserName)
        val textViewUserPhone = itemView.findViewById<TextView>(R.id.textViewUserPhone)

        // Set serial number
        textViewSerialNumber.text = "${position + 1}" // Add 1 to position to start from 1

        // Check if currentUser is the current user
        if (currentUser?.id == FirebaseAuth.getInstance().currentUser?.uid) {
            textViewUserName.text = "Me"
        } else {
            // Set user details to TextViews
            textViewUserName.text = currentUser?.firstName?.replaceFirstChar { it.uppercase() } + " " + currentUser?.lastName?.replaceFirstChar { it.uppercase() }
        }

        textViewUserPhone.text = currentUser?.phone

        return itemView
    }

    override fun getCount(): Int {
        // Ensure that the current user is at the top of the list
        val currentUser = FirebaseAuth.getInstance().currentUser
        return if (currentUser != null && users.isNotEmpty()) {
            // Find the position of the current user in the list
            val currentUserPosition = users.indexOfFirst { it.id == currentUser.uid }
            // Move the current user to the top of the list if found
            if (currentUserPosition != -1) {
                1 + super.getCount() - 1
            } else {
                super.getCount()
            }
        } else {
            super.getCount()
        }
    }
}

