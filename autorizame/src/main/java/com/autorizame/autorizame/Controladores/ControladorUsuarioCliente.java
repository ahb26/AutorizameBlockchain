package com.autorizame.autorizame.Controladores;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.autorizame.autorizame.Modelos.Usuario;
import com.autorizame.autorizame.Modelos.UsuarioAutorizado;
import com.autorizame.autorizame.Modelos.UsuarioEmpresa;
import com.autorizame.autorizame.Modelos.Pedido;
import com.autorizame.autorizame.Servicios.ServicioUsuarioCliente;
import com.autorizame.autorizame.DTO.AutorizacionRecogidaDTO;
import com.autorizame.autorizame.DTO.UsuarioAutorizadoDTO;
import com.autorizame.autorizame.DTO.UsuarioPerfilDTO;
import com.autorizame.autorizame.Excepciones.UsuarioNoEncontradoException;
import com.autorizame.autorizame.DTO.EmpresaDTO;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("${api.version}${api.cliente.path}")
public class ControladorUsuarioCliente extends ControladorUsuarioSinRegistrar {

    @Autowired
    private ServicioUsuarioCliente servicioUsuarioCliente;

    @Operation(summary = "Consultar datos personales de un cliente", description = "Obtiene los datos personales de un cliente a partir de su email.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Datos personales obtenidos exitosamente",
                     content = @Content(mediaType = "application/json", schema = @Schema(implementation = UsuarioPerfilDTO.class))),
        @ApiResponse(responseCode = "404", description = "Usuario no encontrado", content = @Content),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content)
    })
    @GetMapping("/perfil")
    public ResponseEntity<?> consultarDatosPersonales(
            @RequestParam @NotBlank(message = "El email no puede estar vacío.") @Email(message = "El email debe ser válido.") String email) {
        try {
            Usuario usuario = servicioUsuarioCliente.obtenerUsuarioPorEmail(email);

            UsuarioPerfilDTO usuarioPerfilDTO = new UsuarioPerfilDTO(
                usuario.getNombre(),
                usuario.getEmail(),
                usuario.getFechaRegistro()
            );

            return ResponseEntity.ok(usuarioPerfilDTO);
        } catch (UsuarioNoEncontradoException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }

    @Operation(summary = "Actualizar datos personales de un cliente", description = "Permite actualizar los datos personales de un cliente.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Datos actualizados exitosamente", content = @Content),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida", content = @Content),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content)
    })
    @PutMapping("/actualizar")
    public ResponseEntity<String> actualizarDatosPersonales(
            @RequestParam @NotBlank(message = "El email actual no puede estar vacío.") @Email(message = "El email actual debe ser válido.") String emailActual,
            @RequestParam @NotBlank(message = "El nuevo nombre no puede estar vacío.") String nuevoNombre,
            @RequestParam @NotBlank(message = "El nuevo email no puede estar vacío.") @Email(message = "El nuevo email debe ser válido.") String nuevoEmail,
            @RequestParam @NotBlank(message = "La nueva contraseña no puede estar vacía.") String nuevaContrasenia,
            @RequestParam @NotBlank(message = "La nueva dirección blockchain no puede estar vacía.") String nuevaDireccionBlockchain) {
        try {
            boolean actualizado = servicioUsuarioCliente.actualizarDatosUsuario(emailActual, nuevoNombre, nuevoEmail, nuevaContrasenia, nuevaDireccionBlockchain);
            if (actualizado) {
                return ResponseEntity.ok("Datos actualizados exitosamente");
            } else {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("No se pudieron actualizar los datos");
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    @Operation(summary = "Darse de baja como cliente", description = "Permite a un cliente darse de baja utilizando su email.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Usuario dado de baja exitosamente", content = @Content),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida", content = @Content),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content)
    })
    @DeleteMapping("/baja")
    public ResponseEntity<String> darseDeBaja(
            @RequestParam @NotBlank(message = "El email no puede estar vacío.") @Email(message = "El email debe ser válido.") String email) {
        try {
            boolean dadoDeBaja = servicioUsuarioCliente.darseDeBaja(email);
            if (dadoDeBaja) {
                return ResponseEntity.ok("Usuario dado de baja exitosamente");
            } else {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("No se pudo dar de baja al usuario");
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    @Operation(summary = "Convertirse en repartidor", description = "Permite a un cliente convertirse en repartidor.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Cliente convertido a repartidor exitosamente", content = @Content),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida", content = @Content),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content)
    })
    @PostMapping("/convertirse-repartidor")
    public ResponseEntity<String> convertirseEnRepartidor(
            @RequestParam @NotBlank(message = "El email del cliente no puede estar vacío.") @Email(message = "El email del cliente debe ser válido.") String emailCliente,
            @RequestParam @NotBlank(message = "El teléfono no puede estar vacío.") @Pattern(regexp = "\\+?\\d{9,15}", message = "El teléfono debe ser válido y contener entre 9 y 15 dígitos") String telefonoRepartidor) {
        try {
            boolean convertido = servicioUsuarioCliente.convertirseEnRepartidor(emailCliente, telefonoRepartidor);
            if (convertido) {
                return ResponseEntity.ok("Cliente convertido a repartidor exitosamente");
            }
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("No se pudo convertir el cliente a repartidor");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    @Operation(summary = "Listar empresas", description = "Obtiene una lista de empresas asociadas a los usuarios.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Lista de empresas obtenida exitosamente",
                     content = @Content(mediaType = "application/json", schema = @Schema(implementation = EmpresaDTO.class))),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content)
    })
    @GetMapping("/empresas")
    public ResponseEntity<List<EmpresaDTO>> listarEmpresas() {
        try {
            List<EmpresaDTO> empresas = servicioUsuarioCliente.listarEmpresas().stream()
                    .map(usuario -> {
                        UsuarioEmpresa empresa = (UsuarioEmpresa) usuario;
                        return new EmpresaDTO(
                                empresa.getNombre(),
                                empresa.getEmail(),
                                empresa.getTelefonoEmpresa()
                        );
                    })
                    .collect(Collectors.toList());

            return ResponseEntity.ok(empresas);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }

    @Operation(summary = "Crear pedido aleatorio", description = "Crea un pedido con 1 a 3 productos aleatorios de los existentes, asociado a una empresa.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Pedido creado exitosamente", content = @Content),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida", content = @Content),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content)
    })
    @PostMapping("/pedido/aleatorio")
    public ResponseEntity<?> crearPedidoAleatorio(
            @RequestParam @NotBlank(message = "El email no puede estar vacío.") @Email(message = "El email debe ser válido.") String emailCliente,
            @RequestParam @NotBlank(message = "El nombre de la empresa no puede estar vacío.") String empresaNombre) {
        try {
            Pedido pedido = servicioUsuarioCliente.crearPedidoAleatorio(emailCliente, empresaNombre);
            return ResponseEntity.ok(pedido);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    @Operation(summary = "Autorizar recogida de pedido",
               description = "El cliente autoriza a una persona (UsuarioAutorizado) a recoger un pedido a su nombre. " +
                             "Se registra la autorización en blockchain (IPFS + Smart Contract) y se genera un token NFT.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Autorización registrada exitosamente en blockchain",
                     content = @Content(mediaType = "application/json", schema = @Schema(implementation = AutorizacionRecogidaDTO.class))),
        @ApiResponse(responseCode = "400", description = "Datos inválidos o pedido no pertenece al cliente", content = @Content),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor o fallo en blockchain", content = @Content)
    })
    @PostMapping("/autorizar")
    public ResponseEntity<?> autorizarRecogida(
            @RequestParam @NotBlank(message = "El email del cliente no puede estar vacío.") @Email(message = "El email debe ser válido.") String emailCliente,
            @RequestParam Long idPedido,
            @RequestParam @NotBlank(message = "El nombre del autorizado no puede estar vacío.") String nombreAutorizado,
            @RequestParam @NotBlank(message = "El identificador (DNI) no puede estar vacío.") String identificadorAutorizado,
            @RequestParam @NotBlank(message = "El teléfono no puede estar vacío.") String telefonoAutorizado,
            @RequestParam @NotBlank(message = "La dirección blockchain no puede estar vacía.") String direccionBlockchainAutorizado) {
        try {
            var resultado = servicioUsuarioCliente.autorizar(
                    emailCliente, idPedido, nombreAutorizado,
                    identificadorAutorizado, telefonoAutorizado, direccionBlockchainAutorizado);
            return ResponseEntity.ok(new AutorizacionRecogidaDTO(
                    resultado.cid(), resultado.uri(), resultado.idToken(),
                    resultado.hashTransaccionMint(), resultado.hashTransaccionTransferencia()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }

    @Operation(summary = "Desautorizar persona autorizada",
               description = "El cliente elimina la autorización de una persona (identificada por DNI) de su lista.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Persona desautorizada exitosamente", content = @Content),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida", content = @Content),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content)
    })
    @DeleteMapping("/desautorizar")
    public ResponseEntity<String> desautorizarPersona(
            @RequestParam @NotBlank(message = "El email del cliente no puede estar vacío.") @Email(message = "El email debe ser válido.") String emailCliente,
            @RequestParam @NotBlank(message = "El identificador (DNI) no puede estar vacío.") String identificadorAutorizado) {
        try {
            servicioUsuarioCliente.DesautorizarUsuario(emailCliente, identificadorAutorizado);
            return ResponseEntity.ok("Persona desautorizada exitosamente.");
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }

    @Operation(summary = "Listar personas autorizadas",
               description = "Devuelve la lista de personas autorizadas por el cliente para recoger pedidos.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Lista obtenida exitosamente",
                     content = @Content(mediaType = "application/json", schema = @Schema(implementation = UsuarioAutorizadoDTO.class))),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida", content = @Content),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content)
    })
    @GetMapping("/autorizados")
    public ResponseEntity<?> listarPersonasAutorizadas(
            @RequestParam @NotBlank(message = "El email del cliente no puede estar vacío.") @Email(message = "El email debe ser válido.") String emailCliente) {
        try {
            List<UsuarioAutorizadoDTO> autorizados = servicioUsuarioCliente.listarUsuariosAutorizados(emailCliente)
                    .stream()
                    .filter(u -> u instanceof UsuarioAutorizado)
                    .map(u -> {
                        UsuarioAutorizado a = (UsuarioAutorizado) u;
                        return new UsuarioAutorizadoDTO(a.getNombre(), a.getIdentificacion(), a.getTelefono());
                    })
                    .collect(Collectors.toList());
            return ResponseEntity.ok(autorizados);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }

    @Operation(summary = "Modificar datos de persona autorizada",
               description = "Actualiza el nombre, teléfono y dirección blockchain de una persona autorizada.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Datos actualizados exitosamente", content = @Content),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida", content = @Content),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content)
    })
    @PutMapping("/modificar-autorizado")
    public ResponseEntity<String> modificarPersonaAutorizada(
            @RequestParam @NotBlank(message = "El email del cliente no puede estar vacío.") @Email(message = "El email debe ser válido.") String emailCliente,
            @RequestParam @NotBlank(message = "El identificador (DNI) no puede estar vacío.") String identificadorAutorizado,
            @RequestParam @NotBlank(message = "El nuevo nombre no puede estar vacío.") String nuevoNombre,
            @RequestParam @NotBlank(message = "El nuevo teléfono no puede estar vacío.") String nuevoTelefono,
            @RequestParam @NotBlank(message = "La nueva dirección blockchain no puede estar vacía.") String nuevaDireccionBlockchain) {
        try {
            servicioUsuarioCliente.modificarPersonaAutorizada(
                    emailCliente, identificadorAutorizado, nuevoNombre, nuevoTelefono, nuevaDireccionBlockchain);
            return ResponseEntity.ok("Datos de la persona autorizada actualizados exitosamente.");
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }
}