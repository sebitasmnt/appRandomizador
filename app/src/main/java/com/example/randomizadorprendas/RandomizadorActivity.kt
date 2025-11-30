package com.example.randomizadorprendas

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.example.randomizadorprendas.api.Prenda
import com.example.randomizadorprendas.api.PrendasRepository
import com.example.randomizadorprendas.data.AppDatabase
import com.example.randomizadorprendas.data.PrendaEntity
import com.google.android.material.button.MaterialButton
import kotlinx.coroutines.launch
import kotlin.random.Random
import java.io.File

class RandomizadorActivity : AppCompatActivity() {

    private lateinit var autoCompleteAccesorio: AutoCompleteTextView
    private lateinit var autoCompletePolera: AutoCompleteTextView
    private lateinit var autoCompletePantalon: AutoCompleteTextView
    private lateinit var autoCompleteZapatos: AutoCompleteTextView

    private lateinit var imageAccesorio: ImageView
    private lateinit var imagePolera: ImageView
    private lateinit var imagePantalon: ImageView
    private lateinit var imageZapatos: ImageView

    private lateinit var btnCargarPrendas: MaterialButton
    private lateinit var btnRandomizar: MaterialButton
    private lateinit var btnCameraAccesorio: MaterialButton
    private lateinit var btnCameraPolera: MaterialButton
    private lateinit var btnCameraPantalon: MaterialButton
    private lateinit var btnCameraZapatos: MaterialButton
    private lateinit var progressBar: ProgressBar

    private val prendasRepository = PrendasRepository()

    // Listas que usa el randomizador (SIEMPRE basadas en lo que hay en BD)
    private var accesoriosCabeza: List<Prenda> = emptyList()
    private var poleras: List<Prenda> = emptyList()
    private var pantalones: List<Prenda> = emptyList()
    private var zapatos: List<Prenda> = emptyList()

    private var currentCategory: String = ""
    private var currentPhotoUri: Uri? = null

    // Usamos la MISMA BD que el CRUD
    private val db by lazy { AppDatabase.getDatabase(this) }
    private val dao by lazy { db.prendaDao() }

    // Activity Result Launcher para la cámara
    private val cameraLauncher = registerForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { success ->
        if (success && currentPhotoUri != null) {
            loadImageFromCamera(currentCategory, currentPhotoUri!!)
        }
    }

