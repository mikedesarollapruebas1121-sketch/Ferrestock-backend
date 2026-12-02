package com.Ferrestock.tienda.model;

import java.util.List;
import lombok.Data;

@Data
public class FacturaDetalle {

    private Factura factura;
    private Cliente cliente;
    private List<DetalleProductoFactura> productos;
}