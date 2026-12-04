
package com.Ferrestock.tienda.model;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;
import lombok.Data;

@Data
@Entity
@Table(name = "productos")
public class Producto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idproductos")
    private Integer idProducto;

    @Column(name = "nombre", length = 125, nullable = false)
    private String nombre;

    @Column(name = "descripcion", columnDefinition = "TEXT")
    private String descripcion;

    @Column(name = "precio", precision = 10, scale = 2, nullable = false)
    private BigDecimal precio;

    @Column(name = "stock", nullable = false)
    private Integer stock;

    @JsonIgnore
    @ManyToOne(optional = false)
    @JoinColumn(name = "categorias_idcategorias", nullable = false)
    private Categoria categoria;

    @JsonProperty("idCategoria")
    public Integer getIdCategoria() {
        return categoria != null ? categoria.getIdCategoria() : null;
    }

    @JsonProperty("idCategoria")
    public void setIdCategoria(Integer idCategoria) {
        if (idCategoria == null) {
            this.categoria = null;
        } else {
            this.categoria = new Categoria();
            this.categoria.setIdCategoria(idCategoria);
        }
    }
}
