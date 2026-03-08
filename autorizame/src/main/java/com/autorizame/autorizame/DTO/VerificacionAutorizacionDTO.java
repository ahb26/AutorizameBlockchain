package com.autorizame.autorizame.DTO;

public record VerificacionAutorizacionDTO(
        boolean autorizado,
        String mensaje,
        String tokenId,
        String propietarioActual) {
}
