package com.autorizame.autorizame.Servicios;

import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import com.autorizame.autorizame.Modelos.Usuario;
import com.autorizame.autorizame.Modelos.UsuarioCliente;
import com.autorizame.autorizame.Repositorios.RepositorioUsuario;

@Service
public class ServicioUsuarioSinRegistrar extends ServicioUsuario {

    public ServicioUsuarioSinRegistrar(RepositorioUsuario repositorioUsuario) {
        super(repositorioUsuario);
    }

    public boolean registrarUsuario(String nombre, String email, String contrasenia, String direccionBlockchain) throws Exception {
        // Validaciones

        if (!StringUtils.hasText(nombre)) {
            throw new Exception("No se ha puesto un nombre valido");
        }

        if (!StringUtils.hasText(email) || !email.matches(".+@.+\\..+")) {
            throw new Exception("No se ha puesto un email valido");
        }

        // No usar obtenerUsuarioPorEmail aquí: lanza excepción si NO existe.
        // En registro necesitamos comprobar existencia sin provocar error.
        if (super.repositorioUsuario.existeEmail(email)) {
            throw new Exception("Usuario ya en uso");
        }

        if (!contrasenia.matches("^(?=.*[A-Z])(?=.*[a-z])(?=.*\\d)(?=.*[!@#$%^&*()_+\\-={}\\[\\]:;\"'<>,.?/]).{8,}$")) {
            throw new Exception("La contraseña debe tener entre 8 y 20 caracteres, al menos una mayúscula, una minúscula, un número y un carácter especial");
        }

        if (!StringUtils.hasText(direccionBlockchain)) {
            throw new Exception("No se ha puesto una direccion blockchain valida");
        }

        Usuario usuario = new UsuarioCliente(nombre, email, contrasenia, direccionBlockchain);
        return super.repositorioUsuario.guardar(usuario);
    }

    public Usuario logearUsuario(String email, String contrasenia) throws Exception {

        Usuario usuario = super.repositorioUsuario.encontrarPorEmail(email);
        if (usuario == null) {
            throw new Exception("Usuario no registrado");
        }
        if (!usuario.getContrasenia().equals(contrasenia)) {
            throw new Exception("Credenciales incorrectas");
        }

        return usuario;
    }

    @Override
    public boolean actualizarDatosUsuario(String emailActual, String nuevoNombre, String nuevoEmail, String nuevaContrasenia, String nuevaDireccionBlockchain) throws Exception {
       throw new Exception("Un Usuario no registrado no puede actualizar sus datos");  
    }

    @Override
    public boolean darseDeBaja(String email) throws Exception {
        throw new Exception("Un Usuario no registrado no puede darse de baja");  
    }

    @Override
    public Usuario desLoguearUsuario(Usuario usuario) throws Exception {
        throw new Exception("Un Usuario no registrado no puede desloguearse"); 
    }

    
    
}