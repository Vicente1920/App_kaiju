package com.example.kaiju.validacion

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ValidacionProductoTest {

    @Test
    fun codigo_vacio_devuelve_error() {
        assertEquals("Ingresa un código", validarCodigo(""))
    }

    @Test
    fun codigo_muy_corto_devuelve_error() {
        assertEquals("El código debe tener al menos 3 caracteres", validarCodigo("KJ"))
    }

    @Test
    fun codigo_valido_no_devuelve_error() {
        assertNull(validarCodigo("KJ-100"))
    }

    @Test
    fun precio_vacio_devuelve_error() {
        assertEquals("Ingresa un precio", validarPrecio(""))
    }

    @Test
    fun precio_cero_devuelve_error() {
        assertEquals("El precio debe ser mayor a 0", validarPrecio("0"))
    }

    @Test
    fun stock_cero_es_valido() {
        assertNull(validarStock("0"))
    }

    @Test
    fun stock_vacio_devuelve_error() {
        assertEquals("Ingresa el stock inicial", validarStock(""))
    }
}
