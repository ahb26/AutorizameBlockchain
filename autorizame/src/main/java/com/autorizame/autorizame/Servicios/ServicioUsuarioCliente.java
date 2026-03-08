package com.autorizame.autorizame.Servicios;

import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import com.autorizame.autorizame.Enumerados.EnumEstadoPedido;
import com.autorizame.autorizame.Modelos.Pedido;
import com.autorizame.autorizame.Modelos.Producto;
import com.autorizame.autorizame.Modelos.Usuario;
import com.autorizame.autorizame.Modelos.UsuarioAutorizado;
import com.autorizame.autorizame.Modelos.UsuarioCliente;
import com.autorizame.autorizame.Modelos.UsuarioEmpresa;
import com.autorizame.autorizame.Modelos.UsuarioRepartidor;

import com.autorizame.autorizame.Repositorios.RepositorioPedido;
import com.autorizame.autorizame.Repositorios.RepositorioProducto;
import com.autorizame.autorizame.Repositorios.RepositorioUsuario;
import com.autorizame.autorizame.Repositorios.RepositorioAutorizacionRecogida;

import com.autorizame.autorizame.Modelos.AutorizacionRecogida;
import com.autorizame.autorizame.Servicios.Integraciones.ServicioAutorizacionBlockchain;


import java.util.List;
import java.util.Objects;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Random;

import org.springframework.transaction.annotation.Transactional;

@Service
public class ServicioUsuarioCliente extends ServicioUsuario {

    private final Random random = new Random();

    private final RepositorioPedido repositorioPedido;
    private final RepositorioProducto repositorioProducto;
    private final RepositorioAutorizacionRecogida repositorioAutorizacionRecogida;
    private final ServicioAutorizacionBlockchain servicioAutorizacionBlockchain;

    public ServicioUsuarioCliente(
            RepositorioUsuario repositorioUsuario,
            RepositorioPedido repositorioPedido,
            RepositorioProducto repositorioProducto,
            RepositorioAutorizacionRecogida repositorioAutorizacionRecogida,
            ServicioAutorizacionBlockchain servicioAutorizacionBlockchain) {
        super(repositorioUsuario);
        this.repositorioPedido = repositorioPedido;
        this.repositorioProducto = repositorioProducto;
        this.repositorioAutorizacionRecogida = repositorioAutorizacionRecogida;
        this.servicioAutorizacionBlockchain = servicioAutorizacionBlockchain;
    }

