package com.example.appprodutos.view

import android.content.Intent
import android.os.Bundle
import android.text.InputType
import android.view.Menu
import android.view.MenuItem
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.appprodutos.R
import com.example.appprodutos.adapter.ProductAdapter
import com.example.appprodutos.model.Product
import com.firebase.ui.auth.AuthUI
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.Timestamp

class MainActivity : AppCompatActivity() {

    private lateinit var adapter: ProductAdapter
    private val db by lazy { FirebaseFirestore.getInstance() }
    private val auth by lazy { FirebaseAuth.getInstance() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        val toolbar = findViewById<androidx.appcompat.widget.Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        setupRecyclerView()

        findViewById<FloatingActionButton>(R.id.fab_add_product).setOnClickListener {
            showAddProductDialog()
        }

        observeProducts()
    }

    private fun setupRecyclerView() {
        adapter = ProductAdapter(
            onDeleteClick = { product ->
                showDeleteConfirmation(product)
            }
        )
        findViewById<RecyclerView>(R.id.rv_products).adapter = adapter
    }

    private fun showDeleteConfirmation(product: Product) {
        AlertDialog.Builder(this)
            .setTitle(R.string.delete_product_description)
            .setMessage("Tem certeza que deseja excluir o produto \"${product.nome}\"?")
            .setPositiveButton("Excluir") { _, _ ->
                db.collection("products").document(product.id).delete()
                    .addOnSuccessListener {
                        Toast.makeText(this, "Produto excluído", Toast.LENGTH_SHORT).show()
                    }
                    .addOnFailureListener { e ->
                        Toast.makeText(this, "Erro ao excluir: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun observeProducts() {
        val userId = auth.currentUser?.uid ?: return
        db.collection("products")
            .whereEqualTo("userId", userId)
            .orderBy("data_registro", Query.Direction.DESCENDING)
            .addSnapshotListener { value, error ->
                if (error != null) {
                    Toast.makeText(this, "Erro ao carregar: ${error.message}", Toast.LENGTH_SHORT).show()
                    return@addSnapshotListener
                }

                val products = value?.documents?.mapNotNull { doc ->
                    doc.toObject(Product::class.java)?.copy(id = doc.id)
                } ?: emptyList()
                
                adapter.submitList(products)
            }
    }

    private fun showAddProductDialog() {
        val context = this
        val builder = AlertDialog.Builder(context)
        builder.setTitle("Novo Produto")

        val layout = LinearLayout(context)
        layout.orientation = LinearLayout.VERTICAL
        layout.setPadding(50, 40, 50, 10)

        val inputName = EditText(context)
        inputName.hint = getString(R.string.product_name_hint)
        layout.addView(inputName)

        val inputCode = EditText(context)
        inputCode.hint = getString(R.string.product_code_hint)
        inputCode.inputType = InputType.TYPE_CLASS_NUMBER
        layout.addView(inputCode)

        val inputPrice = EditText(context)
        inputPrice.hint = getString(R.string.product_price_hint)
        inputPrice.inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL
        layout.addView(inputPrice)

        builder.setView(layout)

        builder.setPositiveButton("Salvar") { _, _ ->
            val name = inputName.text.toString()
            val codeStr = inputCode.text.toString()
            val priceStr = inputPrice.text.toString()

            if (name.isNotEmpty() && codeStr.isNotEmpty() && priceStr.isNotEmpty()) {
                val userId = auth.currentUser?.uid ?: ""
                val product = Product(
                    nome = name,
                    codigo = codeStr.toInt(),
                    preco = priceStr.toDouble(),
                    data_registro = Timestamp.now(),
                    userId = userId
                )
                db.collection("products").add(product)
                    .addOnSuccessListener {
                        Toast.makeText(this, "Produto salvo!", Toast.LENGTH_SHORT).show()
                    }
                    .addOnFailureListener { e ->
                        Toast.makeText(this, "Erro ao salvar: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
            } else {
                Toast.makeText(this, "Preencha todos os campos", Toast.LENGTH_SHORT).show()
            }
        }
        builder.setNegativeButton("Cancelar", null)
        builder.show()
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_main, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_logout -> {
                AuthUI.getInstance()
                    .signOut(this)
                    .addOnCompleteListener {
                        val intent = Intent(this, LoginActivity::class.java)
                        startActivity(intent)
                        finish()
                    }
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}
