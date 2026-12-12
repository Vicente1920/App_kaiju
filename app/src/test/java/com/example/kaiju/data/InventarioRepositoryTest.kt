package com.example.kaiju.data

import com.example.kaiju.red.ClienteRed
import com.example.kaiju.red.ProductoRequest
import com.example.kaiju.red.ProductosApi
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.coVerifyOrder
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.unmockkAll
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertSame
import org.junit.Test
import retrofit2.HttpException

class InventarioRepositoryTest {

    // Mocks: copias falsas, así no usamos Room ni el servidor de verdad
    private val dao = mockk<InventarioDao>(relaxed = true)
    private val db = mockk<KaijuDatabase>()
    private val api = mockk<ProductosApi>()

    // Arma el repositorio conectado a los mocks
    private fun crearRepositorio(): InventarioRepository {
        every { db.inventarioDao() } returns dao
        mockkObject(ClienteRed)
        every { ClienteRed.productosApi } returns api
        return InventarioRepository(db)
    }

    // Deja todo limpio después de cada test
    @After
    fun limpiar() {
        unmockkAll()
    }

    @Test
    fun eliminar_producto_llama_al_servidor_y_despues_borra_en_room() = runTest {
        val repositorio = crearRepositorio()
        coEvery { api.eliminar("KJ-001") } returns Unit

        repositorio.eliminarProductoEnServidor("KJ-001")

        coVerifyOrder {
            api.eliminar("KJ-001")
            dao.borrarProducto("KJ-001")
        }
    }

    @Test
    fun eliminar_producto_rechazado_por_el_servidor_no_borra_en_room() = runTest {
        val repositorio = crearRepositorio()
        val error409 = mockk<HttpException>()
        coEvery { api.eliminar("KJ-001") } throws error409

        val resultado = runCatching {
            repositorio.eliminarProductoEnServidor("KJ-001")
        }

        assertSame(error409, resultado.exceptionOrNull())
        coVerify(exactly = 0) { dao.borrarProducto(any()) }
    }

    @Test
    fun actualizar_producto_rechazado_por_el_servidor_no_toca_room() = runTest {
        val repositorio = crearRepositorio()
        val solicitud = ProductoRequest(
            codigo = "KJ-001",
            nombre = "Polera Kaiju Negra M",
            categoria = "Ropa",
            precio = 12990,
            stock = 24,
            stockMinimo = 5
        )
        val error404 = mockk<HttpException>()
        coEvery { api.actualizar("KJ-001", solicitud) } throws error404

        val resultado = runCatching {
            repositorio.actualizarProductoEnServidor(solicitud)
        }

        assertSame(error404, resultado.exceptionOrNull())
        coVerify(exactly = 0) { dao.insertarProductos(any()) }
    }
}