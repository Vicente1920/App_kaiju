package com.example.kaiju.validacion

import com.example.kaiju.model.Producto
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ValidacionCasosBordeTest {

    private val producto = Producto(
        codigo = "KJ-001",
        nombre = "Polera Kaiju Negra M",
        categoria = "Ropa",
        precio = 12990.0,
        stock = 24,
        stockMinimo = 5
    )

    @Test
    fun entrada_con_cantidad_negativa_devuelve_error() {
        val resultado = validarCantidad(producto, "Entrada", -3)

        assertEquals("La cantidad debe ser mayor a 0", resultado)
    }

    @Test
    fun salida_que_deja_el_stock_en_cero_es_valida() {
        val resultado = validarCantidad(producto, "Salida", 24)

        assertNull(resultado)
    }

    @Test
    fun ajuste_negativo_que_no_deja_stock_negativo_es_valido() {
        val resultado = validarCantidad(producto, "Ajuste", -3)

        assertNull(resultado)
    }

    @Test
    fun ajuste_negativo_que_deja_stock_negativo_devuelve_error() {
        val resultado = validarCantidad(producto, "Ajuste", -30)

        assertEquals("No hay stock suficiente (disponible: 24)", resultado)
    }

    @Test
    fun ajuste_negativo_disminuye_el_stock() {
        val resultado = stockResultante(producto, "Ajuste", -4)

        assertEquals(20, resultado)
    }

    @Test
    fun motivo_con_solo_espacios_devuelve_error() {
        val resultado = validarMotivo("   ")

        assertEquals("Ingresa un motivo", resultado)
    }
}