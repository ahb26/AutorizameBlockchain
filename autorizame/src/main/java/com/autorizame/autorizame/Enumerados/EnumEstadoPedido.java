package com.autorizame.autorizame.Enumerados;

public enum EnumEstadoPedido {
    COMPRA_REALIZADA("Compra realizada con exito"),
    PROCESANDO("El pedido esta siendo procesado"),
    EN_REPARTO("El pedido esta en reparto"),
    ENTREGADO("El pedido ha sido entregado");

    private final String descripcion;

    EnumEstadoPedido(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getDescripcion() {
        return descripcion;
    }
}