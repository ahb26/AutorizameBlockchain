package com.autorizame.autorizame.DTO;

import java.time.LocalDateTime;

public class UsuarioPerfilDTO {
    private String nombre;
    private String correo;
    private LocalDateTime fechaRegistro;

    public UsuarioPerfilDTO(String nombre, String correo, LocalDateTime fechaRegistro) {
        this.nombre = nombre;
        this.correo = correo;
        this.fechaRegistro = fechaRegistro;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public LocalDateTime getFechaRegistro() {
        return fechaRegistro;
    }

    public void setFechaRegistro(LocalDateTime fechaRegistro) {
        this.fechaRegistro = fechaRegistro;
    }
}