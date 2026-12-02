
package com.Ferrestock.tienda.repository;

import com.Ferrestock.tienda.model.Factura;
import org.springframework.data.jpa.repository.JpaRepository;
import java.math.BigDecimal;
import org.springframework.data.jpa.repository.Query;

public interface FacturaRepository
        extends JpaRepository<Factura, Integer> {
    @Query("SELECT COALESCE(SUM(f.total), 0) FROM Factura f")
    BigDecimal totalVentas();
}