    @Transactional
    public ServicioAutorizacionBlockchain.ResultadoAutorizacion autorizar(
            String emailCliente,
            Long idPedido,
            String nombreAutorizado,
            String identificadorAutorizado,
            String telefonoAutorizado,
            String direccionBlockchainAutorizado
    ) throws Exception {
        if (!StringUtils.hasText(emailCliente)) {
            throw new IllegalArgumentException("emailCliente obligatorio");
        }
        if (idPedido == null) {
            throw new IllegalArgumentException("idPedido obligatorio");
        }
        if (!StringUtils.hasText(nombreAutorizado)) {
            throw new IllegalArgumentException("nombre obligatorio");
        }
        if (!StringUtils.hasText(telefonoAutorizado) || !telefonoAutorizado.matches("\\+?\\d{9,15}")) {
            throw new IllegalArgumentException("El telefono debe ser valido y contener entre 9 y 15 digitos");
        }
        if (!StringUtils.hasText(direccionBlockchainAutorizado)) {
            throw new IllegalArgumentException("La direccion de blockchain no puede estar vacia");
        }
        if (!StringUtils.hasText(identificadorAutorizado) || !identificadorAutorizado.matches("[0-9]{8}[A-Z]")) {
            throw new IllegalArgumentException("El DNI debe ser valido (8 digitos seguidos de una letra mayuscula)");
        }

        Usuario usuarioCliente = repositorioUsuario.encontrarPorEmail(emailCliente);
        if (!(usuarioCliente instanceof UsuarioCliente cliente)) {
            throw new IllegalArgumentException("El usuario debe ser un cliente.");
        }

        Pedido pedido = repositorioPedido.findById(idPedido)
                .orElseThrow(() -> new IllegalArgumentException("Pedido no encontrado"));

        if (!cliente.getId().equals(pedido.getDestinatario().getId())) {
            throw new IllegalArgumentException("El pedido no pertenece al cliente.");
        }

        // 1) Crear o actualizar el autorizado y asociarlo al cliente
        UsuarioAutorizado autorizadoExistente = repositorioUsuario.encontrarAutorizadoPorIdentificacion(identificadorAutorizado);
        UsuarioAutorizado autorizadoBase = autorizadoExistente != null
                ? autorizadoExistente
                : new UsuarioAutorizado(nombreAutorizado, identificadorAutorizado, direccionBlockchainAutorizado, telefonoAutorizado);
        autorizadoBase.setNombre(nombreAutorizado);
        autorizadoBase.setTelefono(telefonoAutorizado);
        autorizadoBase.setDireccionBlockchain(direccionBlockchainAutorizado);
        final UsuarioAutorizado autorizado = (UsuarioAutorizado) repositorioUsuario.save(autorizadoBase);

        boolean yaEnLista = cliente.getlUsuariosAutorizados().stream()
                .filter(u -> u instanceof UsuarioAutorizado ua && Objects.equals(ua.getIdentificacion(), identificadorAutorizado))
                .findAny().isPresent();
        if (!yaEnLista) {
            cliente.getlUsuariosAutorizados().add(autorizado);
        }
        repositorioUsuario.save(cliente);

        // 2) Emitir autorización en blockchain (IPFS + mint)
        var resultado = servicioAutorizacionBlockchain.autorizarRecogida(
                idPedido,
                cliente.getDireccionBlockchain(),
                autorizado.getDireccionBlockchain()
        );

        // 3) Persistir trazabilidad
        AutorizacionRecogida autorizacion = repositorioAutorizacionRecogida.findByPedido_Id(idPedido)
                .orElseGet(() -> new AutorizacionRecogida(pedido, autorizado, null, null, null, null, null));
        autorizacion.setPedido(pedido);
        autorizacion.setAutorizado(autorizado);
        autorizacion.setCid(resultado.cid());
        autorizacion.setUri(resultado.uri());
        autorizacion.setTokenId(resultado.idToken());
        autorizacion.setTxHashMint(resultado.hashTransaccionMint());
        autorizacion.setTxHashTransfer(resultado.hashTransaccionTransferencia());
        repositorioAutorizacionRecogida.save(autorizacion);
        return resultado;
    }

    @Transactional
    public boolean DesautorizarUsuario(String emailAutorizador, String identificador) throws Exception {
        Usuario usuarioAutorizador = super.repositorioUsuario.encontrarPorEmail(emailAutorizador);
        if (usuarioAutorizador == null) {
            throw new Exception("Usuario autorizador no registrado");
        }
        if (!(usuarioAutorizador instanceof UsuarioCliente)) {
            throw new Exception("El usuario autorizador debe ser un cliente.");
        }

        Usuario usuarioAutorizado = ((UsuarioCliente) usuarioAutorizador).getlUsuariosAutorizados()
                .stream()
                .filter(Objects::nonNull)
                .filter(UsuarioAutorizado.class::isInstance)
                .map(UsuarioAutorizado.class::cast)
                .filter(x -> Objects.equals(x.getIdentificacion(), identificador))
                .findFirst()
                .orElse(null);

        if (usuarioAutorizado == null) {
            throw new Exception("El usuario no esta autorizado");
        }

        if (!((UsuarioCliente) usuarioAutorizador).getlUsuariosAutorizados().contains(usuarioAutorizado)) {
            throw new Exception("El usuario no esta autorizado");
        }

        ((UsuarioCliente) usuarioAutorizador).DesautorizarUsuario(usuarioAutorizado);
        super.repositorioUsuario.guardar((UsuarioCliente) usuarioAutorizador);

        // Persistimos primero la eliminación en la tabla puente (cliente_autorizados)
        super.repositorioUsuario.flush();

        // Si el autorizado ya no está asociado a ningún cliente, se elimina también su registro
        if (usuarioAutorizado instanceof UsuarioAutorizado) {
            Long idAutorizado = usuarioAutorizado.getId();
            if (idAutorizado != null) {
                long referencias = super.repositorioUsuario.contarClientesQueTienenAutorizado(idAutorizado);
                long autorizacionesLigadas = repositorioAutorizacionRecogida.countByAutorizado_Id(idAutorizado);
                if (referencias == 0L && autorizacionesLigadas == 0L) {
                    super.repositorioUsuario.delete(usuarioAutorizado);
                    super.repositorioUsuario.flush();
                }
            }
        }

        return true;
    }

