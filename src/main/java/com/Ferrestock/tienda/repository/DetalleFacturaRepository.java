package com.Ferrestock.tienda.repository;

import com.Ferrestock.tienda.model.DetalleFactura;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DetalleFacturaRepository
        extends JpaRepository<DetalleFactura, Integer> {

    List<DetalleFactura> findByIdFactura(Integer idFactura);
}