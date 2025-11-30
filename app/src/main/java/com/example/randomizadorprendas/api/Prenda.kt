package com.example.randomizadorprendas.api

data class Prenda(
    val id: String,
    val nombre: String,
    val tipo: String, // "accesorio_cabeza", "polera", "pantalon", "zapatos"
    val descripcion: String? = null,
    val imagen: String? = null
)

{
    val imagenFinal: String?
        get() = when {
            !imagen.isNullOrBlank() -> imagen
            nombre.contains("asos", ignoreCase = true) -> "https://images.asos-media.com/products/${nombre.replace(" ", "-").lowercase()}/1"
            else -> null
        }
}

data class AsosProduct(
    val id: String? = null,
    val name: String? = null,
    val price: AsosPrice? = null,
    val brandName: String? = null,
    val imageUrl: String? = null,
    val productImageUrls: List<String>? = null,
    val additionalImageUrls: List<String>? = null,
    val description: String? = null,
    val categoryName: String? = null
)

data class AsosPrice(
    val current: AsosPriceValue? = null
)

data class AsosPriceValue(
    val text: String? = null,
    val value: Double? = null
)

/**
 * Data class para la respuesta de búsqueda de ASOS
 */
data class AsosSearchResponse(
    val products: List<AsosProduct>? = null
)

/**
 * Data class para la respuesta de la API
 */
data class PrendasResponse(
    val accesoriosCabeza: List<Prenda>,
    val poleras: List<Prenda>,
    val pantalones: List<Prenda>,
    val zapatos: List<Prenda>
)

