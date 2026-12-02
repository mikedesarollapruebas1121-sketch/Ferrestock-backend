package com.Ferrestock.tienda.model;

import java.math.BigDecimal;
import lombok.Data;

@Data
public class DashboardResumen {

    private Long totalProductos;
    private Long totalClientes;
    private Long totalFacturas;
    private BigDecimal totalVentas;
}