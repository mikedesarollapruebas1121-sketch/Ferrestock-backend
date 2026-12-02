package com.Ferrestock.tienda.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Data;

@Data
public class FacturaResumen {

    private Integer idFactura;
    private LocalDate fecha;
    private Integer idUsuario;
    private String nombreCliente;
    private String documento;
    private BigDecimal total;
}