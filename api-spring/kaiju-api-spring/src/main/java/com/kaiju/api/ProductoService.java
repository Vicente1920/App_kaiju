package com.kaiju.api;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ProductoService {

    private static final String MENSAJE_DUPLICADO =
            "Ya existe un producto con ese código";

    private final ProductoRepository productoRepository;
    private final MovimientoRepository movimientoRepository;

    public ProductoService(
            ProductoRepository productoRepository,
            MovimientoRepository movimientoRepository
    ) {
        this.productoRepository = productoRepository;
        this.movimientoRepository = movimientoRepository;
    }

    @Transactional
    public Producto crear(ProductoRequest solicitud) {
        if (productoRepository.existsById(solicitud.getCodigo())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    MENSAJE_DUPLICADO
            );
        }

        Producto producto = new Producto();
        producto.setCodigo(solicitud.getCodigo());
        producto.setNombre(solicitud.getNombre());
        producto.setCategoria(solicitud.getCategoria());
        producto.setPrecio(solicitud.getPrecio());
        producto.setStock(solicitud.getStock());
        producto.setStockMinimo(solicitud.getStockMinimo());
        producto.setTalla(solicitud.getTalla());
        producto.setColor(solicitud.getColor());
        producto.setModelo(solicitud.getModelo());

        try {
            return productoRepository.saveAndFlush(producto);
        } catch (DataIntegrityViolationException error) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    MENSAJE_DUPLICADO
            );
        }
    }

    @Transactional
    public Producto actualizar(String codigo, ProductoRequest solicitud) {
        Producto producto = productoRepository.findById(codigo)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Producto no encontrado"
                ));

        if (!codigo.equals(solicitud.getCodigo())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El codigo del producto no se puede cambiar"
            );
        }

        producto.setNombre(solicitud.getNombre());
        producto.setCategoria(solicitud.getCategoria());
        producto.setPrecio(solicitud.getPrecio());
        producto.setStock(solicitud.getStock());
        producto.setStockMinimo(solicitud.getStockMinimo());
        producto.setTalla(solicitud.getTalla());
        producto.setColor(solicitud.getColor());
        producto.setModelo(solicitud.getModelo());

        return productoRepository.saveAndFlush(producto);
    }

    @Transactional
    public void eliminar(String codigo) {
        Producto producto = productoRepository.findById(codigo)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Producto no encontrado"
                ));

        if (movimientoRepository.countByCodigoProducto(codigo) > 0) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "No se puede eliminar: el producto tiene movimientos asociados"
            );
        }

        productoRepository.delete(producto);
    }
}