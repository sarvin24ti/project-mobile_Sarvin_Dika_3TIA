package com.example.sarvin_tia.riwayat

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.sarvin_tia.R
import com.example.sarvin_tia.data.entity.Prestasi
import com.example.sarvin_tia.databinding.ItemPrestasiBinding

class PrestasiAdapter(
    private val data: List<Prestasi>,
    private val onItemClick: (Prestasi) -> Unit
) : RecyclerView.Adapter<PrestasiAdapter.PrestasiViewHolder>() {

    class PrestasiViewHolder(val binding: ItemPrestasiBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PrestasiViewHolder {
        val binding = ItemPrestasiBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return PrestasiViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PrestasiViewHolder, position: Int) {
        val item = data[position]
        val b = holder.binding
        val context = b.root.context

        b.ivIkon.setImageResource(item.ikonRes)
        b.tvJudulPrestasi.text = item.judul
        b.tvDeskripsiPrestasi.text = item.deskripsi
        b.progressPrestasi.progress = item.progress

        if (item.terbuka) {
            b.tvStatusPrestasi.text = "Terbuka"
            b.tvStatusPrestasi.setTextColor(ContextCompat.getColor(context, R.color.accent_green))
            b.tvStatusPrestasi.setBackgroundResource(R.drawable.bg_pill_terbuka)
            b.cardIkon.setCardBackgroundColor(ContextCompat.getColor(context, R.color.soft_indigo))
            b.ivIkon.imageTintList =
                ColorStateList.valueOf(ContextCompat.getColor(context, R.color.primary_blue))
            b.progressPrestasi.progressTintList =
                ColorStateList.valueOf(ContextCompat.getColor(context, R.color.accent_gold))
            b.root.alpha = 1f
        } else {
            b.tvStatusPrestasi.text = "Terkunci"
            b.tvStatusPrestasi.setTextColor(ContextCompat.getColor(context, R.color.text_grey))
            b.tvStatusPrestasi.setBackgroundResource(R.drawable.bg_pill_terkunci)
            b.cardIkon.setCardBackgroundColor(ContextCompat.getColor(context, R.color.soft_grey))
            b.ivIkon.imageTintList =
                ColorStateList.valueOf(ContextCompat.getColor(context, R.color.text_grey))
            b.progressPrestasi.progressTintList =
                ColorStateList.valueOf(ContextCompat.getColor(context, R.color.primary_blue))
            b.root.alpha = 0.9f
        }

        holder.itemView.setOnClickListener { onItemClick(item) }
    }

    override fun getItemCount(): Int = data.size
}