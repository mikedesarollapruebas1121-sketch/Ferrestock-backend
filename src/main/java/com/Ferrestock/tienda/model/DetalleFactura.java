
package com.Ferrestock.tienda.model;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;
import lombok.Data;

@Data
@Entity
@Table(name = "detalle_factura")
public class DetalleFactura {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "iddetalle_factura")
    private Integer idDetalleFactura;

    @Column(nullable = false)
    private Integer cantidad;

    @JsonIgnore
    @ManyToOne(optional = false)
    @JoinColumn(name = "productos_idproductos", nullable = false)
    private Producto producto;

    @JsonIgnore
    @ManyToOne(optional = false)
    @JoinColumn(name = "facturas_idfacturas", nullable = false)
    private Factura factura;

    @Column(name = "precio_unitario", precision = 10,
            scale = 2, nullable = false)
    private BigDecimal precioUnitario;

    @JsonProperty("idProducto")
    public Integer getIdProducto() {
        return producto != null ? producto.getIdProducto() : null;
    }

    @JsonProperty("idFactura")
    public Integer getIdFactura() {
        return factura != null ? factura.getIdFactura() : null;
    }
}
