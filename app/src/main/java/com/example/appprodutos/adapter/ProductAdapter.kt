package com.example.appprodutos.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.appprodutos.R
import com.example.appprodutos.model.Product
import java.text.SimpleDateFormat
import java.util.Locale

class ProductAdapter(
    private val onDeleteClick: (Product) -> Unit
) : ListAdapter<Product, ProductAdapter.ProductViewHolder>(ProductDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_product, parent, false)
        return ProductViewHolder(view)
    }

    override fun onBindViewHolder(holder: ProductViewHolder, position: Int) {
        val product = getItem(position)
        holder.bind(product)
    }

    inner class ProductViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvName: TextView = itemView.findViewById(R.id.tv_product_name)
        private val tvCode: TextView = itemView.findViewById(R.id.tv_product_code)
        private val tvPrice: TextView = itemView.findViewById(R.id.tv_product_price)
        private val tvDate: TextView = itemView.findViewById(R.id.tv_product_date)
        private val btnDelete: ImageButton = itemView.findViewById(R.id.btn_delete)

        private val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())

        fun bind(product: Product) {
            tvName.text = product.nome
            tvCode.text = itemView.context.getString(R.string.product_code_label, product.codigo)
            tvPrice.text = itemView.context.getString(R.string.product_price_label, product.preco)
            
            val dateStr = dateFormat.format(product.data_registro.toDate())
            tvDate.text = itemView.context.getString(R.string.product_date_label, dateStr)

            btnDelete.setOnClickListener { onDeleteClick(product) }
        }
    }

    class ProductDiffCallback : DiffUtil.ItemCallback<Product>() {
        override fun areItemsTheSame(oldItem: Product, newItem: Product): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Product, newItem: Product): Boolean {
            return oldItem == newItem
        }
    }
}
