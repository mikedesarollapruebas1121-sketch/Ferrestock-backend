
package com.Ferrestock.tienda.service;

import com.Ferrestock.tienda.model.*;
import com.Ferrestock.tienda.repository.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class RegistroFacturaService {

    private final FacturaRepository facturas;
    private final DetalleFacturaRepository detalles;
    private final ProductoService productos;
    private final ClienteService clientes;
    private final UsuarioRepository usuarios;

    public RegistroFacturaService(FacturaRepository f,
            DetalleFacturaRepository d, ProductoService p,
            ClienteService c, UsuarioRepository u) {
        facturas = f;
        detalles = d;
        productos = p;
        clientes = c;
        usuarios = u;
    }

    @Transactional
    public Factura registrar(SolicitudFactura solicitud) {

        if (solicitud == null || solicitud.getProductos() == null
                || solicitud.getProductos().isEmpty())
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Carrito vacío");

        if (solicitud.getIdUsuario() == null)
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Usuario obligatorio");

        Usuario usuario = usuarios.findById(solicitud.getIdUsuario())
                .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Usuario no existente"));

        Cliente cliente = solicitud.getCliente() != null
                ? clientes.buscarORegistrar(solicitud.getCliente())
                : clientes.unCliente(solicitud.getIdCliente());

        Factura factura = new Factura();
        factura.setFecha(LocalDate.now());
        factura.setUsuario(usuario);
        factura.setCliente(cliente);
        factura.setTotal(BigDecimal.ZERO);

        factura = facturas.save(factura);

        BigDecimal total = BigDecimal.ZERO;

        for (ItemFactura item : solicitud.getProductos()) {

            if (item == null || item.getIdProducto() == null
                    || item.getCantidad() == null || item.getCantidad() <= 0)
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "Producto o cantidad inválida");

            Producto p = productos.unProducto(item.getIdProducto());

            if (p.getStock() < item.getCantidad())
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "Stock insuficiente");

            DetalleFactura detalle = new DetalleFactura();
            detalle.setFactura(factura);
            detalle.setProducto(p);
            detalle.setCantidad(item.getCantidad());
            detalle.setPrecioUnitario(p.getPrecio());

            detalles.save(detalle);

            total = total.add(p.getPrecio().multiply(
                    BigDecimal.valueOf(item.getCantidad())));

            p.setStock(p.getStock() - item.getCantidad());
        }

        factura.setTotal(total);

        return facturas.save(factura);
    }
}
