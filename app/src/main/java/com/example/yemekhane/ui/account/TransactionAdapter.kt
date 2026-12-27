package com.example.yemekhane.ui.account

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.yemekhane.R
import com.example.yemekhane.data.Transaction
import com.example.yemekhane.data.uiLocale
import com.example.yemekhane.databinding.ItemTransactionBinding
import java.time.format.DateTimeFormatter

internal class TransactionAdapter : ListAdapter<Transaction, TransactionAdapter.Holder>(diff) {

    class Holder(val binding: ItemTransactionBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        Holder(ItemTransactionBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val tx = getItem(position)
        val context = holder.binding.root.context
        holder.binding.txDescription.setText(if (tx.kind == Transaction.Kind.TOP_UP) R.string.tx_top_up else R.string.tx_meal)
        holder.binding.txDate.text = tx.date.format(DateTimeFormatter.ofPattern("d MMM uuuu", context.uiLocale))

        val incoming = tx.amountKurus >= 0
        holder.binding.txAmount.text = (if (incoming) "+" else "") + context.formatLira(tx.amountKurus)
        holder.binding.txAmount.setTextColor(
            ContextCompat.getColor(context, if (incoming) R.color.occupancy_quiet else R.color.occupancy_busy)
        )
    }

    private companion object {
        val diff = object : DiffUtil.ItemCallback<Transaction>() {
            override fun areItemsTheSame(a: Transaction, b: Transaction) = a.id == b.id
            override fun areContentsTheSame(a: Transaction, b: Transaction) = a == b
        }
    }
}
