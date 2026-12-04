package com.Ferrestock.tienda.repository;

import com.Ferrestock.tienda.model.Producto;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ProductoRepository extends JpaRepository<Producto, Integer> {

    List<Producto> findByNombre(String texto);

    @Query("""
        SELECT p FROM Producto p
        WHERE (
            LOWER(p.nombre) LIKE LOWER(CONCAT('%', :busqueda, '%'))
            OR CAST(p.idProducto AS string) LIKE CONCAT('%', :busqueda, '%')
        )
        AND (:categoria IS NULL OR p.categoria.idCategoria = :categoria)
        AND (
            :estado = 'todos'
            OR (:estado = 'disponible' AND p.stock > 0)
            OR (:estado = 'bajo' AND p.stock BETWEEN 1 AND 5)
            OR (:estado = 'agotado' AND p.stock = 0)
        )
        """)
    Page<Producto> buscarProductos(
        @Param("busqueda") String busqueda,
        @Param("categoria") Integer categoria,
        @Param("estado") String estado,
        Pageable pageable
    );
}