package com.autorizame.autorizame.Controladores;

import com.autorizame.autorizame.Enumerados.EnumEstadoCuenta;
import com.autorizame.autorizame.Modelos.Usuario;
import com.autorizame.autorizame.Servicios.ServicioUsuarioAdministrador;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("${api.version}${api.administrador.path}")
public class ControladorUsuarioAdministrador {

    @Autowired
    private ServicioUsuarioAdministrador servicioUsuarioAdministrador;

    @Operation(summary = "Eliminar un usuario", description = "Permite a un administrador eliminar un usuario por su email.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Usuario eliminado exitosamente", content = @Content),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida", content = @Content),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content)
    })
    @DeleteMapping("/usuarios/eliminar-usuario")
    public ResponseEntity<String> eliminarUsuario(
            @RequestParam @NotBlank(message = "El email no puede estar vacío.") @Email(message = "El email debe ser válido.") String email) {
        try {
            boolean eliminado = servicioUsuarioAdministrador.eliminarUsuario(email);
            if (eliminado) {
                return ResponseEntity.ok("Usuario eliminado exitosamente.");
            } else {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("No se pudo eliminar al usuario.");
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    @Operation(summary = "Cambiar estado de cuenta", description = "Permite a un administrador cambiar el estado de la cuenta de un usuario.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Estado de cuenta cambiado exitosamente", content = @Content),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida", content = @Content),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content)
    })
    @PostMapping("/usuarios/cambiar-estado")
    public ResponseEntity<String> cambiarEstadoCuenta(
            @RequestParam @NotBlank(message = "El email del solicitante no puede estar vacío.") @Email(message = "El email debe ser válido.") String emailSolicitante,
            @RequestParam @NotBlank(message = "El email objetivo no puede estar vacío.") @Email(message = "El email debe ser válido.") String emailObjetivo,
            @RequestParam @NotNull(message = "El nuevo estado no puede ser nulo.") EnumEstadoCuenta nuevoEstado) {
        try {
            Usuario usuarioSolicitante = servicioUsuarioAdministrador.obtenerUsuarioPorEmail(emailSolicitante);
            Usuario usuarioObjetivo = servicioUsuarioAdministrador.obtenerUsuarioPorEmail(emailObjetivo);

            servicioUsuarioAdministrador.cambiarEstadoCuenta(usuarioSolicitante, usuarioObjetivo, nuevoEstado);
            return ResponseEntity.ok("Estado de la cuenta actualizado exitosamente.");
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error al cambiar el estado de la cuenta.");
        }
    }

    @Operation(summary = "Registrar una empresa", description = "Permite a un administrador registrar una nueva empresa.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Empresa registrada exitosamente", content = @Content),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida", content = @Content),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content)
    })
    @PostMapping("/empresas/registrar-empresa")
    public ResponseEntity<String> registrarEmpresa(
            @RequestParam @NotBlank(message = "El nombre de la empresa no puede estar vacío.") String nombreEmpresa,
            @RequestParam @NotBlank(message = "El email de la empresa no puede estar vacío.") @Email(message = "El email debe ser válido.") String emailEmpresa,
            @RequestParam @NotBlank(message = "La contraseña no puede estar vacía.") String contrasenia,
            @RequestParam @NotBlank(message = "La dirección blockchain no puede estar vacía.") String direccionBlockchain,
            @RequestParam @NotBlank(message = "El teléfono de la empresa no puede estar vacío.") @Pattern(regexp = "\\+?\\d{10,15}", message = "El teléfono debe ser válido y contener entre 10 y 15 dígitos.") String telefonoEmpresa) {
        try {
            servicioUsuarioAdministrador.registrarEmpresa(nombreEmpresa, emailEmpresa, contrasenia, direccionBlockchain, telefonoEmpresa);
            return ResponseEntity.ok("Empresa registrada exitosamente.");
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error al registrar la empresa.");
        }
    }

    @Operation(summary = "Modificar datos de una empresa", description = "Permite a un administrador modificar los datos de una empresa existente.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Datos de la empresa modificados exitosamente", content = @Content),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida", content = @Content),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content)
    })
    @PutMapping("/empresas/modificar")
    public ResponseEntity<String> modificarDatosEmpresa(
            @RequestParam @NotBlank(message = "El nombre actual de la empresa no puede estar vacío.") String nombreActual,
            @RequestParam @NotBlank(message = "El nuevo nombre de la empresa no puede estar vacío.") String nuevoNombre,
            @RequestParam @NotBlank(message = "El nuevo correo de la empresa no puede estar vacío.") @Email(message = "El nuevo correo debe ser válido.") String nuevoCorreo,
            @RequestParam @NotBlank(message = "El nuevo teléfono de la empresa no puede estar vacío.") @Pattern(regexp = "\\+?\\d{10,15}", message = "El teléfono debe ser válido y contener entre 10 y 15 dígitos.") String nuevoTelefono) {
        try {
            boolean modificado = servicioUsuarioAdministrador.modificarDatosEmpresa(nombreActual, nuevoNombre, nuevoCorreo, nuevoTelefono);
            if (modificado) {
                return ResponseEntity.ok("Datos de la empresa modificados exitosamente.");
            } else {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("No se pudieron modificar los datos de la empresa.");
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    @Operation(summary = "Eliminar una empresa", description = "Permite a un administrador eliminar una empresa existente.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Empresa eliminada exitosamente", content = @Content),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida", content = @Content),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content)
    })
    @DeleteMapping("/empresas/eliminar")
    public ResponseEntity<String> eliminarEmpresa(
            @RequestParam @NotBlank(message = "El nombre de la empresa no puede estar vacío.") String nombreEmpresa) {
        try {
            boolean eliminada = servicioUsuarioAdministrador.eliminarEmpresa(nombreEmpresa);
            if (eliminada) {
                return ResponseEntity.ok("Empresa eliminada exitosamente.");
            } else {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("No se pudo eliminar la empresa.");
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }
}