    public void modificarPersonaAutorizada(String email, String identificacion, String nuevoNombre, String nuevoTelefono, String nuevaDireccionBlockchain) throws Exception {
        Usuario cliente = super.repositorioUsuario.encontrarPorEmail(email);
        if (cliente == null) {
            throw new Exception("Usuario cliente no encontrado");
        }
        if (!(cliente instanceof UsuarioCliente)) {
            throw new Exception("El usuario debe ser un cliente.");
        }

        UsuarioAutorizado autorizado = ((UsuarioCliente) cliente).getlUsuariosAutorizados()
                .stream()
                .filter(Objects::nonNull)
                .filter(UsuarioAutorizado.class::isInstance)
                .map(UsuarioAutorizado.class::cast)
                .filter(x -> Objects.equals(x.getIdentificacion(), identificacion))
                .findFirst()
                .orElse(null);

        if (autorizado == null) {
            throw new Exception("Persona autorizada no encontrada");
        }

        if (!StringUtils.hasText(nuevoNombre)) {
            throw new Exception("El nombre no puede estar vacio");
        }
        
        if (!StringUtils.hasText(nuevoTelefono) || !nuevoTelefono.matches("\\+?\\d{9,15}")) {
            throw new Exception("El telefono debe ser valido y contener entre 9 y 15 digitos");
        }

        if (!StringUtils.hasText(nuevaDireccionBlockchain)) {
            throw new Exception("La direccion de blockchain no puede estar vacia");
        }
        
        autorizado.setNombre(nuevoNombre);
        autorizado.setTelefono(nuevoTelefono);
        autorizado.setDireccionBlockchain(nuevaDireccionBlockchain);

        super.repositorioUsuario.guardar((UsuarioCliente) cliente);
    }

    public List<Usuario> listarUsuariosAutorizados(String email) throws Exception {
        Usuario cliente = super.repositorioUsuario.encontrarPorEmail(email);
        if (cliente == null) {
            throw new Exception("Usuario cliente no encontrado");
        }
        if (!(cliente instanceof UsuarioCliente)) {
            throw new Exception("El usuario debe ser un cliente.");
        }

        return ((UsuarioCliente) cliente).getlUsuariosAutorizados();
    }

    public Pedido crearPedido(String emailCliente, String descripcion, List<Long> idsProductos, String empresaNombre) {
        Objects.requireNonNull(idsProductos, "idsProductos");
        Usuario cliente = repositorioUsuario.encontrarPorEmail(emailCliente);
        if (cliente == null) {
            throw new IllegalArgumentException("Cliente no encontrado con el email proporcionado.");
        }
        if (!(cliente instanceof UsuarioCliente)) {
            throw new IllegalArgumentException("El usuario debe ser un cliente.");
        }

        Usuario empresa = repositorioUsuario.encontrarUsuarioPorNombre(empresaNombre);
        if (empresa == null) {
            throw new IllegalArgumentException("Empresa no encontrada con el nombre proporcionado.");
        }
        if (!(empresa instanceof UsuarioEmpresa)) {
            throw new IllegalArgumentException("El usuario debe ser una empresa.");
        }

        if (idsProductos.isEmpty()) {
            throw new IllegalArgumentException("Debe indicar al menos un producto.");
        }

        List<Producto> productos = repositorioProducto.encontrarProductosPorIds(idsProductos);
        if (productos.isEmpty()) {
            throw new IllegalArgumentException("No se han encontrado productos con los IDs proporcionados.");
        }

        Pedido pedido = new Pedido(descripcion, (UsuarioCliente) cliente, EnumEstadoPedido.COMPRA_REALIZADA, productos, (UsuarioEmpresa) empresa);
        return repositorioPedido.save(pedido);
    }

