package com.Ferrestock.tienda.service;

import com.Ferrestock.tienda.model.Producto;
import com.Ferrestock.tienda.repository.ProductoRepository;
import java.util.List;
import java.math.BigDecimal;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import com.Ferrestock.tienda.model.Categoria;
import com.Ferrestock.tienda.repository.CategoriaRepository;

@Service
public class ProductoService {

    private final ProductoRepository productoRepository;
    private final CategoriaRepository categoriaRepository;
    

    public ProductoService(ProductoRepository p,
            CategoriaRepository c) {
            this.productoRepository = p;
            this.categoriaRepository = c;
    }

    public List<Producto> ListarProductos() {
        return productoRepository.findAll();
    }
    public Page<Producto> listarPaginados(
        int pagina, String busqueda,
        Integer categoria, String estado) {

    if (pagina < 0) {
        throw new ResponseStatusException(
            HttpStatus.BAD_REQUEST, "Página inválida"
        );
    }

    PageRequest paginacion = PageRequest.of(
        pagina, 10, Sort.by("idProducto").descending()
    );

    return productoRepository.buscarProductos(
        busqueda.trim(), categoria, estado, paginacion
    );
}

    public Producto unProducto(Integer id) {
        return productoRepository.findById(id).orElseThrow(
            () -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Producto no existente"
            )
        );
    }

    public Producto registrarProducto(Producto prod) {
        validarProducto(prod);
        return productoRepository.save(prod);
    }

    public void borrarProducto(Integer id) {
        productoRepository.delete(unProducto(id));
    }

    public Producto modificarProducto(Integer id, Producto prod) {
        validarProducto(prod);

        Producto actualOExistente = unProducto(id);

        actualOExistente.setNombre(prod.getNombre());
        actualOExistente.setDescripcion(prod.getDescripcion());
        actualOExistente.setPrecio(prod.getPrecio());
        actualOExistente.setStock(prod.getStock());
        actualOExistente.setCategoria(prod.getCategoria());

        return productoRepository.save(actualOExistente);
    }

    private void validarProducto(Producto prod) {

        if (prod == null ||
            prod.getNombre() == null ||
            prod.getNombre().isBlank()) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Nombre del producto obligatorio"
            );
        }
    
            Categoria categoria = categoriaRepository
            .findById(prod.getIdCategoria())
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "La categoría no existe"
            ));

            prod.setCategoria(categoria);

        if (prod.getPrecio() == null ||
            prod.getPrecio().compareTo(BigDecimal.ZERO) < 0) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "El precio debe ser mayor o igual a cero"
            );
        }

        if (prod.getStock() == null || prod.getStock() < 0) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "El stock no puede ser negativo"
            );
        }

        if (prod.getIdCategoria() == null) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "La categoría es obligatoria"
            );
        }

        prod.setNombre(prod.getNombre().trim());
    }
}

