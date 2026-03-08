package com.autorizame.autorizame.Controladores;

import com.autorizame.autorizame.DTO.RepartidorDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import com.autorizame.autorizame.Modelos.Usuario;
import com.autorizame.autorizame.Modelos.UsuarioRepartidor;
import com.autorizame.autorizame.Servicios.ServicioUsuarioEmpresa;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import java.util.List;

@RestController
@RequestMapping("${api.version}${api.empresa.path}")
public class ControladorUsuarioEmpresa {

    @Autowired
    private ServicioUsuarioEmpresa servicioUsuarioEmpresa;

    @Operation(summary = "Contratar un repartidor", description = "Permite a una empresa contratar un repartidor.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Repartidor contratado exitosamente", content = @Content),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content)
    })
    @PostMapping("/contratar-repartidor")
    public ResponseEntity<String> contratarRepartidor(@RequestParam @NotBlank(message = "El nombre de la empresa no puede estar vacío.") String nombreEmpresa,
                                                      @RequestParam @NotBlank(message = "El email del repartidor no puede estar vacío.") String emailRepartidor) {
        try {
            servicioUsuarioEmpresa.contratarRepartidor(nombreEmpresa, emailRepartidor);
            return ResponseEntity.status(HttpStatus.CREATED).body("Repartidor contratado exitosamente.");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }

    @Operation(summary = "Despedir un repartidor", description = "Permite a una empresa despedir a un repartidor.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Repartidor despedido exitosamente", content = @Content),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content)
    })
    @DeleteMapping("/despedir-repartidor")
    public ResponseEntity<String> despedirRepartidor(@RequestParam @NotBlank(message = "El nombre de la empresa no puede estar vacío.") String nombreEmpresa,
                                                     @RequestParam @NotBlank(message = "El email del repartidor no puede estar vacío.") String emailRepartidor) {
        try {
            servicioUsuarioEmpresa.despedirRepartidor(nombreEmpresa, emailRepartidor);
            return ResponseEntity.ok("Repartidor despedido exitosamente.");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }

    @Operation(summary = "Modificar datos de un repartidor", description = "Permite a una empresa modificar los datos de un repartidor.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Repartidor modificado exitosamente", content = @Content),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content)
    })
    @PutMapping("/modificar-repartidor")
    public ResponseEntity<String> modificarRepartidor(@RequestParam @NotBlank(message = "El nombre de la empresa no puede estar vacío.") String nombreEmpresa,
                                                      @RequestParam @NotBlank(message = "El email del repartidor no puede estar vacío.") String emailRepartidor,
                                                      @RequestParam @NotBlank(message = "El nuevo nombre no puede estar vacío.") String nuevoNombre,
                                                      @RequestParam @NotBlank(message = "El nuevo teléfono no puede estar vacío.")
                                                      @Pattern(regexp = "\\+?\\d{10,15}", message = "El teléfono debe ser válido y contener entre 10 y 15 dígitos.") String nuevoTelefono) {
        try {
            servicioUsuarioEmpresa.modificarRepartidor(nombreEmpresa, emailRepartidor, nuevoNombre, nuevoTelefono);
            return ResponseEntity.ok("Repartidor modificado exitosamente.");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }

    @Operation(summary = "Listar repartidores", description = "Obtiene una lista de repartidores asociados a una empresa.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Lista de repartidores obtenida exitosamente",
                     content = @Content(mediaType = "application/json", schema = @Schema(implementation = RepartidorDTO.class))),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content)
    })
    @GetMapping("/listar-repartidores")
    public ResponseEntity<?> listarRepartidores(@RequestParam @NotBlank(message = "El nombre de la empresa no puede estar vacío.") String nombreEmpresa) {
        try {
            List<Usuario> repartidores = servicioUsuarioEmpresa.listarRepartidores(nombreEmpresa);
            List<RepartidorDTO> repartidorDTOs = repartidores.stream()
                .filter(r -> r instanceof UsuarioRepartidor)
                .map(r -> (UsuarioRepartidor) r)
                .map(r -> new RepartidorDTO(r.getNombre(), r.getEmail(), r.getTelefonoRepartidor()))
                .toList();
            return ResponseEntity.ok(repartidorDTOs);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }

    @Operation(summary = "Asignar repartidor a un pedido", description = "Permite a una empresa asignar un repartidor a un pedido.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Repartidor asignado al pedido exitosamente", content = @Content),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content)
    })
    @PostMapping("/asignar-repartidor")
    public ResponseEntity<String> asignarRepartidorAPedido(@RequestParam @NotBlank(message = "El nombre de la empresa no puede estar vacío.") String nombreEmpresa,
                                                           @RequestParam @NotBlank(message = "El email del repartidor no puede estar vacío.") String emailRepartidor,
                                                           @RequestParam @NotNull(message = "El ID del pedido no puede ser nulo y debe ser un número positivo.") Long idPedido) {
        try {
            servicioUsuarioEmpresa.asignarRepartidorAPedido(nombreEmpresa, emailRepartidor, idPedido);
            return ResponseEntity.ok("Repartidor asignado al pedido exitosamente.");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }

    @Operation(summary = "Desasignar repartidor de un pedido", description = "Permite a una empresa desasignar un repartidor de un pedido.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Repartidor desasignado del pedido exitosamente", content = @Content),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content)
    })
    @DeleteMapping("/desasignar-repartidor")
    public ResponseEntity<String> desasignarRepartidorDePedido(@RequestParam @NotBlank(message = "El nombre de la empresa no puede estar vacío.") String nombreEmpresa,
                                                               @RequestParam @NotNull(message = "El ID del pedido debe ser un número positivo.") Long idPedido) {
        try {
            servicioUsuarioEmpresa.desasignarRepartidorDePedido(nombreEmpresa, idPedido);
            return ResponseEntity.ok("Repartidor desasignado del pedido exitosamente.");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }
}