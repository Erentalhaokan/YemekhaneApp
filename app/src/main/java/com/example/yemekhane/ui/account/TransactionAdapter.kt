package com.example.yemekhane.ui.account

import com.example.yemekhane.R
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.yemekhane.data.Transaction
import com.example.yemekhane.databinding.ItemTransactionBinding
import java.util.Locale

class TransactionAdapter(
    private val transactions: List<Transaction>
) : RecyclerView.Adapter<TransactionAdapter.TransactionViewHolder>() {

    inner class TransactionViewHolder(val binding: ItemTransactionBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TransactionViewHolder {
        val binding = ItemTransactionBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return TransactionViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TransactionViewHolder, position: Int) {
        val tx = transactions[position]
        holder.binding.txDescription.text = tx.description
        holder.binding.txDate.text = tx.date

        val sign = if (tx.amount >= 0) "+" else ""
        holder.binding.txAmount.text = String.format(Locale("tr"), "%s%.2f\u00A0₺", sign, tx.amount)
        holder.binding.txAmount.setTextColor(
            if (tx.amount >= 0) androidx.core.content.ContextCompat.getColor(holder.itemView.context, R.color.occupancy_quiet)
            else androidx.core.content.ContextCompat.getColor(holder.itemView.context, R.color.occupancy_busy)
        )
    }

    override fun getItemCount(): Int = transactions.size
}
