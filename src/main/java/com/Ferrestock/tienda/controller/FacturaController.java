package com.Ferrestock.tienda.controller;

import com.Ferrestock.tienda.model.*;
import com.Ferrestock.tienda.service.*;
import java.util.List;
import org.springframework.web.bind.annotation.*;
import org.springframework.data.domain.Page;

@RestController
@RequestMapping("/api/factura")
@CrossOrigin(origins = {
    "http://localhost:5173",
    "http://localhost:5174",
    "http://localhost:5175"
})
public class FacturaController {

    private final FacturaService facturas;
    private final RegistroFacturaService registro;

    public FacturaController(FacturaService f,
            RegistroFacturaService r) {
        facturas = f;
        registro = r;
    }

    @GetMapping("/")
    public List<Factura> listar() {
        return facturas.listarFacturas();
    }

    @GetMapping("/{id}/detalle")
    public FacturaDetalle consultarDetalle(@PathVariable Integer id) {
        return facturas.consultarDetalle(id);
    }

    @PostMapping("/")
    public Factura registrar(@RequestBody SolicitudFactura solicitud) {
        return registro.registrar(solicitud);
    }
    
    @GetMapping("/paginadas")
        public Page<FacturaResumen> listarPaginadas(
                @RequestParam(defaultValue = "0") int pagina) {

            return facturas.listarPaginadas(pagina);
        }
}