    public boolean cancelarPedido(String emailCliente, Long idPedido) {
        Objects.requireNonNull(idPedido, "idPedido");
        Usuario cliente = repositorioUsuario.encontrarPorEmail(emailCliente);
        if (cliente == null) {
            throw new IllegalArgumentException("Cliente no encontrado con el email proporcionado.");
        }
        if (!(cliente instanceof UsuarioCliente)) {
            throw new IllegalArgumentException("El usuario debe ser un cliente.");
        }

        Pedido pedido = repositorioPedido.findById(idPedido)
                .orElseThrow(() -> new IllegalArgumentException("El pedido con el ID proporcionado no existe."));

        if (pedido.getDestinatario() == null || pedido.getDestinatario().getId() == null
                || ((UsuarioCliente) cliente).getId() == null
                || !pedido.getDestinatario().getId().equals(((UsuarioCliente) cliente).getId())) {
            throw new IllegalArgumentException("El pedido con el ID proporcionado no pertenece al cliente.");
        }

        if (pedido.getEstado().equals(EnumEstadoPedido.EN_REPARTO)) {
            throw new IllegalArgumentException("El pedido no puede ser cancelado porque ya ha sido enviado.");
        }

        repositorioPedido.delete(pedido);
        return true;
    }

    public List<Pedido> listarPedidos(String emailCliente) {
        Usuario cliente = repositorioUsuario.encontrarPorEmail(emailCliente);
        if (cliente == null) {
            throw new IllegalArgumentException("Cliente no encontrado con el email proporcionado.");
        }
        if (!(cliente instanceof UsuarioCliente)) {
            throw new IllegalArgumentException("El usuario debe ser un cliente.");
        }

        return repositorioPedido.encontrarPedidoPorDestinatario((UsuarioCliente) cliente);
    }

    public Pedido crearPedidoAleatorio(String emailCliente, String empresaNombre) {
        Usuario cliente = repositorioUsuario.encontrarPorEmail(emailCliente);
        if (cliente == null) {
            throw new IllegalArgumentException("Cliente no encontrado con el email proporcionado.");
        }
        if (!(cliente instanceof UsuarioCliente)) {
            throw new IllegalArgumentException("El usuario debe ser un cliente.");
        }

        Usuario empresa = repositorioUsuario.encontrarUsuarioPorNombre(empresaNombre);
        if (empresa == null) {
            throw new IllegalArgumentException("Empresa no encontrada con el nombre proporcionado.");
        }
        if (!(empresa instanceof UsuarioEmpresa)) {
            throw new IllegalArgumentException("El usuario debe ser una empresa.");
        }

        List<Producto> productosDisponibles = repositorioProducto.listarProductos();
        if (productosDisponibles == null || productosDisponibles.isEmpty()) {
            throw new IllegalArgumentException("No hay productos disponibles para crear el pedido.");
        }

        List<Producto> productos = new ArrayList<>(productosDisponibles);
        Collections.shuffle(productos, random);
        int numeroProductos = Math.min(productos.size(), 1 + random.nextInt(3));
        productos = productos.subList(0, numeroProductos);

        String descripcion = "Pedido aleatorio: " + numeroProductos + " productos";
        Pedido pedido = new Pedido(descripcion, (UsuarioCliente) cliente, EnumEstadoPedido.COMPRA_REALIZADA, productos, (UsuarioEmpresa) empresa);
        return repositorioPedido.save(pedido);
    }

    @Transactional
    public boolean convertirseEnRepartidor(String emailCliente, String telefonoRepartidor) throws Exception {
        Usuario cliente = super.repositorioUsuario.encontrarPorEmail(emailCliente);
        if (cliente == null) {
            throw new Exception("Usuario cliente no encontrado");
        }

        if (cliente instanceof UsuarioRepartidor) {
            throw new Exception("El usuario ya es repartidor");
        }

        if (!(cliente instanceof UsuarioCliente)) {
            throw new Exception("El usuario debe ser un cliente.");
        }

        if (!StringUtils.hasText(telefonoRepartidor) || !telefonoRepartidor.matches("\\+?\\d{9,15}")) {
            throw new Exception("El telefono debe ser valido y contener entre 9 y 15 digitos");
        }

        if (cliente.getId() == null) {
            throw new Exception("No se pudo determinar el id del cliente");
        }

        // Limpieza de relaciones propias de cliente (evitar que queden filas en cliente_autorizados)
        super.repositorioUsuario.eliminarAutorizacionesDeCliente(cliente.getId());

        int filasActualizadas = super.repositorioUsuario.convertirClienteARepartidor(cliente.getId(), telefonoRepartidor);
        if (filasActualizadas == 0) {
            throw new Exception("No se pudo convertir el cliente a repartidor");
        }

        super.repositorioUsuario.flush();
        return true;
    }

    
}