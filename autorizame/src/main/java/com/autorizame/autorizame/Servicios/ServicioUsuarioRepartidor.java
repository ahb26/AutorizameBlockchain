package com.autorizame.autorizame.Servicios;

import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import com.autorizame.autorizame.Enumerados.EnumEstadoPedido;
import com.autorizame.autorizame.Enumerados.EnumEstadoRepartidor;
import com.autorizame.autorizame.Modelos.AutorizacionRecogida;
import com.autorizame.autorizame.Modelos.Pedido;
import com.autorizame.autorizame.Modelos.UsuarioRepartidor;
import com.autorizame.autorizame.Modelos.Usuario;

import com.autorizame.autorizame.Repositorios.RepositorioAutorizacionRecogida;
import com.autorizame.autorizame.Repositorios.RepositorioPedido;
import com.autorizame.autorizame.Repositorios.RepositorioUsuario;
import com.autorizame.autorizame.Servicios.Integraciones.ServicioAutorizacionBlockchain;

import java.util.Objects;

@Service
public class ServicioUsuarioRepartidor extends ServicioUsuario {

    private final RepositorioPedido repositorioPedido;
    private final RepositorioAutorizacionRecogida repositorioAutorizacionRecogida;
    private final ServicioAutorizacionBlockchain servicioAutorizacionBlockchain;

    public ServicioUsuarioRepartidor(
            RepositorioUsuario repositorioUsuario,
            RepositorioPedido repositorioPedido,
            RepositorioAutorizacionRecogida repositorioAutorizacionRecogida,
            ServicioAutorizacionBlockchain servicioAutorizacionBlockchain) {
        super(repositorioUsuario);
        this.repositorioPedido = repositorioPedido;
        this.repositorioAutorizacionRecogida = repositorioAutorizacionRecogida;
        this.servicioAutorizacionBlockchain = servicioAutorizacionBlockchain;
    }

    private UsuarioRepartidor resolverRepartidor(String emailRepartidor) {
        Usuario usuario = super.repositorioUsuario.encontrarPorEmail(emailRepartidor);
        if (!(usuario instanceof UsuarioRepartidor repartidor)) {
            throw new IllegalArgumentException("El repartidor no existe.");
        }
        return repartidor;
    }

    private void validarPedidoDeRepartidor(Pedido pedido, UsuarioRepartidor repartidor) {
        if (pedido.getRepartidorAsignado() == null
                || !pedido.getRepartidorAsignado().getId().equals(repartidor.getId())) {
            throw new IllegalArgumentException("El pedido con el ID especificado no está asignado a este repartidor.");
        }
    }

    public void actualizarEstadoPedido(String emailRepartidor, Long idPedido, EnumEstadoPedido nuevoEstado) throws Exception {
        Objects.requireNonNull(idPedido, "idPedido");
        UsuarioRepartidor repartidor = resolverRepartidor(emailRepartidor);

        Pedido pedido = repositorioPedido.findById(idPedido)
            .orElseThrow(() -> new IllegalArgumentException("El pedido con el ID especificado no existe."));

        validarPedidoDeRepartidor(pedido, repartidor);

        if (!nuevoEstado.equals(EnumEstadoPedido.EN_REPARTO) && !nuevoEstado.equals(EnumEstadoPedido.ENTREGADO)) {
            throw new IllegalArgumentException("El estado del pedido solo puede pasarlo a 'EN_REPARTO' o 'ENTREGADO'");
        }

        pedido.setEstado(nuevoEstado);
        
        if (nuevoEstado.equals(EnumEstadoPedido.EN_REPARTO)) {
            repartidor.setEstadoRepartidor(EnumEstadoRepartidor.REPARTIENDO);
        }
        else if (nuevoEstado.equals(EnumEstadoPedido.ENTREGADO)) {
            repartidor.setEstadoRepartidor(EnumEstadoRepartidor.REGRESANDO);
        }

        repositorioPedido.save(pedido);
        super.repositorioUsuario.guardar(repartidor);
    }

    public ServicioAutorizacionBlockchain.ResultadoVerificacion verificarAutorizacion(
            String emailRepartidor, Long idPedido, String direccionBlockchainClamante) throws Exception {
        Objects.requireNonNull(idPedido, "idPedido");
        if (!StringUtils.hasText(direccionBlockchainClamante)) {
            throw new IllegalArgumentException("La dirección blockchain del clamante es obligatoria.");
        }

        UsuarioRepartidor repartidor = resolverRepartidor(emailRepartidor);

        Pedido pedido = repositorioPedido.findById(idPedido)
                .orElseThrow(() -> new IllegalArgumentException("El pedido con el ID especificado no existe."));

        validarPedidoDeRepartidor(pedido, repartidor);

        AutorizacionRecogida autorizacion = repositorioAutorizacionRecogida.findByPedido_Id(idPedido)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No existe ninguna autorización de recogida para el pedido " + idPedido + "."));

        if (!StringUtils.hasText(autorizacion.getTokenId())) {
            throw new IllegalStateException("La autorización no tiene token blockchain asociado.");
        }

        return servicioAutorizacionBlockchain.verificarAutorizacion(
                Long.valueOf(autorizacion.getTokenId()), direccionBlockchainClamante);
    }
}