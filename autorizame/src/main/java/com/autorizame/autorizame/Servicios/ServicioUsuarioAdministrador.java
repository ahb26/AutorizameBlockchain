package com.autorizame.autorizame.Servicios;

import com.autorizame.autorizame.Enumerados.EnumEstadoCuenta;
import com.autorizame.autorizame.Modelos.Usuario;
import com.autorizame.autorizame.Modelos.UsuarioAdministrador;
import com.autorizame.autorizame.Modelos.UsuarioEmpresa;
import com.autorizame.autorizame.Repositorios.RepositorioUsuario;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class ServicioUsuarioAdministrador extends ServicioUsuario {

    public ServicioUsuarioAdministrador(RepositorioUsuario repositorioUsuario) {
        super(repositorioUsuario);
    }

    public boolean eliminarUsuario(String email) throws Exception {
        var usuario = super.repositorioUsuario.encontrarPorEmail(email);

        if (usuario == null) {
            throw new Exception("Usuario no encontrado");
        }

        return super.repositorioUsuario.eliminar(usuario);
    }

    public boolean cambiarEstadoCuenta(Usuario usuarioSolicitante, Usuario usuarioObjetivo, EnumEstadoCuenta estadoCuenta) throws Exception {
        if (!(usuarioSolicitante instanceof UsuarioAdministrador admin)) {
            throw new Exception("No tienes los permisos necesarios para cambiar el estado de este usuario");
        }
        if (estadoCuenta == EnumEstadoCuenta.BAJA) {
            usuarioObjetivo.darseDeBaja();
        } else {
            admin.setEstadoCuenta(usuarioObjetivo, estadoCuenta);
        }
        return super.repositorioUsuario.guardar(usuarioObjetivo);
    }

    public boolean registrarEmpresa(String nombreEmpresa, String emailEmpresa, String contrasenia, String direccionBlockchain, String telefonoEmpresa) {
        if (!StringUtils.hasText(nombreEmpresa)) {
            throw new IllegalArgumentException("El nombre de la empresa no puede estar vacio.");
        }

        if (!StringUtils.hasText(emailEmpresa) || !emailEmpresa.matches("^[\\w-\\.+]*[\\w-\\.]\\@[\\w]+\\.[a-z]{2,4}$")) {
            throw new IllegalArgumentException("El email no tiene un formato valido o esta vacio.");
        }

        if (!StringUtils.hasText(contrasenia) || !contrasenia.matches("^(?=.*[A-Z])(?=.*[a-z])(?=.*\\d)(?=.*[!@#$%^&*()_+\\-={}\\[\\]:;\"'<>,.?/]).{8,}$")) {
            throw new IllegalArgumentException("La contrasena debe tener al menos 8 caracteres, incluir una letra mayuscula, una letra minuscula y un numero.");
        }

        if (!StringUtils.hasText(telefonoEmpresa) || !telefonoEmpresa.matches("\\+?\\d{9,15}")) {
            throw new IllegalArgumentException("El telefono debe ser valido y contener entre 9 y 15 digitos");
        }

        if (!StringUtils.hasText(direccionBlockchain)) {
            throw new IllegalArgumentException("La direccion blockchain no puede estar vacia.");
        }

        Usuario empresaExistente = super.repositorioUsuario.encontrarUsuarioPorNombre(nombreEmpresa);
        if (empresaExistente != null) {
            throw new IllegalArgumentException("El nombre de la empresa ya esta en uso.");
        }

        UsuarioEmpresa nuevaEmpresa = new UsuarioEmpresa(nombreEmpresa, emailEmpresa, contrasenia, direccionBlockchain, telefonoEmpresa);
        super.repositorioUsuario.guardar(nuevaEmpresa);
        return true;
    }

    public boolean modificarDatosEmpresa(String nombreActual, String nuevoNombre, String nuevoCorreo, String nuevoTelefono) throws Exception {
        Usuario empresa = super.repositorioUsuario.encontrarUsuarioPorNombre(nombreActual);

        if (empresa == null || !(empresa instanceof UsuarioEmpresa)) {
            throw new Exception("La empresa no existe.");
        }

        Usuario empresaConNuevoNombre = super.repositorioUsuario.encontrarUsuarioPorNombre(nuevoNombre);
        if (empresaConNuevoNombre != null && !empresaConNuevoNombre.equals(empresa)) {
            throw new Exception("El nuevo nombre ya existe.");
        }

        UsuarioEmpresa empresaRepartidora = (UsuarioEmpresa) empresa;
        empresaRepartidora.setNombre(nuevoNombre);
        empresaRepartidora.setEmail(nuevoCorreo);
        empresaRepartidora.setTelefonoEmpresa(nuevoTelefono);

        return super.repositorioUsuario.guardar(empresaRepartidora);
    }

    public boolean eliminarEmpresa(String nombreEmpresa) throws Exception {
        UsuarioEmpresa empresa = (UsuarioEmpresa) super.repositorioUsuario.encontrarUsuarioPorNombre(nombreEmpresa);
        if (empresa == null) {
            throw new Exception("La empresa no existe.");
        }
        
        //Si se elemina la empresa por la estructura actual, se elimina la relacion usuario-empresa tambien
        super.repositorioUsuario.eliminar(empresa);

        return true;
    }
}