package com.santadelicia.model;

import com.santadelicia.exception.ValidacionException;
import com.santadelicia.util.Validador;

import java.time.LocalDate;

public class ReservaMesa extends Reserva {

    public static final int MESA_MIN = 1;
    public static final int MESA_MAX = 15;
    private static final double PRECIO_POR_PERSONA = 2500;
    private static final double RECARGO_TERRAZA = 4000;

    public enum Zona {
        COMEDOR_INTERIOR("Comedor interior"),
        TERRAZA("Terraza"),
        AFUERA("Afuera");

        private final String etiqueta;

        Zona(String etiqueta) {
            this.etiqueta = etiqueta;
        }

        @Override
        public String toString() {
            return etiqueta;
        }
    }

    private int numeroMesa;
    private Zona zona;

    public ReservaMesa(String codigo, String descripcion, LocalDate fecha, int personas, Estado estado,
                       Cliente cliente, int numeroMesa, Zona zona) throws ValidacionException {
        super(TipoReserva.MESA, codigo, descripcion, fecha, personas, estado, cliente);
        setNumeroMesa(numeroMesa);
        setZona(zona);
    }

    public int getNumeroMesa() {
        return numeroMesa;
    }

    public final void setNumeroMesa(int numeroMesa) throws ValidacionException {
        this.numeroMesa = Validador.rango(numeroMesa, "Número de mesa", MESA_MIN, MESA_MAX);
    }

    public Zona getZona() {
        return zona;
    }

    public final void setZona(Zona zona) throws ValidacionException {
        this.zona = Validador.seleccion(zona, "una zona");
    }

    @Override
    protected double calcularPrecioBase() {
        return getPersonas() * PRECIO_POR_PERSONA + (zona == Zona.TERRAZA ? RECARGO_TERRAZA : 0);
    }

    @Override
    public String getDetalle() {
        return "Mesa " + numeroMesa + " · " + zona;
    }
}
