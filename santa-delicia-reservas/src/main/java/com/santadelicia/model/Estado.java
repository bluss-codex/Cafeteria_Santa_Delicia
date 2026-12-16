package com.santadelicia.model;

public enum Estado {
    PENDIENTE("Pendiente"),
    CONFIRMADA("Confirmada"),
    REALIZADA("Realizada");

    private final String etiqueta;

    Estado(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
