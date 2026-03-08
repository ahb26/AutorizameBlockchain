package com.autorizame.autorizame.Controladores;

import com.autorizame.autorizame.DTO.VerificacionAutorizacionDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import com.autorizame.autorizame.Enumerados.EnumEstadoPedido;
import com.autorizame.autorizame.Servicios.ServicioUsuarioRepartidor;
import com.autorizame.autorizame.Servicios.Integraciones.ServicioAutorizacionBlockchain;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("${api.version}${api.repartidor.path}")
public class ControladorUsuarioRepartidor {

    @Autowired
    private ServicioUsuarioRepartidor servicioUsuarioRepartidor;

    @Operation(summary = "Actualizar estado de un pedido", description = "Permite a un repartidor actualizar el estado de un pedido.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Estado del pedido actualizado exitosamente", content = @Content),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content)
    })
    @PutMapping("/actualizar-estado-pedido")
    public ResponseEntity<String> actualizarEstadoPedido(
            @RequestParam @NotBlank(message = "El email del repartidor no puede estar vacío.") @Email(message = "El email debe ser válido.") String emailRepartidor,
            @RequestParam @NotNull(message = "El ID del pedido no puede ser nulo y debe ser un número positivo.") Long idPedido,
            @RequestParam @NotNull(message = "El estado del pedido no puede ser nulo.") EnumEstadoPedido nuevoEstado) {
        try {
            servicioUsuarioRepartidor.actualizarEstadoPedido(emailRepartidor, idPedido, nuevoEstado);
            return ResponseEntity.ok("Estado del pedido actualizado exitosamente.");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }

    @Operation(summary = "Verificar autorización de recogida",
               description = "El repartidor comprueba en blockchain si la persona que se presenta " +
                             "tiene el token NFT de autorización para recoger el pedido asignado. " +
                             "Se consulta el smart contract con el tokenId almacenado y se compara " +
                             "el propietario actual con la dirección blockchain aportada.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Verificación completada (el campo 'autorizado' indica el resultado)",
                     content = @Content(mediaType = "application/json", schema = @Schema(implementation = VerificacionAutorizacionDTO.class))),
        @ApiResponse(responseCode = "400", description = "Datos inválidos o pedido sin autorización registrada", content = @Content),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor o fallo en blockchain", content = @Content)
    })
    @GetMapping("/verificar-autorizacion")
    public ResponseEntity<?> verificarAutorizacion(
            @RequestParam @NotBlank(message = "El email del repartidor no puede estar vacío.") @Email(message = "El email debe ser válido.") String emailRepartidor,
            @RequestParam @NotNull(message = "El ID del pedido no puede ser nulo.") Long idPedido,
            @RequestParam @NotBlank(message = "La dirección blockchain del clamante no puede estar vacía.") String direccionBlockchainClamante) {
        try {
            ServicioAutorizacionBlockchain.ResultadoVerificacion resultado =
                    servicioUsuarioRepartidor.verificarAutorizacion(emailRepartidor, idPedido, direccionBlockchainClamante);
            String mensaje = resultado.autorizado()
                    ? "La persona está autorizada para recoger el pedido."
                    : "La persona NO está autorizada para recoger el pedido.";
            return ResponseEntity.ok(new VerificacionAutorizacionDTO(
                    resultado.autorizado(), mensaje, resultado.tokenId(), resultado.propietarioActual()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }
}