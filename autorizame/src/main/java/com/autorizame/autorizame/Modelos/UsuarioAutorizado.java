package com.autorizame.autorizame.Modelos;

import com.autorizame.autorizame.Enumerados.EnumEstadoCuenta;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("AUTORIZADO")
public class UsuarioAutorizado extends Usuario {

    @Column(unique = true)
    private String identificacion; // No modificable
    private String telefono;

    protected UsuarioAutorizado() {
        // Constructor requerido por JPA
    }

    public UsuarioAutorizado(String nombre, String identificacion, String direccionBlockchain ,String telefono) {
        super(nombre, null, null, direccionBlockchain, EnumEstadoCuenta.NOREGISTRADO); // Ajustar según los parámetros del constructor de Usuario
        this.identificacion = identificacion;
        this.telefono = telefono;
    }

    public String getIdentificacion() {
        return identificacion;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    @Override
    public void actualizarDatosUsuario(String nombre, String email, String contrasenia, String direccionBlockchain) {
        throw new UnsupportedOperationException("UsuarioAutorizado no puede actualizar estos datos.");
    }

    @Override
    public void darseDeBaja() throws Exception {
        throw new UnsupportedOperationException("UsuarioAutorizado no puede darse de baja por si mismo.");
    }

}