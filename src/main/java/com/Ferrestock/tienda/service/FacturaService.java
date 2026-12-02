package com.Ferrestock.tienda.service;

import com.Ferrestock.tienda.model.*;
import com.Ferrestock.tienda.repository.*;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

@Service
public class FacturaService {

    private final FacturaRepository facturaRepository;
    private final DetalleFacturaRepository detalles;
    private final ClienteService clientes;
    private final ProductoService productos;

    public FacturaService(FacturaRepository fr,
            DetalleFacturaRepository d,
            ClienteService c, ProductoService p) {

        facturaRepository = fr;
        detalles = d;
        clientes = c;
        productos = p;
    }

    public List<Factura> listarFacturas() {
        return facturaRepository.findAll();
    }

    public Factura consultarFactura(Integer id) {
        return facturaRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Factura no encontrada"
            ));
    }

    public FacturaDetalle consultarDetalle(Integer id) {

        Factura factura = consultarFactura(id);

        FacturaDetalle resultado = new FacturaDetalle();

        resultado.setFactura(factura);
        resultado.setCliente(
            clientes.unCliente(factura.getIdCliente())
        );

        resultado.setProductos(
            detalles.findByIdFactura(id)
                .stream()
                .map(this::convertirDetalle)
                .toList()
        );

        return resultado;
    }
    
    public Page<FacturaResumen> listarPaginadas(int pagina) {

    PageRequest paginacion = PageRequest.of(
    pagina, 10,
    Sort.by("fecha", "idFactura").descending()
    );

    return facturaRepository.findAll(paginacion)
            .map(this::convertirResumen);
}

        private FacturaResumen convertirResumen(Factura factura) {

            Cliente cliente = clientes.unCliente(factura.getIdCliente());

            FacturaResumen resumen = new FacturaResumen();

            resumen.setIdFactura(factura.getIdFactura());
            resumen.setFecha(factura.getFecha());
            resumen.setIdUsuario(factura.getIdUsuario());
            resumen.setNombreCliente(cliente.getNombre());
            resumen.setDocumento(cliente.getDocumento());
            resumen.setTotal(factura.getTotal());

            return resumen;
        }

    private DetalleProductoFactura convertirDetalle(DetalleFactura d) {

        Producto producto = productos.unProducto(d.getIdProducto());

        DetalleProductoFactura resultado = new DetalleProductoFactura();

        resultado.setIdProducto(d.getIdProducto());
        resultado.setNombre(producto.getNombre());
        resultado.setCantidad(d.getCantidad());
        resultado.setPrecioUnitario(d.getPrecioUnitario());

        resultado.setSubtotal(
            d.getPrecioUnitario().multiply(
                BigDecimal.valueOf(d.getCantidad())
            )
        );

        return resultado;
    }
}