package com.example.account
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.Timestamp
import java.text.SimpleDateFormat
import java.util.Locale

class DepositAdapter(private val depositList: List<Deposit>) :
    RecyclerView.Adapter<DepositAdapter.ViewHolder>() {

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val amountTextView: TextView = itemView.findViewById(R.id.textViewAmount)
        val timestampTextView: TextView = itemView.findViewById(R.id.textViewTimestamp)
        val methodTextView: TextView = itemView.findViewById(R.id.textViewMethod)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val itemView = LayoutInflater.from(parent.context).inflate(R.layout.item_deposit_history, parent, false)
        return ViewHolder(itemView)
    }


    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val deposit = depositList[position]

        holder.amountTextView.text = "Amount: ${deposit.amount} Tsh"
        holder.methodTextView.text = "Payment Method: ${deposit.paymentMethod}"
        holder.timestampTextView.text = "Time: ${formatTimestamp(deposit.timestamp)}"
    }



    fun getTotalDepositAmount(): Double {
        return depositList.sumOf { it.amount ?: 0.0 }
    }

    override fun getItemCount(): Int {
        return depositList.size
    }

    private fun formatTimestamp(timestamp: Timestamp?): String {
        val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
        return timestamp?.let { dateFormat.format(it.toDate()) } ?: "N/A"
    }
}
