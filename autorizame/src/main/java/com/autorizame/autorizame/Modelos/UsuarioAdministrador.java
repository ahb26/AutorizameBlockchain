package com.autorizame.autorizame.Modelos;

import com.autorizame.autorizame.Enumerados.EnumEstadoCuenta;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("ADMIN")
public class UsuarioAdministrador extends Usuario {

    protected UsuarioAdministrador() {
        // Constructor requerido por JPA
    }

    public UsuarioAdministrador(String nombre, String email, String contrasenia, String direccionBlockchain) {
        super(nombre, email, contrasenia, direccionBlockchain, EnumEstadoCuenta.REGISTRADO);
    }

    public void setEstadoCuenta(Usuario usuario, EnumEstadoCuenta estadoCuenta) {
        if (this.getEstadoCuenta() == EnumEstadoCuenta.NOREGISTRADO) {
            throw new IllegalStateException("No se puede cambiar el estado de un usuario no registrado.");
        }

        usuario.cambiarEstadoCuenta(estadoCuenta);
    }
}
