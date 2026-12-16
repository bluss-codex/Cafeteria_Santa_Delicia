package com.santadelicia.model;

public enum TipoReserva {
    MESA('M', "Reserva de mesa"),
    EVENTO('E', "Evento privado"),
    TALLER('T', "Taller de pintura");

    private final char letra;
    private final String etiqueta;

    TipoReserva(char letra, String etiqueta) {
        this.letra = letra;
        this.etiqueta = etiqueta;
    }

    public char getLetra() {
        return letra;
    }

    public static TipoReserva desdeLetra(char letra) {
        for (TipoReserva tipo : values()) {
            if (tipo.letra == letra) {
                return tipo;
            }
        }
        throw new IllegalArgumentException("Tipo de reserva desconocido: " + letra);
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
