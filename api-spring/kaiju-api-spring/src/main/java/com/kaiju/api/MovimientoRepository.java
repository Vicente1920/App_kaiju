package com.kaiju.api;

import org.springframework.data.jpa.repository.JpaRepository;

public interface MovimientoRepository extends JpaRepository<Movimiento, Integer> {
long countByCodigoProducto(String codigoProducto);

}