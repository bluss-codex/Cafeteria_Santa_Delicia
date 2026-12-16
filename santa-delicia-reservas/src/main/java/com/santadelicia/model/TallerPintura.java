package com.santadelicia.model;

import com.santadelicia.exception.ValidacionException;
import com.santadelicia.util.Validador;

import java.time.LocalDate;

public class TallerPintura extends Reserva implements Abonable {

    public static final int SESIONES_MIN = 1;
    public static final int SESIONES_MAX = 5;
    private static final double PRECIO_POR_SESION = 12000;
    private static final double RECARGO_AVANZADO = 8000;

    public enum Nivel {
        BASICO("Básico"),
        INTERMEDIO("Intermedio"),
        AVANZADO("Avanzado");

        private final String etiqueta;

        Nivel(String etiqueta) {
            this.etiqueta = etiqueta;
        }

        @Override
        public String toString() {
            return etiqueta;
        }
    }

    private Nivel nivel;
    private int sesiones;

    public TallerPintura(String codigo, String descripcion, LocalDate fecha, int personas, Estado estado,
                         Cliente cliente, Nivel nivel, int sesiones) throws ValidacionException {
        super(TipoReserva.TALLER, codigo, descripcion, fecha, personas, estado, cliente);
        setNivel(nivel);
        setSesiones(sesiones);
    }

    public Nivel getNivel() {
        return nivel;
    }

    public final void setNivel(Nivel nivel) throws ValidacionException {
        this.nivel = Validador.seleccion(nivel, "un nivel");
    }

    public int getSesiones() {
        return sesiones;
    }

    public final void setSesiones(int sesiones) throws ValidacionException {
        this.sesiones = Validador.rango(sesiones, "Cantidad de sesiones", SESIONES_MIN, SESIONES_MAX);
    }

    @Override
    protected double calcularPrecioBase() {
        return sesiones * PRECIO_POR_SESION + (nivel == Nivel.AVANZADO ? RECARGO_AVANZADO : 0);
    }

    @Override
    public double calcularAbono() {
        return Math.round(calcularPrecio() * PORCENTAJE_ABONO);
    }

    @Override
    public String getDetalle() {
        return nivel + " · " + sesiones + (sesiones == 1 ? " sesión" : " sesiones");
    }
}
