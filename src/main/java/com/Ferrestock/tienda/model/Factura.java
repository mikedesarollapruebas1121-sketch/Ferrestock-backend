
package com.Ferrestock.tienda.model;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Data;

@Data
@Entity
@Table(name = "facturas")
public class Factura {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idfacturas")
    private Integer idFactura;

    @Column(nullable = false)
    private LocalDate fecha;

    @Column(precision = 10, scale = 2, nullable = false)
    private BigDecimal total;

    @JsonIgnore
    @ManyToOne(optional = false)
    @JoinColumn(name = "usuarios_idusuarios", nullable = false)
    private Usuario usuario;

    @JsonIgnore
    @ManyToOne(optional = false)
    @JoinColumn(name = "clientes_idclientes", nullable = false)
    private Cliente cliente;

    @JsonProperty("idUsuario")
    public Integer getIdUsuario() {
        return usuario != null ? usuario.getIdUsuario() : null;
    }

    @JsonProperty("idUsuario")
    public void setIdUsuario(Integer idUsuario) {
        if (idUsuario == null) {
            this.usuario = null;
        } else {
            this.usuario = new Usuario();
            this.usuario.setIdUsuario(idUsuario);
        }
    }

    @JsonProperty("idCliente")
    public Integer getIdCliente() {
        return cliente != null ? cliente.getIdCliente() : null;
    }

    @JsonProperty("idCliente")
    public void setIdCliente(Integer idCliente) {
        if (idCliente == null) {
            this.cliente = null;
        } else {
            this.cliente = new Cliente();
            this.cliente.setIdCliente(idCliente);
        }
    }
}
