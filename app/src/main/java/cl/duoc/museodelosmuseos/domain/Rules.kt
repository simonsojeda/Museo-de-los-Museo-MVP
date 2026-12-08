package cl.duoc.museodelosmuseos.domain

import cl.duoc.museodelosmuseos.data.CartEntity
import cl.duoc.museodelosmuseos.data.ProductEntity
import java.util.Locale

/** Validaciones independientes de Compose, aptas para pruebas unitarias. */
object Validators {
    fun name(value: String): String? = when {
        value.trim().length < 3 -> "Ingresa al menos 3 caracteres"
        else -> null
    }
    fun email(value: String): String? = when {
        !Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$").matches(value.trim()) -> "Ingresa un correo válido"
        else -> null
    }
    fun password(value: String): String? = when {
        value.length < 8 -> "La contraseña requiere 8 caracteres o más"
        else -> null
    }
    fun museumText(value: String, limit: Int, minimum: Int = 1): String? =
        if (value.trim().length in minimum..limit) null else "Ingresa entre $minimum y $limit caracteres"

    fun coordinate(value: String, limit: Double): String? {
        val coordinate = value.trim().toDoubleOrNull()
        return if (coordinate != null && coordinate in -limit..limit) null
        else "Ingresa un número entre -${limit.toInt()} y ${limit.toInt()}"
    }

    fun positiveInt(value: String): String? = when {
        value.toIntOrNull() == null || value.toInt() < 0 -> "Ingresa un número mayor o igual a 0"
        else -> null
    }
}

data class ShippingQuote(val shipping: Int, val total: Int, val description: String)

/** Reglas 100% FICTICIAS para fines académicos; pesos en kg, montos en CLP. */
object ShippingCalculator {
    fun calculate(subtotal: Int, totalKg: Double, zone: String, express: Boolean): ShippingQuote {
        require(subtotal >= 0 && totalKg >= 0.0)
        val destination = ShippingZone.entries.firstOrNull { it.label == zone }
            ?: throw IllegalArgumentException("Destino no admitido")
        val normal = destination.base + kotlin.math.ceil(totalKg * destination.perKg).toInt()
        val shipping = if (express) kotlin.math.ceil(normal * 1.6).toInt() else normal
        return ShippingQuote(shipping, subtotal + shipping, "Tarifa simulada; no constituye cotización real")
    }
}
fun money(value: Int): String = "$" + String.format(Locale("es", "CL"), "%,d", value)

enum class ShippingZone(val label: String, val base: Int, val perKg: Int) {
    METROPOLITANA("Chile - Metropolitana", 3500, 1200),
    REGIONES("Chile - Regiones", 6500, 1200),
    AMERICA("Internacional - América", 18000, 4400),
    EUROPA("Internacional - Europa", 28000, 4400)
}

data class CartTotals(
    val entries: List<Pair<ProductEntity, Int>>,
    val missing: List<CartEntity>,
    val subtotal: Int,
    val weight: Double,
    val quote: ShippingQuote
)

fun cartTotals(products: List<ProductEntity>, lines: List<CartEntity>, zone: ShippingZone, express: Boolean): CartTotals {
    val productById = products.associateBy { it.id }
    val missing = lines.filter { it.productId !in productById }
    val entries = lines.mapNotNull { line -> productById[line.productId]?.let { it to line.quantity } }
    val subtotal = entries.sumOf { (product, quantity) -> product.price * quantity }
    val weight = entries.sumOf { (product, quantity) -> product.weightKg * quantity }
    return CartTotals(entries, missing, subtotal, weight, ShippingCalculator.calculate(subtotal, weight, zone.label, express))
}
