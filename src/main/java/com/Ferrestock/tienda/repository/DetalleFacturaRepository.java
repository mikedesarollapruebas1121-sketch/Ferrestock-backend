
package com.Ferrestock.tienda.repository;

import com.Ferrestock.tienda.model.DetalleFactura;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface DetalleFacturaRepository
        extends JpaRepository<DetalleFactura, Integer> {

    @Query("SELECT d FROM DetalleFactura d WHERE d.factura.idFactura = :idFactura")
    List<DetalleFactura> findByIdFactura(
            @Param("idFactura") Integer idFactura);
}
