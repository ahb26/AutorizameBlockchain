package com.autorizame.autorizame.Modelos;

import com.autorizame.autorizame.Enumerados.EnumEstadoPedido;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "pedidos")
public class Pedido {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String descripcion;

    @ManyToOne(optional = false)
    @JoinColumn(name = "destinatario_id")
    private Usuario destinatario;

    @Enumerated(EnumType.STRING)
    private EnumEstadoPedido estado;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
        name = "pedido_productos",
        joinColumns = @JoinColumn(name = "pedido_id"),
        inverseJoinColumns = @JoinColumn(name = "producto_id")
    )
    private List<Producto> productos = new ArrayList<>();

    @ManyToOne(optional = false)
    @JoinColumn(name = "empresa_id")
    private UsuarioEmpresa empresa;

    @ManyToOne
    @JoinColumn(name = "repartidor_id")
    private UsuarioRepartidor repartidorAsignado;

    protected Pedido() {
        // Constructor requerido por JPA
    }

    public Pedido(Long id, String descripcion, Usuario destinatario, EnumEstadoPedido estado, List<Producto> productos, UsuarioEmpresa empresa) {
        this.id = id;
        this.descripcion = descripcion;
        this.destinatario = destinatario;
        this.estado = estado;
        this.productos = productos;
        this.empresa = empresa;
        this.repartidorAsignado = null;
    }

    public Pedido(String descripcion, Usuario destinatario, EnumEstadoPedido estado, List<Producto> productos, UsuarioEmpresa empresa) {
        this.descripcion = descripcion;
        this.destinatario = destinatario;
        this.estado = estado;
        this.productos = productos;
        this.empresa = empresa;
        this.repartidorAsignado = null;
    }

    public void anadirProducto(Producto producto) {
        if (producto == null) {
            throw new IllegalArgumentException("El producto no puede ser nulo.");
        }
        this.productos.add(producto);
    }

    public void quitarProducto(Producto producto) {
        if (producto == null) {
            throw new IllegalArgumentException("El producto no puede ser nulo.");
        }
        this.productos.remove(producto);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public Usuario getDestinatario() {
        return destinatario;
    }

    public void setDestinatario(Usuario destinatario) {
        this.destinatario = destinatario;
    }

    public EnumEstadoPedido getEstado() {
        return estado;
    }

    public void setEstado(EnumEstadoPedido estado) {
        this.estado = estado;
    }

    public List<Producto> getProductos() {
        return productos;
    }

    public void setProductos(List<Producto> productos) {
        this.productos = productos;
    }

    public UsuarioEmpresa getEmpresa() {
        return empresa;
    }

    public void setEmpresa(UsuarioEmpresa empresa) {
        this.empresa = empresa;
    }

    public UsuarioRepartidor getRepartidorAsignado() {
        return repartidorAsignado;
    }

    public void setRepartidorAsignado(UsuarioRepartidor repartidorAsignado) {
        this.repartidorAsignado = repartidorAsignado;
    }

}