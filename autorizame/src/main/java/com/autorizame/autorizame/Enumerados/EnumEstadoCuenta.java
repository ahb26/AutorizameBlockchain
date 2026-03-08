package com.autorizame.autorizame.Enumerados;

public enum EnumEstadoCuenta {
    NOREGISTRADO("Cuenta no registrada"),
    REGISTRADO("Cuenta registrada"),
    BANEADO("Cuenta baneada, contacte con el soporte para reactivar su cuenta"),
    BAJA("Cuenta dada de baja, dispone de 30 dias para reactivarla contactando con el soporte");

    private final String descipcion;

    EnumEstadoCuenta(String descipcion) {
        this.descipcion = descipcion;
    }

    public String getDescripcion() {
        return descipcion;
    }
}