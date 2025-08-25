package com.example.account

import Mchezo
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
class MchezoAdapter(
    private val mchezos: List<Mchezo>,
    private val onMchezoClick: (String) -> Unit
) : RecyclerView.Adapter<MchezoAdapter.MchezoViewHolder>() {

    class MchezoViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val textViewAmount: TextView = itemView.findViewById(R.id.textViewAmount)
        val textViewPeriod: TextView = itemView.findViewById(R.id.textViewPeriod)
        val textViewStatus: TextView = itemView.findViewById(R.id.textViewStatus)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MchezoViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_mchezo, parent, false)
        return MchezoViewHolder(view)
    }

    override fun onBindViewHolder(holder: MchezoViewHolder, position: Int) {
        val mchezo = mchezos[position]

        holder.textViewAmount.text = "Kiasi: ${mchezo.amount} Tsh/="
        holder.textViewPeriod.text = "Muda: ${convertDaysToReadableFormat(mchezo.period)}"

        if (mchezo.status == "started") {
            holder.textViewStatus.visibility = View.VISIBLE
            holder.textViewStatus.text = "Status: Active"
        } else {
            holder.textViewStatus.visibility = View.GONE
        }

        holder.itemView.setOnClickListener {
            onMchezoClick(mchezo.id) // Trigger the click action
        }
    }

    override fun getItemCount() = mchezos.size

    private fun convertDaysToReadableFormat(days: Int): String {
        return when {
            days >= 30 -> {
                val months = days / 30
                val remainingDays = days % 30
                if (remainingDays == 0) "$months Miezi" else "$months Miezi, $remainingDays Siku"
            }
            days >= 7 -> {
                val weeks = days / 7
                val remainingDays = days % 7
                if (remainingDays == 0) "$weeks Wiki" else "$weeks Wiki, $remainingDays Siku"
            }
            else -> "$days Siku"
        }
    }
}
