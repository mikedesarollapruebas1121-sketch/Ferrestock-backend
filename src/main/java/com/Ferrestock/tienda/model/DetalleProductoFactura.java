package com.Ferrestock.tienda.model;

import java.math.BigDecimal;
import lombok.Data;

@Data
public class DetalleProductoFactura {

    private Integer idProducto;
    private String nombre;
    private Integer cantidad;
    private BigDecimal precioUnitario;
    private BigDecimal subtotal;
}