package com.autorizame.autorizame.DTO;

public record AutorizacionRecogidaDTO(
        String cid,
        String uri,
        String tokenId,
        String txHashMint,
        String txHashTransferencia) {
}
