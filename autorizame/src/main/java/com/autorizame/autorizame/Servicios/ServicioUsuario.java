package com.autorizame.autorizame.Servicios;

import org.springframework.stereotype.Service;

import com.autorizame.autorizame.Excepciones.UsuarioNoEncontradoException;
import com.autorizame.autorizame.Modelos.*;
import com.autorizame.autorizame.Repositorios.*;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ServicioUsuario implements IServicioUsuario {
    
    protected final RepositorioUsuario repositorioUsuario;

    public ServicioUsuario(RepositorioUsuario repositorioUsuario) {
        this.repositorioUsuario = repositorioUsuario;
    }

    @Override
    public boolean darseDeBaja(String email) throws Exception {
        Usuario usuario = repositorioUsuario.encontrarPorEmail(email);

        if (usuario == null) {
            throw new Exception("Usuario no encontrado");
        }

        usuario.darseDeBaja();

        return repositorioUsuario.guardar(usuario);
    }

    @Override
    public Usuario obtenerUsuarioPorEmail(String email) {
        Usuario usuario = repositorioUsuario.encontrarPorEmail(email);
        if (usuario == null) {
            throw new UsuarioNoEncontradoException("Usuario con email " + email + " no encontrado.");
        }
        return usuario;
    }

    @Override
    public boolean actualizarDatosUsuario(String emailActual, String nuevoNombre, String nuevoEmail, String nuevaContrasenia, String nuevaDireccionBlockchain) throws Exception {
        Usuario usuario = repositorioUsuario.encontrarPorEmail(emailActual);

        if (usuario == null) {
            throw new Exception("Usuario no registrado");
        }

        if (!emailActual.equals(nuevoEmail) && repositorioUsuario.encontrarPorEmail(nuevoEmail) != null) {
            throw new Exception("El nuevo correo ya esta en uso");
        }

        usuario.setNombre(nuevoNombre);
        usuario.setEmail(nuevoEmail);
        usuario.setContrasenia(nuevaContrasenia);
        usuario.setDireccionBlockchain(nuevaDireccionBlockchain);

        return repositorioUsuario.guardar(usuario);
    }

    @Override
    public Usuario desLoguearUsuario(Usuario usuario) throws Exception {
        return new UsuarioSinRegistrar();
    }

    @Override
    public List<Usuario> listarEmpresas() throws Exception {
        return repositorioUsuario.findAll().stream()
                .filter(usuario -> usuario instanceof UsuarioEmpresa)
                .collect(Collectors.toList());
    }

}
