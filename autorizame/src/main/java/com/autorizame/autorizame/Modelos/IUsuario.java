package com.autorizame.autorizame.Modelos;

import com.autorizame.autorizame.Enumerados.EnumEstadoCuenta;

public interface IUsuario {

    public EnumEstadoCuenta getEstadoCuenta();

    public void darseDeBaja() throws Exception;

    public void actualizarDatosUsuario(String nombre, String email, String contrasenia, String direccionBlockchain);
}
