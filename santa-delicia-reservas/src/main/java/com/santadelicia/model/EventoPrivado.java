package com.santadelicia.model;

import com.santadelicia.exception.ValidacionException;
import com.santadelicia.util.Validador;

import java.time.LocalDate;

public class EventoPrivado extends Reserva implements Abonable {

    public static final int HORAS_MIN = 2;
    public static final int HORAS_MAX = 8;
    private static final double PRECIO_POR_HORA = 30000;
    private static final double PRECIO_POR_PERSONA = 2000;

    public enum TipoEvento {
        CUMPLEANOS("Cumpleaños"),
        REUNION_TRABAJO("Reunión de trabajo"),
        CELEBRACION("Celebración");

        private final String etiqueta;

        TipoEvento(String etiqueta) {
            this.etiqueta = etiqueta;
        }

        @Override
        public String toString() {
            return etiqueta;
        }
    }

    private int duracionHoras;
    private TipoEvento tipoEvento;

    public EventoPrivado(String codigo, String descripcion, LocalDate fecha, int personas, Estado estado,
                         Cliente cliente, int duracionHoras, TipoEvento tipoEvento) throws ValidacionException {
        super(TipoReserva.EVENTO, codigo, descripcion, fecha, personas, estado, cliente);
        setDuracionHoras(duracionHoras);
        setTipoEvento(tipoEvento);
    }

    public int getDuracionHoras() {
        return duracionHoras;
    }

    public final void setDuracionHoras(int duracionHoras) throws ValidacionException {
        this.duracionHoras = Validador.rango(duracionHoras, "Duración en horas", HORAS_MIN, HORAS_MAX);
    }

    public TipoEvento getTipoEvento() {
        return tipoEvento;
    }

    public final void setTipoEvento(TipoEvento tipoEvento) throws ValidacionException {
        this.tipoEvento = Validador.seleccion(tipoEvento, "un tipo de evento");
    }

    @Override
    protected double calcularPrecioBase() {
        return duracionHoras * PRECIO_POR_HORA + getPersonas() * PRECIO_POR_PERSONA;
    }

    @Override
    public double calcularAbono() {
        return Math.round(calcularPrecio() * PORCENTAJE_ABONO);
    }

    @Override
    public String getDetalle() {
        return tipoEvento + " · " + duracionHoras + " h";
    }
}
