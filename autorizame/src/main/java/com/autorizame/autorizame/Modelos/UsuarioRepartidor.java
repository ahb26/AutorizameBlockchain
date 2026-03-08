package com.autorizame.autorizame.Modelos;

import com.autorizame.autorizame.Enumerados.EnumEstadoCuenta;
import com.autorizame.autorizame.Enumerados.EnumEstadoRepartidor;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

@Entity
@DiscriminatorValue("REPARTIDOR")
public class UsuarioRepartidor extends Usuario {

    private String telefonoRepartidor;

    @Enumerated(EnumType.STRING)
    private EnumEstadoRepartidor estadoRepartidor;

    protected UsuarioRepartidor() {
        // Constructor requerido por JPA
    }

    public UsuarioRepartidor(String nombre, String email, String telefonoRepartidor) {
        super(nombre, email, null, null, EnumEstadoCuenta.REGISTRADO);
        this.telefonoRepartidor = telefonoRepartidor;
        this.estadoRepartidor = EnumEstadoRepartidor.FICHADO_SALIDA;
    }

    public String getTelefonoRepartidor() {
        return telefonoRepartidor;
    }

    public void setTelefonoRepartidor(String telefonoRepartidor) {
        this.telefonoRepartidor = telefonoRepartidor;
    }

    public EnumEstadoRepartidor getEstadoRepartidor() {
        return estadoRepartidor;
    }

    public void setEstadoRepartidor(EnumEstadoRepartidor estadoRepartidor) {
        this.estadoRepartidor = estadoRepartidor;
    }

}