    // Activity Result Launcher para permisos
    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            openCamera(currentCategory)
        } else {
            Toast.makeText(
                this,
                "Se necesita permiso de cámara para agregar fotos",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_randomizador)

        initViews()
        setupListeners()

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Al entrar, cargamos lo que haya en BD (CRUD + API previa)
        cargarPrendasDesdeBD()
    }

    override fun onResume() {
        super.onResume()
        // Si volviste del CRUD, esto recarga las prendas
        cargarPrendasDesdeBD()
    }

    private fun initViews() {
        autoCompleteAccesorio = findViewById(R.id.auto_complete_accesorio)
        autoCompletePolera = findViewById(R.id.auto_complete_polera)
        autoCompletePantalon = findViewById(R.id.auto_complete_pantalon)
        autoCompleteZapatos = findViewById(R.id.auto_complete_zapatos)

        imageAccesorio = findViewById(R.id.image_accesorio)
        imagePolera = findViewById(R.id.image_polera)
        imagePantalon = findViewById(R.id.image_pantalon)
        imageZapatos = findViewById(R.id.image_zapatos)

        btnCargarPrendas = findViewById(R.id.btn_cargar_prendas)
        btnRandomizar = findViewById(R.id.btn_randomizar)
        btnCameraAccesorio = findViewById(R.id.btn_camera_accesorio)
        btnCameraPolera = findViewById(R.id.btn_camera_polera)
        btnCameraPantalon = findViewById(R.id.btn_camera_pantalon)
        btnCameraZapatos = findViewById(R.id.btn_camera_zapatos)
        progressBar = findViewById(R.id.progress_bar)
    }

    private fun setupListeners() {
        btnCargarPrendas.setOnClickListener {
            cargarPrendasDesdeAPI()
        }

        btnRandomizar.setOnClickListener {
            randomizarOutfit()
        }

        btnCameraAccesorio.setOnClickListener {
            currentCategory = "accesorio"
            checkCameraPermission()
        }

        btnCameraPolera.setOnClickListener {
            currentCategory = "polera"
            checkCameraPermission()
        }

        btnCameraPantalon.setOnClickListener {
            currentCategory = "pantalon"
            checkCameraPermission()
        }

        btnCameraZapatos.setOnClickListener {
            currentCategory = "zapatos"
            checkCameraPermission()
        }

        autoCompleteAccesorio.setOnItemClickListener { _, _, position, _ ->
            val prenda = accesoriosCabeza[position]
            cargarImagenPrenda(prenda.imagen, imageAccesorio)
        }

        autoCompletePolera.setOnItemClickListener { _, _, position, _ ->
            val prenda = poleras[position]
            cargarImagenPrenda(prenda.imagen, imagePolera)
        }

        autoCompletePantalon.setOnItemClickListener { _, _, position, _ ->
            val prenda = pantalones[position]
            cargarImagenPrenda(prenda.imagen, imagePantalon)
        }

        autoCompleteZapatos.setOnItemClickListener { _, _, position, _ ->
            val prenda = zapatos[position]
            cargarImagenPrenda(prenda.imagen, imageZapatos)
        }
    }

    /**
     * Llama a la API, guarda en BD con tipos fijos ("accesorio", "polera", "pantalon", "zapatos")
     * y después recarga desde BD para que el randomizador use todo (API + CRUD).
     */
    private fun cargarPrendasDesdeAPI() {
        progressBar.visibility = View.VISIBLE
        btnCargarPrendas.isEnabled = false

        lifecycleScope.launch {
            try {
                val respuesta = prendasRepository.cargarPrendas()
                val accesoriosCabezaApi = respuesta.accesoriosCabeza
                val polerasApi = respuesta.poleras
                val pantalonesApi = respuesta.pantalones
                val zapatosApi = respuesta.zapatos

                val prendasEntity = mutableListOf<PrendaEntity>()

                accesoriosCabezaApi.forEach {
                    prendasEntity.add(
                        PrendaEntity(
                            id = it.id,
                            nombre = it.nombre,
                            tipo = "accesorio", // forzamos tipo
                            descripcion = it.descripcion,
                            imagen = it.imagen
                        )
                    )
                }

                polerasApi.forEach {
                    prendasEntity.add(
                        PrendaEntity(
                            id = it.id,
                            nombre = it.nombre,
                            tipo = "polera",
                            descripcion = it.descripcion,
                            imagen = it.imagen
                        )
                    )
                }

                pantalonesApi.forEach {
                    prendasEntity.add(
                        PrendaEntity(
                            id = it.id,
                            nombre = it.nombre,
                            tipo = "pantalon",
                            descripcion = it.descripcion,
                            imagen = it.imagen
                        )
                    )
                }

                zapatosApi.forEach {
                    prendasEntity.add(
                        PrendaEntity(
                            id = it.id,
                            nombre = it.nombre,
                            tipo = "zapatos",
                            descripcion = it.descripcion,
                            imagen = it.imagen
                        )
                    )
                }

                // No borramos nada, solo insertamos/actualizamos
                dao.insertAll(prendasEntity)

                val guardadas = dao.getAllPrendas()
                Toast.makeText(
                    this@RandomizadorActivity,
                    "Guardadas ${guardadas.size} prendas en base local",
                    Toast.LENGTH_SHORT
                ).show()

                // Recargamos desde BD para que el randomizador use todo
                cargarPrendasDesdeBD()

            } catch (e: Exception) {
                Toast.makeText(
                    this@RandomizadorActivity,
                    "${getString(R.string.error_cargar)}: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            } finally {
                progressBar.visibility = View.GONE
                btnCargarPrendas.isEnabled = true
            }
        }
    }

    /**
     * Lee TODAS las prendas desde BD y arma las listas por categoría,
     * de forma flexible según el campo tipo.
     */
    private fun cargarPrendasDesdeBD() {
        lifecycleScope.launch {
            try {
                val prendas = dao.getAllPrendas()

                Log.d("RandomizadorActivity", "Prendas totales BD: ${prendas.size}")
                if (prendas.isNotEmpty()) {
                    Toast.makeText(
                        this@RandomizadorActivity,
                        "BD: ${prendas.size} prendas",
                        Toast.LENGTH_SHORT
                    ).show()
                }

                // Mapeamos todo a tu modelo Prenda
                val todas = prendas.map { entityToPrenda(it) }

                accesoriosCabeza = prendas
                    .filter {
                        it.tipo.contains("acce", ignoreCase = true) ||
                                it.tipo.equals("accesorio", ignoreCase = true)
                    }
                    .map { entityToPrenda(it) }

                poleras = prendas
                    .filter {
                        it.tipo.contains("polera", ignoreCase = true) ||
                                it.tipo.contains("torso", ignoreCase = true) ||
                                it.tipo.contains("superior", ignoreCase = true)
                    }
                    .map { entityToPrenda(it) }

                pantalones = prendas
                    .filter {
                        it.tipo.contains("pantal", ignoreCase = true) ||
                                it.tipo.contains("pierna", ignoreCase = true) ||
                                it.tipo.contains("inferior", ignoreCase = true)
                    }
                    .map { entityToPrenda(it) }

                zapatos = prendas
                    .filter {
                        it.tipo.contains("zapa", ignoreCase = true) ||
                                it.tipo.contains("calzado", ignoreCase = true) ||
                                it.tipo.contains("zapatilla", ignoreCase = true) ||
                                it.tipo.equals("zapatos", ignoreCase = true) ||
                                it.tipo.equals("zapato", ignoreCase = true)
                    }
                    .map { entityToPrenda(it) }

                // Fallback: si alguna categoría está vacía pero hay prendas,
                // la rellenamos con TODAS para que igual puedas randomizar algo
                if (todas.isNotEmpty()) {
                    if (accesoriosCabeza.isEmpty()) accesoriosCabeza = todas
                    if (poleras.isEmpty()) poleras = todas
                    if (pantalones.isEmpty()) pantalones = todas
                    if (zapatos.isEmpty()) zapatos = todas
                }

                configurarAdapters()

                Log.d(
                    "RandomizadorActivity",
                    "Clasificación: accesorios=${accesoriosCabeza.size}, poleras=${poleras.size}, " +
                            "pantalones=${pantalones.size}, zapatos=${zapatos.size}"
                )

            } catch (e: Exception) {
                Log.e("RandomizadorActivity", "Error cargando desde BD: ${e.message}")
            }
        }
    }

    private fun entityToPrenda(entity: PrendaEntity): Prenda {
        return Prenda(
            id = entity.id,
            nombre = entity.nombre,
            tipo = entity.tipo,
            descripcion = entity.descripcion,
            imagen = entity.imagen
        )
    }

    private fun configurarAdapters() {
        if (accesoriosCabeza.isNotEmpty()) {
            val adapterAccesorio = ArrayAdapter(
                this,
                android.R.layout.simple_dropdown_item_1line,
                accesoriosCabeza.map { it.nombre }
            )
            autoCompleteAccesorio.setAdapter(adapterAccesorio)
        }

        if (poleras.isNotEmpty()) {
            val adapterPolera = ArrayAdapter(
                this,
                android.R.layout.simple_dropdown_item_1line,
                poleras.map { it.nombre }
            )
            autoCompletePolera.setAdapter(adapterPolera)
        }

        if (pantalones.isNotEmpty()) {
            val adapterPantalon = ArrayAdapter(
                this,
                android.R.layout.simple_dropdown_item_1line,
                pantalones.map { it.nombre }
            )
            autoCompletePantalon.setAdapter(adapterPantalon)
        }

        if (zapatos.isNotEmpty()) {
            val adapterZapatos = ArrayAdapter(
                this,
                android.R.layout.simple_dropdown_item_1line,
                zapatos.map { it.nombre }
            )
            autoCompleteZapatos.setAdapter(adapterZapatos)
        }
    }

    private fun randomizarOutfit() {
        val totalDisponibles =
            accesoriosCabeza.size + poleras.size + pantalones.size + zapatos.size

        // Solo mostramos error si REALMENTE no hay ninguna prenda en BD
        if (totalDisponibles == 0) {
            Toast.makeText(
                this,
                "No hay prendas en la base de datos. Carga desde la API o crea en el CRUD.",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        // Randomizamos SOLO las categorías que tengan algo
        if (accesoriosCabeza.isNotEmpty()) {
            val prendaAleatoria = accesoriosCabeza[Random.nextInt(accesoriosCabeza.size)]
            autoCompleteAccesorio.setText(prendaAleatoria.nombre, false)
            cargarImagenPrenda(prendaAleatoria.imagen, imageAccesorio)
        }

        if (poleras.isNotEmpty()) {
            val prendaAleatoria = poleras[Random.nextInt(poleras.size)]
            autoCompletePolera.setText(prendaAleatoria.nombre, false)
            cargarImagenPrenda(prendaAleatoria.imagen, imagePolera)
        }

        if (pantalones.isNotEmpty()) {
            val prendaAleatoria = pantalones[Random.nextInt(pantalones.size)]
            autoCompletePantalon.setText(prendaAleatoria.nombre, false)
            cargarImagenPrenda(prendaAleatoria.imagen, imagePantalon)
        }

        if (zapatos.isNotEmpty()) {
            val prendaAleatoria = zapatos[Random.nextInt(zapatos.size)]
            autoCompleteZapatos.setText(prendaAleatoria.nombre, false)
            cargarImagenPrenda(prendaAleatoria.imagen, imageZapatos)
        }

        Toast.makeText(
            this,
            getString(R.string.outfit_randomizado),
            Toast.LENGTH_SHORT
        ).show()
    }

    private fun cargarImagenPrenda(url: String?, imageView: ImageView) {
        Log.d("RandomizadorActivity", "Cargando imagen original: $url")

        if (url != null && url.isNotEmpty()) {
            try {
                var fixedUrl = url

                if (!fixedUrl.startsWith("http")
                    && !fixedUrl.startsWith("content://")
                    && !fixedUrl.startsWith("file://")
                ) {
                    fixedUrl = "https://$fixedUrl"
                    Log.d("RandomizadorActivity", "URL corregida: $fixedUrl")
                }

                if (fixedUrl.startsWith("content://") || fixedUrl.startsWith("file://")) {
                    Glide.with(this)
                        .load(Uri.parse(fixedUrl))
                        .placeholder(android.R.drawable.ic_menu_gallery)
                        .error(android.R.drawable.ic_menu_report_image)
                        .centerCrop()
                        .into(imageView)
                } else {
                    Glide.with(this)
                        .load(fixedUrl)
                        .placeholder(android.R.drawable.ic_menu_gallery)
                        .error(android.R.drawable.ic_menu_report_image)
                        .centerCrop()
                        .into(imageView)
                }
            } catch (e: Exception) {
                e.printStackTrace()
                Log.e("RandomizadorActivity", "Error cargando imagen: ${e.message}")
            }
        } else {
            Log.w("RandomizadorActivity", "URL vacía o nula, no se puede cargar imagen")
        }
    }

    private fun checkCameraPermission() {
        when {
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED -> {
                openCamera(currentCategory)
            }

            ActivityCompat.shouldShowRequestPermissionRationale(
                this,
                Manifest.permission.CAMERA
            ) -> {
                AlertDialog.Builder(this)
                    .setTitle("Permiso de Cámara")
                    .setMessage("La aplicación necesita acceso a la cámara para agregar fotos de prendas.")
                    .setPositiveButton("Aceptar") { _, _ ->
                        requestPermissionLauncher.launch(Manifest.permission.CAMERA)
                    }
                    .setNegativeButton("Cancelar", null)
                    .show()
            }

            else -> {
                requestPermissionLauncher.launch(Manifest.permission.CAMERA)
            }
        }
    }

    private fun openCamera(category: String) {
        val photoFile = File(
            getExternalFilesDir(null),
            "photo_${category}_${System.currentTimeMillis()}.jpg"
        )
        val photoUri = FileProvider.getUriForFile(
            this,
            "${packageName}.fileprovider",
            photoFile
        )
        currentPhotoUri = photoUri
        cameraLauncher.launch(photoUri)
    }

    private fun loadImageFromCamera(category: String, photoUri: Uri) {
        try {
            val imageView = when (category) {
                "accesorio" -> imageAccesorio
                "polera" -> imagePolera
                "pantalon" -> imagePantalon
                "zapatos" -> imageZapatos
                else -> return
            }

            Glide.with(this)
                .load(photoUri)
                .placeholder(android.R.drawable.ic_menu_gallery)
                .error(android.R.drawable.ic_menu_report_image)
                .centerCrop()
                .into(imageView)

            // También lo sumamos en memoria para este ciclo de ejecución
            val nuevaPrenda = Prenda(
                id = "camera_${System.currentTimeMillis()}",
                nombre = "Prenda desde cámara",
                tipo = category,
                descripcion = "Agregada desde cámara",
                imagen = photoUri.toString()
            )

            when (category) {
                "accesorio" -> accesoriosCabeza = accesoriosCabeza + nuevaPrenda
                "polera" -> poleras = poleras + nuevaPrenda
                "pantalon" -> pantalones = pantalones + nuevaPrenda
                "zapatos" -> zapatos = zapatos + nuevaPrenda
            }

            configurarAdapters()

            Toast.makeText(
                this,
                "Foto agregada exitosamente",
                Toast.LENGTH_SHORT
            ).show()
        } catch (e: Exception) {
            Toast.makeText(
                this,
                "Error al cargar la imagen: ${e.message}",
                Toast.LENGTH_SHORT
            ).show()
        }
    }
}
