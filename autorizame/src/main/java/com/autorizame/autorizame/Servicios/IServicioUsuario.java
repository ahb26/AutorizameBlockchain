package com.autorizame.autorizame.Servicios;

import java.util.List;

import com.autorizame.autorizame.Modelos.Usuario;

public interface IServicioUsuario {

    public Usuario desLoguearUsuario(Usuario usuario) throws Exception;

    public boolean darseDeBaja(String email) throws Exception;

    public Usuario obtenerUsuarioPorEmail(String email);

    public boolean actualizarDatosUsuario(String emailActual, String nuevoNombre, String nuevoEmail, String nuevaContrasenia, String nuevaDireccionBlockchain) throws Exception;

    public List<Usuario> listarEmpresas() throws Exception;

    
}

