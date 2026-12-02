package com.Ferrestock.tienda.controller;

import com.Ferrestock.tienda.model.Producto;
import com.Ferrestock.tienda.service.ProductoService;
import com.Ferrestock.tienda.service.ImagenProductoService;
import java.util.List;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.springframework.core.io.Resource;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.data.domain.Page;

@CrossOrigin(origins = {
    "http://localhost:5173",
    "http://localhost:5174",
    "http://localhost:5175"
})
@RestController
@RequestMapping("/api/producto")
public class ProductoController {

    private final ProductoService productoService;
    private final ImagenProductoService imagenService;

    public ProductoController(ProductoService ps,
                              ImagenProductoService is) {
        this.productoService = ps;
        this.imagenService = is;
    }

    @GetMapping("/")
    public List<Producto> listar() {
        return productoService.ListarProductos();
    }
    
    @GetMapping("/paginados")
    public Page<Producto> listarPaginados(
        @RequestParam(defaultValue = "0") int pagina,
        @RequestParam(defaultValue = "") String busqueda,
        @RequestParam(required = false) Integer categoria,
        @RequestParam(defaultValue = "todos") String estado) {

        return productoService.listarPaginados(
            pagina, busqueda, categoria, estado
        );
    }

    @GetMapping("/{id}")
    public Producto mostrarProducto(@PathVariable Integer id) {
        return productoService.unProducto(id);
    }

    @PostMapping("/")
    @ResponseStatus(HttpStatus.CREATED)
    public Producto registrar(@RequestBody Producto prod) {
        return productoService.registrarProducto(prod);
    }
    
    @PostMapping("/masivo")
        @ResponseStatus(HttpStatus.CREATED)
        public List<Producto> registrarMasivo(@RequestBody List<Producto> productos) {
            return productos.stream()
                .map(productoService::registrarProducto)
                .toList();
        }

    @PutMapping("/{id}")
    public Producto actualizar(@PathVariable Integer id,
                               @RequestBody Producto prod) {
        return productoService.modificarProducto(id, prod);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void suprimir(@PathVariable Integer id) {
        productoService.borrarProducto(id);
    }

    @PostMapping("/{id}/imagen")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void subirImagen(@PathVariable Integer id,
                            @RequestParam("archivo") MultipartFile archivo)
                            throws IOException {

        productoService.unProducto(id);
        imagenService.guardar(id, archivo);
    }

    @GetMapping("/{id}/imagen")
    public ResponseEntity<Resource> obtenerImagen(@PathVariable Integer id) {

        productoService.unProducto(id);
        Path ruta = imagenService.obtener(id);

        if (!Files.exists(ruta)) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok()
            .contentType(MediaType.IMAGE_JPEG)
            .body(new FileSystemResource(ruta));
    }
}