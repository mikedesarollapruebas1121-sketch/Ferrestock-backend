package com.Ferrestock.tienda.service;

import com.Ferrestock.tienda.model.DashboardResumen;
import com.Ferrestock.tienda.repository.*;
import org.springframework.stereotype.Service;

@Service
public class DashboardService {

    private final ProductoRepository productos;
    private final ClienteRepository clientes;
    private final FacturaRepository facturas;

    public DashboardService(ProductoRepository productos,
            ClienteRepository clientes, FacturaRepository facturas) {
        this.productos = productos;
        this.clientes = clientes;
        this.facturas = facturas;
    }

    public DashboardResumen consultarResumen() {
        DashboardResumen resumen = new DashboardResumen();

        resumen.setTotalProductos(productos.count());
        resumen.setTotalClientes(clientes.count());
        resumen.setTotalFacturas(facturas.count());
        resumen.setTotalVentas(facturas.totalVentas());

        return resumen;
    }
}