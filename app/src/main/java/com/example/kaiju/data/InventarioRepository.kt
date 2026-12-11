package com.example.kaiju.data

import androidx.room.withTransaction
import com.example.kaiju.model.Movimiento
import com.example.kaiju.model.Producto
import com.example.kaiju.red.ClienteRed
import com.example.kaiju.red.MovimientoRequest
import com.example.kaiju.red.ProductoRequest
import kotlinx.coroutines.flow.Flow

class InventarioRepository(private val db: KaijuDatabase) {

    private val dao = db.inventarioDao()

    val productos: Flow<List<Producto>> = dao.observarProductos()
    val movimientos: Flow<List<Movimiento>> = dao.observarMovimientos()

    suspend fun contarProductos(): Int = dao.contarProductos()

    suspend fun crearProductoEnServidor(producto: ProductoRequest) {
        ClienteRed.productosApi.crear(producto)
    }

    suspend fun obtenerProducto(codigo: String): Producto? =
        dao.obtenerProducto(codigo)

    suspend fun insertarProductos(lista: List<Producto>) =
        dao.insertarProductos(lista)

    suspend fun aplicarMovimiento(producto: Producto, movimiento: Movimiento) {
        db.withTransaction {
            dao.actualizarProducto(producto)
            dao.insertarMovimiento(movimiento)
        }
    }

    suspend fun sincronizar() {
        val productosServidor = ClienteRed.productosApi.listar()
        val movimientosServidor = ClienteRed.movimientosApi.listar()

        db.withTransaction {
            dao.borrarProductos()
            dao.borrarMovimientos()
            dao.insertarProductos(productosServidor)
            dao.insertarMovimientos(movimientosServidor)
        }
    }

    suspend fun registrarEnServidor(
        codigo: String,
        tipo: String,
        cantidad: Int,
        motivo: String
    ) {
        ClienteRed.movimientosApi.registrar(
            MovimientoRequest(
                codigoProducto = codigo,
                tipo = tipo,
                cantidad = cantidad,
                motivo = motivo
            )
        )
    }

    suspend fun actualizarProductoEnServidor(producto: ProductoRequest) {
        val actualizado = ClienteRed.productosApi.actualizar(
            producto.codigo,
            producto
        )

        db.withTransaction {
            dao.insertarProductos(listOf(actualizado))
        }
    }

    suspend fun eliminarProductoEnServidor(codigo: String) {
        ClienteRed.productosApi.eliminar(codigo)
        dao.borrarProducto(codigo)
    }
}