package com.example.kaiju.validacion

// Cada función devuelve el mensaje de error o null si el campo está bien.

fun validarCodigo(codigo: String): String? {
    if (codigo.isBlank()) return "Ingresa un código"
    if (codigo.trim().length < 3) return "El código debe tener al menos 3 caracteres"
    return null
}

fun validarNombre(nombre: String): String? {
    if (nombre.isBlank()) return "Ingresa un nombre"
    if (nombre.trim().length < 3) return "El nombre debe tener al menos 3 caracteres"
    return null
}

fun validarCategoria(categoria: String): String? {
    if (categoria.isBlank()) return "Ingresa una categoría"
    return null
}

fun validarPrecio(precio: String): String? {
    val numero = precio.toIntOrNull() ?: return "Ingresa un precio"
    if (numero <= 0) return "El precio debe ser mayor a 0"
    return null
}

fun validarStock(stock: String): String? {
    if (stock.toIntOrNull() == null) return "Ingresa el stock inicial"
    return null
}

fun validarStockMinimo(stockMinimo: String): String? {
    if (stockMinimo.toIntOrNull() == null) return "Ingresa el stock mínimo"
    return null
}