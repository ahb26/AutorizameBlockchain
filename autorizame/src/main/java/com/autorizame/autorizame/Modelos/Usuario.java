package com.autorizame.autorizame.Modelos;

import java.time.LocalDateTime;

import com.autorizame.autorizame.Enumerados.EnumEstadoCuenta;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

@Entity
@Table(name = "usuarios")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "tipo_usuario")
public abstract class Usuario implements IUsuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    private EnumEstadoCuenta estadoCuenta;

    private String nombre;

    @Column(unique = true)
    private String email;

    private String contrasenia;

    private String direccionBlockchain;

    private LocalDateTime fechaRegistro;
    
    private LocalDateTime fechaBaja;

    protected Usuario() {
        // Constructor requerido por JPA
    }

    public Usuario(String nombre, String email, String contrasenia, String direccionBlockchain, EnumEstadoCuenta estadoCuenta) {
        this.nombre = nombre;
        this.email = email;
        this.contrasenia = contrasenia;
        this.direccionBlockchain = direccionBlockchain;
        this.estadoCuenta = estadoCuenta;
        this.fechaRegistro = LocalDateTime.now();
        this.fechaBaja = null;
    }

    @PrePersist
    protected void prePersist() {
        if (this.fechaRegistro == null) {
            this.fechaRegistro = LocalDateTime.now();
        }
    }

    public Long getId() {
        return id;
    }

    @Override
    public void actualizarDatosUsuario(String nombre, String email, String contrasenia, String direccionBlockchain) {
        this.nombre = nombre;
        this.email = email;
        this.contrasenia = contrasenia;
        this.direccionBlockchain = direccionBlockchain;
    }

    @Override
    public EnumEstadoCuenta getEstadoCuenta() {
        return this.estadoCuenta;
    }

    @Override
    public void darseDeBaja() throws Exception {
        this.cambiarEstadoCuenta(EnumEstadoCuenta.BAJA);
        this.setFechaBaja(LocalDateTime.now());
    } 

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getContrasenia() {
        return contrasenia;
    }

    public void setContrasenia(String contrasenia) {
        this.contrasenia = contrasenia;
    }

    public String getDireccionBlockchain() {
        return direccionBlockchain;
    }

    public void setDireccionBlockchain(String direccionBlockchain) {
        this.direccionBlockchain = direccionBlockchain;
    }

    protected void cambiarEstadoCuenta(EnumEstadoCuenta estadoCuenta) {
        this.estadoCuenta = estadoCuenta;
    }

    public LocalDateTime getFechaRegistro() {
        return fechaRegistro;
    }

    public void setFechaRegistro(LocalDateTime fechaRegistro) {
        this.fechaRegistro = fechaRegistro;
    }

    public LocalDateTime getFechaBaja() {
        return fechaBaja;
    }

    public void setFechaBaja(LocalDateTime fechaBaja) {
        this.fechaBaja = fechaBaja;
    }

}
