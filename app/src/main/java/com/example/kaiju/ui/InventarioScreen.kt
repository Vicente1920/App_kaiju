package com.example.kaiju.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.kaiju.model.Producto
import com.example.kaiju.red.ProductoRequest
import com.example.kaiju.ui.theme.AgotadoFondo
import com.example.kaiju.ui.theme.AgotadoTexto
import com.example.kaiju.ui.theme.DisponibleFondo
import com.example.kaiju.ui.theme.DisponibleTexto
import com.example.kaiju.ui.theme.StockBajoFondo
import com.example.kaiju.ui.theme.StockBajoTexto
import com.example.kaiju.validacion.validarCategoria
import com.example.kaiju.validacion.validarCodigo
import com.example.kaiju.validacion.validarNombre
import com.example.kaiju.validacion.validarPrecio
import com.example.kaiju.validacion.validarStock
import com.example.kaiju.validacion.validarStockMinimo
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InventarioScreen(
    productos: List<Producto>,
    onProductoClick: (Producto) -> Unit,
    onCrearProducto: (ProductoRequest) -> Unit = {},
    onActualizarProducto: (ProductoRequest) -> Unit = {},
    onEliminarProducto: (String) -> Unit = {},
    mensajeServidor: String? = null,
    onMensajeMostrado: () -> Unit = {}
) {
    var busqueda by rememberSaveable { mutableStateOf("") }
    var filtro by rememberSaveable { mutableStateOf("Todos") }
    var mostrarFormulario by rememberSaveable { mutableStateOf(false) }
    var codigoEditando by rememberSaveable { mutableStateOf<String?>(null) }
    var codigoPendienteEliminar by rememberSaveable { mutableStateOf<String?>(null) }

    // Campos del formulario
    var codigo by rememberSaveable { mutableStateOf("") }
    var nombre by rememberSaveable { mutableStateOf("") }
    var categoria by rememberSaveable { mutableStateOf("") }
    var precio by rememberSaveable { mutableStateOf("") }
    var stock by rememberSaveable { mutableStateOf("") }
    var stockMinimo by rememberSaveable { mutableStateOf("") }
    var talla by rememberSaveable { mutableStateOf("") }
    var color by rememberSaveable { mutableStateOf("") }
    var modelo by rememberSaveable { mutableStateOf("") }

    // Error de cada campo obligatorio (null = el campo está bien).
    // El texto del error lo decide la capa de validación, no la pantalla.
    var errorCodigo by rememberSaveable { mutableStateOf<String?>(null) }
    var errorNombre by rememberSaveable { mutableStateOf<String?>(null) }
    var errorCategoria by rememberSaveable { mutableStateOf<String?>(null) }
    var errorPrecio by rememberSaveable { mutableStateOf<String?>(null) }
    var errorStock by rememberSaveable { mutableStateOf<String?>(null) }
    var errorStockMinimo by rememberSaveable { mutableStateOf<String?>(null) }

    var mensajeVisible by rememberSaveable { mutableStateOf<String?>(null) }
    var esConfirmacion by rememberSaveable { mutableStateOf(false) }

    val limpiarErrores = {
        errorCodigo = null
        errorNombre = null
        errorCategoria = null
        errorPrecio = null
        errorStock = null
        errorStockMinimo = null
    }

    LaunchedEffect(mensajeServidor) {
        if (!mensajeServidor.isNullOrBlank()) {
            esConfirmacion = mensajeServidor in setOf(
                "Producto registrado",
                "Producto actualizado",
                "Producto eliminado"
            )

            mensajeVisible = when (mensajeServidor) {
                "Producto registrado" -> "Producto agregado al inventario"
                "Producto actualizado" -> "Producto actualizado"
                "Producto eliminado" -> "Producto eliminado"
                else -> mensajeServidor
            }

            if (esConfirmacion) {
                mostrarFormulario = false
                codigoEditando = null
                codigo = ""
                nombre = ""
                categoria = ""
                precio = ""
                stock = ""
                stockMinimo = ""
                talla = ""
                color = ""
                modelo = ""
                limpiarErrores()
            }

            delay(3500)
            mensajeVisible = null
            onMensajeMostrado()
        }
    }

    val filtrados = productos.filter { producto ->
        val coincideTexto =
            producto.nombre.contains(busqueda, ignoreCase = true) ||
                    producto.codigo.contains(busqueda, ignoreCase = true)

        val coincideFiltro = when (filtro) {
            "Stock bajo" -> producto.stockBajo && producto.stock > 0
            "Agotado" -> producto.stock == 0
            else -> true
        }

        coincideTexto && coincideFiltro
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Inventario") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            OutlinedTextField(
                value = busqueda,
                onValueChange = { busqueda = it },
                label = { Text("Buscar por nombre o código") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            )

            Row(
                modifier = Modifier.padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("Todos", "Stock bajo", "Agotado").forEach { opcion ->
                    FilterChip(
                        selected = filtro == opcion,
                        onClick = { filtro = opcion },
                        label = { Text(opcion) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        )
                    )
                }
            }

            Button(
                onClick = {
                    codigoEditando = null
                    codigo = ""
                    nombre = ""
                    categoria = ""
                    precio = ""
                    stock = ""
                    stockMinimo = ""
                    talla = ""
                    color = ""
                    modelo = ""
                    limpiarErrores()
                    mensajeVisible = null
                    mostrarFormulario = true
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Text("Agregar producto")
            }

            mensajeVisible?.let { mensaje ->
                val colorFondo = if (esConfirmacion) {
                    Color(0xFFE8F5E9)
                } else {
                    MaterialTheme.colorScheme.errorContainer
                }

                val colorTexto = if (esConfirmacion) {
                    Color(0xFF1B5E20)
                } else {
                    MaterialTheme.colorScheme.onErrorContainer
                }

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = colorFondo
                    )
                ) {
                    Text(
                        text = if (esConfirmacion) "✓  $mensaje" else "!  $mensaje",
                        color = colorTexto,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }

            if (filtrados.isEmpty()) {
                Text(
                    text = "No hay productos que coincidan",
                    modifier = Modifier.padding(16.dp)
                )
            }

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filtrados) { producto ->
                    TarjetaProducto(
                        producto = producto,
                        onClick = { onProductoClick(producto) },
                        onEditar = {
                            codigoEditando = producto.codigo
                            codigo = producto.codigo
                            nombre = producto.nombre
                            categoria = producto.categoria
                            precio = producto.precio.toInt().toString()
                            stock = producto.stock.toString()
                            stockMinimo = producto.stockMinimo.toString()
                            talla = producto.talla.orEmpty()
                            color = producto.color.orEmpty()
                            modelo = producto.modelo.orEmpty()
                            limpiarErrores()
                            mensajeVisible = null
                            mostrarFormulario = true
                        },
                        onEliminar = {
                            codigoPendienteEliminar = producto.codigo
                            mensajeVisible = null
                        }
                    )
                }
            }
        }
    }

    if (mostrarFormulario) {
        AlertDialog(
            onDismissRequest = {
                mostrarFormulario = false
                codigoEditando = null
                limpiarErrores()
            },
            title = {
                Text(
                    if (codigoEditando == null) {
                        "Agregar producto"
                    } else {
                        "Editar producto"
                    }
                )
            },
            text = {
                Column(
                    modifier = Modifier
                        .heightIn(max = 440.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = codigo,
                        onValueChange = {
                            codigo = it
                            errorCodigo = null
                        },
                        label = { Text("Código") },
                        isError = errorCodigo != null,
                        readOnly = codigoEditando != null,
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    MensajeError(errorCodigo)

                    OutlinedTextField(
                        value = nombre,
                        onValueChange = {
                            nombre = it
                            errorNombre = null
                        },
                        label = { Text("Nombre") },
                        isError = errorNombre != null,
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    MensajeError(errorNombre)

                    OutlinedTextField(
                        value = categoria,
                        onValueChange = {
                            categoria = it
                            errorCategoria = null
                        },
                        label = { Text("Categoría") },
                        isError = errorCategoria != null,
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    MensajeError(errorCategoria)

                    OutlinedTextField(
                        value = precio,
                        onValueChange = {
                            precio = it.filter(Char::isDigit)
                            errorPrecio = null
                        },
                        label = { Text("Precio en pesos") },
                        isError = errorPrecio != null,
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    MensajeError(errorPrecio)

                    OutlinedTextField(
                        value = stock,
                        onValueChange = {
                            stock = it.filter(Char::isDigit)
                            errorStock = null
                        },
                        label = { Text("Stock inicial") },
                        isError = errorStock != null,
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    MensajeError(errorStock)

                    OutlinedTextField(
                        value = stockMinimo,
                        onValueChange = {
                            stockMinimo = it.filter(Char::isDigit)
                            errorStockMinimo = null
                        },
                        label = { Text("Stock mínimo") },
                        isError = errorStockMinimo != null,
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    MensajeError(errorStockMinimo)

                    // Campos opcionales: no se validan
                    OutlinedTextField(
                        value = talla,
                        onValueChange = { talla = it },
                        label = { Text("Talla (opcional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = color,
                        onValueChange = { color = it },
                        label = { Text("Color (opcional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = modelo,
                        onValueChange = { modelo = it },
                        label = { Text("Modelo (opcional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Errores que vienen del servidor (código duplicado, sin conexión, etc.)
                    if (!mensajeVisible.isNullOrBlank() && !esConfirmacion) {
                        Text(
                            text = mensajeVisible.orEmpty(),
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        // La pantalla solo pregunta; las reglas viven en validacion/
                        errorCodigo = validarCodigo(codigo)
                        errorNombre = validarNombre(nombre)
                        errorCategoria = validarCategoria(categoria)
                        errorPrecio = validarPrecio(precio)
                        errorStock = validarStock(stock)
                        errorStockMinimo = validarStockMinimo(stockMinimo)

                        val hayErrores = listOf(
                            errorCodigo,
                            errorNombre,
                            errorCategoria,
                            errorPrecio,
                            errorStock,
                            errorStockMinimo
                        ).any { it != null }

                        if (!hayErrores) {
                            mensajeVisible = null

                            // toInt() es seguro: la validación ya comprobó que son números
                            val solicitud = ProductoRequest(
                                codigo = codigo.trim(),
                                nombre = nombre.trim(),
                                categoria = categoria.trim(),
                                precio = precio.toInt(),
                                stock = stock.toInt(),
                                stockMinimo = stockMinimo.toInt(),
                                talla = talla.trim().ifBlank { null },
                                color = color.trim().ifBlank { null },
                                modelo = modelo.trim().ifBlank { null }
                            )

                            if (codigoEditando == null) {
                                onCrearProducto(solicitud)
                            } else {
                                onActualizarProducto(solicitud)
                            }
                        }
                    }
                ) {
                    Text(
                        if (codigoEditando == null) {
                            "Guardar"
                        } else {
                            "Guardar cambios"
                        }
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        mostrarFormulario = false
                        codigoEditando = null
                        limpiarErrores()
                    }
                ) {
                    Text("Cancelar")
                }
            }
        )
    }

    val productoAEliminar = productos.firstOrNull {
        it.codigo == codigoPendienteEliminar
    }

    productoAEliminar?.let { producto ->
        AlertDialog(
            onDismissRequest = {
                codigoPendienteEliminar = null
            },
            title = {
                Text("Eliminar producto")
            },
            text = {
                Text(
                    "¿Quieres eliminar ${producto.nombre}? " +
                            "Si tiene movimientos asociados, el servidor rechazará la eliminación."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onEliminarProducto(producto.codigo)
                        codigoPendienteEliminar = null
                    }
                ) {
                    Text(
                        "Eliminar",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        codigoPendienteEliminar = null
                    }
                ) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
fun TarjetaProducto(
    producto: Producto,
    onClick: () -> Unit = {},
    onEditar: () -> Unit = {},
    onEliminar: () -> Unit = {}
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        )
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onClick)
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = producto.nombre,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${producto.codigo} · ${producto.categoria} · $${producto.precio.toInt()}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                Column(
                    horizontalAlignment = Alignment.End
                ) {
                    Text(
                        text = "${producto.stock}",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                    EtiquetaEstado(producto)
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = onEditar) {
                    Text("Editar")
                }

                TextButton(onClick = onEliminar) {
                    Text(
                        "Eliminar",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

@Composable
fun EtiquetaEstado(producto: Producto) {
    val texto: String
    val fondo: Color
    val colorTexto: Color

    when {
        producto.stock == 0 -> {
            texto = "Agotado"
            fondo = AgotadoFondo
            colorTexto = AgotadoTexto
        }

        producto.stockBajo -> {
            texto = "Stock bajo"
            fondo = StockBajoFondo
            colorTexto = StockBajoTexto
        }

        else -> {
            texto = "Disponible"
            fondo = DisponibleFondo
            colorTexto = DisponibleTexto
        }
    }

    Surface(
        color = fondo,
        shape = RoundedCornerShape(50)
    ) {
        Text(
            text = texto,
            color = colorTexto,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(
                horizontal = 10.dp,
                vertical = 4.dp
            )
        )
    }
}