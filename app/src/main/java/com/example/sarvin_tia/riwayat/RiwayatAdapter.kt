package com.example.sarvin_tia.riwayat

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.sarvin_tia.R
import com.example.sarvin_tia.data.entity.Riwayat
import com.example.sarvin_tia.data.entity.gambarResId
import com.example.sarvin_tia.databinding.ItemRiwayatBinding

class RiwayatAdapter(
    private var data: List<Riwayat>,
    private val onItemClick: (Riwayat) -> Unit,
    private val onItemLongClick: (Riwayat) -> Unit
) : RecyclerView.Adapter<RiwayatAdapter.RiwayatViewHolder>() {

    class RiwayatViewHolder(val binding: ItemRiwayatBinding) : RecyclerView.ViewHolder(binding.root)

    // Dipanggil setelah data dari database berubah
    fun submitList(dataBaru: List<Riwayat>) {
        data = dataBaru
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RiwayatViewHolder {
        val binding = ItemRiwayatBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return RiwayatViewHolder(binding)
    }

    override fun onBindViewHolder(holder: RiwayatViewHolder, position: Int) {
        val item = data[position]
        val b = holder.binding
        val context = holder.itemView.context

        b.imgRiwayat.setImageResource(item.gambarResId(context))
        b.tvNamaRiwayat.text = item.nama
        b.tvInfoRiwayat.text = "${item.waktu} • ${item.durasiDetik} dtk"

        if (item.selesai) {
            // Latihan selesai: XP dihitung
            b.tvXpRiwayat.text = if (item.selesai) "+${item.xp} XP" else "0 XP"
            b.tvXpRiwayat.setBackgroundResource(R.drawable.bg_pill_xp)
            b.tvXpRiwayat.setTextColor(ContextCompat.getColor(context, R.color.primary_blue))
            b.tvStatusRiwayat.text = "Selesai"
            b.tvStatusRiwayat.setTextColor(ContextCompat.getColor(context, R.color.accent_green))
        } else {
            // Latihan belum selesai: tidak dapat XP
            b.tvXpRiwayat.text = "+0 XP"
            b.tvXpRiwayat.setBackgroundResource(R.drawable.bg_pill_terkunci)
            b.tvXpRiwayat.setTextColor(ContextCompat.getColor(context, R.color.text_grey))
            b.tvStatusRiwayat.text = "Belum selesai"
            b.tvStatusRiwayat.setTextColor(ContextCompat.getColor(context, R.color.accent_orange))
        }

        holder.itemView.setOnClickListener { onItemClick(item) }
        holder.itemView.setOnLongClickListener {
            onItemLongClick(item)
            true
        }
    }

    override fun getItemCount(): Int = data.size
}