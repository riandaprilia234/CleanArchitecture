package com.rianda.tehkota.ui.owner

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.rianda.tehkota.R
import com.rianda.tehkota.data.local.entity.TransaksiWithDetail
import com.rianda.tehkota.databinding.ItemOwnerTransactionBinding
import com.rianda.tehkota.utils.CurrencyUtils
import com.rianda.tehkota.utils.DateUtils

class OwnerTransactionAdapter(
    private val onTransactionClick: (TransaksiWithDetail) -> Unit
) : ListAdapter<TransaksiWithDetail, OwnerTransactionAdapter.TransactionViewHolder>(DIFF_CALLBACK) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TransactionViewHolder {
        val binding = ItemOwnerTransactionBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return TransactionViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TransactionViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class TransactionViewHolder(
        private val binding: ItemOwnerTransactionBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: TransaksiWithDetail) {
            val context = itemView.context
            val t = item.transaksi

            binding.tvTransactionId.text = "#TK-${t.id_transaksi}"
            binding.tvTransactionTime.text = DateUtils.formatDateTime(t.waktu_transaksi)
            binding.tvTransactionTotal.text = CurrencyUtils.formatRupiah(t.total_tagihan)
            binding.tvPaymentMethodBadge.text = t.metode_bayar

            if (t.metode_bayar.equals("Tunai", ignoreCase = true)) {
                binding.tvPaymentMethodBadge.setTextColor(ContextCompat.getColor(context, R.color.cash_green_dark))
                binding.tvPaymentMethodBadge.setBackgroundColor(ContextCompat.getColor(context, R.color.cash_green_light))
            } else {
                binding.tvPaymentMethodBadge.setTextColor(ContextCompat.getColor(context, R.color.qris_blue_dark))
                binding.tvPaymentMethodBadge.setBackgroundColor(ContextCompat.getColor(context, R.color.qris_blue_light))
            }

            val summaryText = item.details.joinToString(", ") { detailItem ->
                val name = detailItem.menu?.nama_menu ?: "Item"
                "${detailItem.detail.qty}x $name"
            }
            binding.tvItemsSummary.text = if (summaryText.isNotEmpty()) summaryText else "Detail tidak tersedia"

            itemView.setOnClickListener {
                onTransactionClick(item)
            }
        }
    }

    companion object {
        private val DIFF_CALLBACK = object : DiffUtil.ItemCallback<TransaksiWithDetail>() {
            override fun areItemsTheSame(
                oldItem: TransaksiWithDetail,
                newItem: TransaksiWithDetail
            ): Boolean {
                return oldItem.transaksi.id_transaksi == newItem.transaksi.id_transaksi
            }

            override fun areContentsTheSame(
                oldItem: TransaksiWithDetail,
                newItem: TransaksiWithDetail
            ): Boolean {
                return oldItem == newItem
            }
        }
    }
}
