package com.autorizame.autorizame.Controladores;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.autorizame.autorizame.Modelos.Usuario;
import com.autorizame.autorizame.Servicios.ServicioUsuarioSinRegistrar;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.media.Content;


@RestController
@RequestMapping("${api.version}${api.sinRegistrar.path}")
public class ControladorUsuarioSinRegistrar {

    @Autowired
    private ServicioUsuarioSinRegistrar servicioUsuarioSinRegistrar;

    @Operation(summary = "Registrar un usuario", description = "Permite registrar un nuevo usuario.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Usuario registrado exitosamente", content = @Content),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida", content = @Content),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content)
    })
    @PostMapping("/registro")
    public ResponseEntity<String> registrarUsuario(
            @RequestParam @NotBlank(message = "El nombre no puede estar vacío.") String nombre,
            @RequestParam @NotBlank(message = "El email no puede estar vacío.") @Email(message = "El email debe ser válido.") String email,
            @RequestParam @NotBlank(message = "La contraseña no puede estar vacía.") String contrasenia,
            @RequestParam @NotBlank(message = "La dirección blockchain no puede estar vacía.") String direccionBlockchain) {
        try {
            boolean registrado = servicioUsuarioSinRegistrar.registrarUsuario(nombre, email, contrasenia, direccionBlockchain);
            if (registrado) {
                return ResponseEntity.status(HttpStatus.CREATED).body("Usuario sin registrar creado exitosamente");
            } else {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("No se pudo registrar al usuario");
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    @Operation(summary = "Iniciar sesión de usuario", description = "Permite a un usuario iniciar sesión.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Inicio de sesión exitoso", content = @Content),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida", content = @Content),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content)
    })
    @PostMapping("/login")
    public ResponseEntity<String> logearUsuario(
            @RequestParam @NotBlank(message = "El email no puede estar vacío.") @Email(message = "El email debe ser válido.") String email,
            @RequestParam @NotBlank(message = "La contraseña no puede estar vacía.") String contrasenia) {
        try {
            Usuario usuario = servicioUsuarioSinRegistrar.logearUsuario(email, contrasenia);
            return ResponseEntity.ok("Inicio de sesión exitoso para: " + usuario.getNombre());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

}