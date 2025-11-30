package com.example.randomizadorprendas

import android.os.Bundle
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.randomizadorprendas.data.AppDatabase
import com.example.randomizadorprendas.data.PrendaEntity
import com.google.android.material.floatingactionbutton.FloatingActionButton
import kotlinx.coroutines.launch
import java.util.UUID

class MisPrendasActivity : AppCompatActivity() {

    private lateinit var rvPrendas: RecyclerView
    private lateinit var fabAdd: FloatingActionButton
    private lateinit var adapter: MisPrendasAdapter

    private val db by lazy { AppDatabase.getDatabase(this) }
    private val dao by lazy { db.prendaDao() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_mis_prendas)

        rvPrendas = findViewById(R.id.rv_prendas)
        fabAdd = findViewById(R.id.fab_add_prenda)

        adapter = MisPrendasAdapter(
            onEdit = { prenda -> mostrarDialogoEditar(prenda) },
            onDelete = { prenda -> eliminarPrenda(prenda) }
        )

        rvPrendas.layoutManager = LinearLayoutManager(this)
        rvPrendas.adapter = adapter

        fabAdd.setOnClickListener {
            mostrarDialogoCrear()
        }

        cargarPrendas()
    }

    private fun cargarPrendas() {
        lifecycleScope.launch {
            val prendas = dao.getAllPrendas()
            adapter.setItems(prendas)
        }
    }

    private fun mostrarDialogoCrear() {
        val view = layoutInflater.inflate(R.layout.dialog_prenda, null)

        val etNombre = view.findViewById<EditText>(R.id.et_nombre)
        val etTipo = view.findViewById<EditText>(R.id.et_tipo)
        val etDescripcion = view.findViewById<EditText>(R.id.et_descripcion)
        val etImagen = view.findViewById<EditText>(R.id.et_imagen)

        AlertDialog.Builder(this)
            .setTitle("Agregar prenda")
            .setView(view)
            .setPositiveButton("Guardar") { _, _ ->
                val prenda = PrendaEntity(
                    id = UUID.randomUUID().toString(),
                    nombre = etNombre.text.toString(),
                    tipo = etTipo.text.toString(),
                    descripcion = etDescripcion.text.toString().ifBlank { null },
                    imagen = etImagen.text.toString().ifBlank { null }
                )
                lifecycleScope.launch {
                    dao.insertPrenda(prenda)
                    cargarPrendas()
                    Toast.makeText(this@MisPrendasActivity, "Prenda creada", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun mostrarDialogoEditar(prenda: PrendaEntity) {
        val view = layoutInflater.inflate(R.layout.dialog_prenda, null)

        val etNombre = view.findViewById<EditText>(R.id.et_nombre)
        val etTipo = view.findViewById<EditText>(R.id.et_tipo)
        val etDescripcion = view.findViewById<EditText>(R.id.et_descripcion)
        val etImagen = view.findViewById<EditText>(R.id.et_imagen)

        etNombre.setText(prenda.nombre)
        etTipo.setText(prenda.tipo)
        etDescripcion.setText(prenda.descripcion ?: "")
        etImagen.setText(prenda.imagen ?: "")

        AlertDialog.Builder(this)
            .setTitle("Editar prenda")
            .setView(view)
            .setPositiveButton("Actualizar") { _, _ ->
                val actualizada = prenda.copy(
                    nombre = etNombre.text.toString(),
                    tipo = etTipo.text.toString(),
                    descripcion = etDescripcion.text.toString().ifBlank { null },
                    imagen = etImagen.text.toString().ifBlank { null }
                )
                lifecycleScope.launch {
                    dao.updatePrenda(actualizada)
                    cargarPrendas()
                    Toast.makeText(this@MisPrendasActivity, "Prenda actualizada", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun eliminarPrenda(prenda: PrendaEntity) {
        AlertDialog.Builder(this)
            .setTitle("Eliminar")
            .setMessage("¿Seguro que quieres eliminar esta prenda?")
            .setPositiveButton("Sí") { _, _ ->
                lifecycleScope.launch {
                    dao.deleteById(prenda.id)
                    cargarPrendas()
                    Toast.makeText(this@MisPrendasActivity, "Prenda eliminada", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("No", null)
            .show()
    }
}
