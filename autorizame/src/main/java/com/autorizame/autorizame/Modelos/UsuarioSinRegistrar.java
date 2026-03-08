package com.autorizame.autorizame.Modelos;

import com.autorizame.autorizame.Enumerados.EnumEstadoCuenta;

public class UsuarioSinRegistrar extends Usuario {

    public UsuarioSinRegistrar() {
        super(null, null, null, null, EnumEstadoCuenta.NOREGISTRADO);
    }

    @Override
    public void actualizarDatosUsuario(String nombre, String email, String contrasenia, String direccionBlockchain) {
        throw new UnsupportedOperationException("Un usuario sin registrar no puede actualizar estos datos.");
    }

    @Override
    public void darseDeBaja() throws Exception {
        throw new UnsupportedOperationException("Un usuario sin registrar no puede darse de baja.");
    }

}