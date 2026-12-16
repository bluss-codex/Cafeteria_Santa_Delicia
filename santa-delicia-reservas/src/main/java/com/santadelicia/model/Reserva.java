package com.santadelicia.model;

import com.santadelicia.exception.ValidacionException;
import com.santadelicia.util.Validador;

import java.time.LocalDate;

public abstract class Reserva {

    public static final int PERSONAS_MIN = 1;
    public static final int PERSONAS_MAX = 30;
    public static final int RESERVAS_PARA_DESCUENTO = 3;
    public static final double PORCENTAJE_DESCUENTO = 0.10;

    private final TipoReserva tipo;
    private final String codigo;
    private String descripcion;
    private LocalDate fecha;
    private int personas;
    private Estado estado;
    private Cliente cliente;
    private int reservasDelCliente;

    protected Reserva(TipoReserva tipo, String codigo, String descripcion, LocalDate fecha, int personas,
                      Estado estado, Cliente cliente) throws ValidacionException {
        this.tipo = Validador.seleccion(tipo, "el tipo de reserva");
        this.codigo = Validador.codigo(codigo, tipo);
        setDescripcion(descripcion);
        setFecha(fecha);
        setPersonas(personas);
        setEstado(estado);
        setCliente(cliente);
    }

    protected abstract double calcularPrecioBase();

    public abstract String getDetalle();

    public final double calcularPrecio() {
        double base = calcularPrecioBase();
        return tieneDescuento() ? Math.round(base * (1 - PORCENTAJE_DESCUENTO)) : base;
    }

    public final boolean tieneDescuento() {
        return reservasDelCliente >= RESERVAS_PARA_DESCUENTO;
    }

    public TipoReserva getTipo() {
        return tipo;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public final void setDescripcion(String descripcion) throws ValidacionException {
        this.descripcion = Validador.textoObligatorio(descripcion, "Descripción", 100);
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public final void setFecha(LocalDate fecha) throws ValidacionException {
        this.fecha = Validador.seleccion(fecha, "una fecha válida");
    }

    public int getPersonas() {
        return personas;
    }

    public final void setPersonas(int personas) throws ValidacionException {
        this.personas = Validador.rango(personas, "Cantidad de personas", PERSONAS_MIN, PERSONAS_MAX);
    }

    public Estado getEstado() {
        return estado;
    }

    public final void setEstado(Estado estado) throws ValidacionException {
        this.estado = Validador.seleccion(estado, "un estado");
    }

    public Cliente getCliente() {
        return cliente;
    }

    public final void setCliente(Cliente cliente) throws ValidacionException {
        this.cliente = Validador.seleccion(cliente, "un cliente");
    }

    public int getReservasDelCliente() {
        return reservasDelCliente;
    }

    public void setReservasDelCliente(int reservasDelCliente) {
        this.reservasDelCliente = reservasDelCliente;
    }
}
