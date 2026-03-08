package com.autorizame.autorizame.Servicios;


import org.springframework.stereotype.Service;

import com.autorizame.autorizame.Enumerados.EnumEstadoPedido;
import com.autorizame.autorizame.Modelos.Pedido;
import com.autorizame.autorizame.Modelos.Usuario;
import com.autorizame.autorizame.Modelos.UsuarioEmpresa;
import com.autorizame.autorizame.Modelos.UsuarioRepartidor;
import com.autorizame.autorizame.Repositorios.RepositorioPedido;
import com.autorizame.autorizame.Repositorios.RepositorioUsuario;
import org.springframework.util.StringUtils;
import java.util.List;
import java.util.Objects;


@Service
public class ServicioUsuarioEmpresa extends ServicioUsuario {

    private final RepositorioPedido repositorioPedido;

    public ServicioUsuarioEmpresa(RepositorioUsuario repositorioUsuario, RepositorioPedido repositorioPedido) {
        super(repositorioUsuario);
        this.repositorioPedido = repositorioPedido;
    }

    public void contratarRepartidor(String nombreEmpresa, String emailRepartidor) throws Exception {
        Usuario usuarioBuscado = super.repositorioUsuario.encontrarUsuarioPorNombre(nombreEmpresa);
        if (!(usuarioBuscado instanceof UsuarioEmpresa empresa)) {
            throw new IllegalArgumentException("La empresa no existe.");
        }

        Usuario repartidor = super.repositorioUsuario.encontrarPorEmail(emailRepartidor);
        if (repartidor == null) {
            throw new IllegalArgumentException("El repartidor con el email especificado no existe.");
        }

        try {
            empresa.ContratarRepartidor(repartidor);
            super.repositorioUsuario.guardar(empresa);
        } catch (Exception e) {
            throw new IllegalStateException(e.getMessage());
        }
    }

    public void despedirRepartidor(String nombreEmpresa, String emailRepartidor) throws Exception {
        Usuario usuarioBuscado = super.repositorioUsuario.encontrarUsuarioPorNombre(nombreEmpresa);
        if (!(usuarioBuscado instanceof UsuarioEmpresa empresa)) {
            throw new IllegalArgumentException("La empresa no existe.");
        }

        Usuario repartidorAEliminar = empresa.getRepartidores().stream()
            .filter(repartidor -> repartidor.getEmail().equals(emailRepartidor)).findFirst()
            .orElseThrow(() -> new IllegalArgumentException("El repartidor con el email especificado no está asociado a esta empresa."));

        empresa.DespedirRepartidor(repartidorAEliminar);
        super.repositorioUsuario.guardar(empresa);
    }
    
    public void modificarRepartidor(String nombreEmpresa, String emailRepartidor, String nuevoNombre, String nuevoTelefono) throws Exception {
        Usuario usuarioBuscado = super.repositorioUsuario.encontrarUsuarioPorNombre(nombreEmpresa);
        if (!(usuarioBuscado instanceof UsuarioEmpresa empresa)) {
            throw new IllegalArgumentException("La empresa no existe.");
        }

        UsuarioRepartidor repartidor = (UsuarioRepartidor) empresa.getRepartidores().stream()
            .filter(r -> r.getEmail().equals(emailRepartidor)).findFirst()
            .orElseThrow(() -> new IllegalArgumentException("El repartidor con el email especificado no está asociado a esta empresa."));

        if (!StringUtils.hasText(nuevoNombre)) {
            throw new IllegalArgumentException("El nombre no puede estar vacío.");
        }
        repartidor.setNombre(nuevoNombre);

        if (!StringUtils.hasText(nuevoTelefono)) {
            throw new IllegalArgumentException("El teléfono no puede estar vacío.");
        }
        if (!nuevoTelefono.matches("\\+?\\d{9,15}")) {
            throw new IllegalArgumentException("El teléfono debe ser válido y contener entre 9 y 15 dígitos.");
        }
        repartidor.setTelefonoRepartidor(nuevoTelefono);

        super.repositorioUsuario.guardar(empresa);
    }

    public List<Usuario> listarRepartidores(String nombreEmpresa) throws Exception {
        Usuario usuarioBuscado = super.repositorioUsuario.encontrarUsuarioPorNombre(nombreEmpresa);
        if (!(usuarioBuscado instanceof UsuarioEmpresa empresa)) {
            throw new IllegalArgumentException("La empresa no existe.");
        }

        return empresa.getRepartidores();
    }

    public void asignarRepartidorAPedido(String nombreEmpresa, String emailRepartidor, Long idPedido) throws Exception {
        Objects.requireNonNull(idPedido, "idPedido");
        Usuario usuarioBuscado = super.repositorioUsuario.encontrarUsuarioPorNombre(nombreEmpresa);
        if (!(usuarioBuscado instanceof UsuarioEmpresa empresa)) {
            throw new IllegalArgumentException("La empresa no existe.");
        }

        UsuarioRepartidor repartidor = (UsuarioRepartidor) empresa.getRepartidores().stream()
            .filter(r -> r.getEmail().equals(emailRepartidor))
            .findFirst()
            .orElseThrow(() -> new IllegalArgumentException("El repartidor con el email especificado no está asociado a esta empresa."));

        Pedido pedido = repositorioPedido.findById(idPedido)
            .orElseThrow(() -> new IllegalArgumentException("El pedido con el ID especificado no existe."));

        if (pedido.getEmpresa() == null || pedido.getEmpresa().getId() == null
                || empresa.getId() == null
                || !pedido.getEmpresa().getId().equals(empresa.getId())) {
            throw new IllegalArgumentException("El pedido con el ID especificado no está asignado a esta empresa.");
        }

        pedido.setRepartidorAsignado(repartidor);
        pedido.setEstado(EnumEstadoPedido.PROCESANDO);

        repositorioPedido.save(pedido);
    }

    public void desasignarRepartidorDePedido(String nombreEmpresa, Long idPedido) throws Exception {
        Objects.requireNonNull(idPedido, "idPedido");
        Usuario usuarioBuscado = super.repositorioUsuario.encontrarUsuarioPorNombre(nombreEmpresa);
        if (!(usuarioBuscado instanceof UsuarioEmpresa empresa)) {
            throw new IllegalArgumentException("La empresa no existe.");
        }

        Pedido pedido = repositorioPedido.findById(idPedido)
            .orElseThrow(() -> new IllegalArgumentException("El pedido con el ID especificado no existe."));

        if (pedido.getEmpresa() == null || pedido.getEmpresa().getId() == null
                || empresa.getId() == null
                || !pedido.getEmpresa().getId().equals(empresa.getId())) {
            throw new IllegalArgumentException("El pedido con el ID especificado no está asignado a esta empresa.");
        }

        pedido.setRepartidorAsignado(null);
        pedido.setEstado(EnumEstadoPedido.PROCESANDO);

        repositorioPedido.save(pedido);
    }

}