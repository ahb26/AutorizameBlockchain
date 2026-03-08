package com.autorizame.autorizame.Enumerados;

public enum EnumEstadoRepartidor {
    REPARTIENDO("El repartidor esta entregando un paquete"),
    REGRESANDO("El repartidor esta de camino a la empresa"),
    FICHADO_SALIDA("El reparidor no esta trabajando");

    private final String descipcion;

    EnumEstadoRepartidor(String descipcion) {
        this.descipcion = descipcion;
    }

    public String getDescripcion() {
        return descipcion;
    }
}
