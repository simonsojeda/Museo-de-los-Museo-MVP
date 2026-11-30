package cl.duoc.museodelosmuseos.domain

import cl.duoc.museodelosmuseos.data.CartEntity
import cl.duoc.museodelosmuseos.data.ProductEntity
import org.junit.Assert.*
import org.junit.Test

class RulesTest {
    @Test fun `valida correo y contrasena`() {
        assertNull(Validators.email("alumno@demo.cl"))
        assertNotNull(Validators.email("sin-arroba"))
        assertNull(Validators.password("clave-ficticia"))
        assertNotNull(Validators.password("123"))
    }
    @Test fun `calculo de tarifa ficticia`() {
        val quote = ShippingCalculator.calculate(20000, 1.0, "Chile - Metropolitana", false)
        assertEquals(4700, quote.shipping)
        assertEquals(24700, quote.total)
    }
    @Test fun `express tiene mayor costo`() {
        val normal = ShippingCalculator.calculate(10000, 1.0, "Internacional - América", false)
        val express = ShippingCalculator.calculate(10000, 1.0, "Internacional - América", true)
        assertTrue(express.shipping > normal.shipping)
        assertEquals(35840, express.shipping)
    }

    @Test fun validaLongitudesCoordenadasYNumeros() {
        assertNull(Validators.museumText("  ABC  ", 4, 3))
        assertNotNull(Validators.museumText("Ana", 2))
        assertNotNull(Validators.museumText(" ", 10))
        assertNull(Validators.coordinate("-90.0", 90.0))
        assertNotNull(Validators.coordinate("90.001", 90.0))
        assertNotNull(Validators.coordinate("NaN", 180.0))
        assertNotNull(Validators.coordinate("Norte", 90.0))
        assertNull(Validators.positiveInt("0"))
        assertNotNull(Validators.positiveInt("-1"))
        assertNotNull(Validators.positiveInt("x"))
    }

    @Test fun calculaTarifasPorZonaYRechazaEntradasInvalidas() {
        assertEquals(6500 + 1200, ShippingCalculator.calculate(0, 1.0, ShippingZone.REGIONES.label, false).shipping)
        assertEquals(18000 + 4400, ShippingCalculator.calculate(0, 1.0, ShippingZone.AMERICA.label, false).shipping)
        assertEquals(28000 + 4400, ShippingCalculator.calculate(0, 1.0, ShippingZone.EUROPA.label, false).shipping)
        assertThrows(IllegalArgumentException::class.java) { ShippingCalculator.calculate(-1, 0.0, ShippingZone.EUROPA.label, false) }
        assertThrows(IllegalArgumentException::class.java) { ShippingCalculator.calculate(0, -1.0, ShippingZone.EUROPA.label, false) }
        assertThrows(IllegalArgumentException::class.java) { ShippingCalculator.calculate(0, 0.0, "Otra", false) }
    }

    @Test fun carritoCalculaSubtotalPesoYDetectaProductoAusente() {
        val product = ProductEntity(4, "Libro", "Libros", "", 4000, 3, .5, "book")
        val missing = CartEntity(1, 9, 1)
        val totals = cartTotals(listOf(product), listOf(CartEntity(1, 4, 2), missing), ShippingZone.METROPOLITANA, false)
        assertEquals(listOf(product to 2), totals.entries)
        assertEquals(listOf(missing), totals.missing)
        assertEquals(8000, totals.subtotal)
        assertEquals(1.0, totals.weight, 0.001)
        assertEquals(12700, totals.quote.total)
        assertEquals("$12.700", money(12700))
    }
}
