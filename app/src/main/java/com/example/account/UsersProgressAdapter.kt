package com.example.account

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView

class UsersProgressAdapter(private val users: List<User>) : RecyclerView.Adapter<UsersProgressAdapter.UserViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UserViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_user_progress, parent, false)
        return UserViewHolder(view)
    }

    override fun onBindViewHolder(holder: UserViewHolder, position: Int) {
        val user = users[position]
        holder.bind(user)
    }
    

    override fun getItemCount(): Int = users.size

    inner class UserViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val textViewUsername: TextView = itemView.findViewById(R.id.textViewUsername)
        private val textViewCashStatus: TextView = itemView.findViewById(R.id.textViewCashStatus)
        private val textViewReceivedStatus: TextView = itemView.findViewById(R.id.textViewReceivedStatus) // New TextView

        fun bind(user: User) {
            textViewUsername.text = user.username
            textViewCashStatus.text = "Cash Status: ${user.cashStatus} Tsh"

            // Check received status and update text and color
            if (user.receivedStatus) {
                textViewReceivedStatus.text = "Status: Received"
                textViewReceivedStatus.setTextColor(ContextCompat.getColor(itemView.context, android.R.color.holo_green_dark))
            } else {
                textViewReceivedStatus.text = "Status: Pending"
                textViewReceivedStatus.setTextColor(ContextCompat.getColor(itemView.context, android.R.color.holo_red_dark))
            }
        }
    }
}
