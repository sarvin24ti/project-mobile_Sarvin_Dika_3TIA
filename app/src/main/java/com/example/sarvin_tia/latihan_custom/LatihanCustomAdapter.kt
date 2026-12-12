package com.example.sarvin_tia.latihan_custom

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.sarvin_tia.data.model.LatihanCustom
import com.example.sarvin_tia.databinding.ItemLatihanCustomBinding

class LatihanCustomAdapter(
    private val onEdit: (LatihanCustom) -> Unit,
    private val onDelete: (LatihanCustom) -> Unit
) : RecyclerView.Adapter<LatihanCustomAdapter.LatihanViewHolder>() {

    private val items = mutableListOf<LatihanCustom>()

    class LatihanViewHolder(val binding: ItemLatihanCustomBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LatihanViewHolder {
        val binding = ItemLatihanCustomBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return LatihanViewHolder(binding)
    }

    override fun onBindViewHolder(holder: LatihanViewHolder, position: Int) {
        val latihan = items[position]
        holder.binding.tvNamaGerakan.text = latihan.namaGerakan
        holder.binding.tvDetailKategori.text = "${latihan.detailLatihan} • ${latihan.kategori}"
        holder.binding.tvXp.text = "+${latihan.xp} XP"
        holder.binding.btnEdit.setOnClickListener { onEdit(latihan) }
        holder.binding.btnDelete.setOnClickListener { onDelete(latihan) }
    }

    override fun getItemCount(): Int = items.size

    fun updateData(newList: List<LatihanCustom>) {
        items.clear()
        items.addAll(newList)
        notifyDataSetChanged()
    }
}