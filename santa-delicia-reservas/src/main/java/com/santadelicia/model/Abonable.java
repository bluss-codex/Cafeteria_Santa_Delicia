package com.santadelicia.model;

/**
 * C3: contrato común de las reservas que exigen abono (Evento privado y Taller de pintura).
 * La Reserva de mesa no la implementa porque no pide pago adelantado.
 */
public interface Abonable {

    double PORCENTAJE_ABONO = 0.30;

    /** @return el 30 % del precio de la reserva (ya con el descuento R4, si corresponde). */
    double calcularAbono();
}
