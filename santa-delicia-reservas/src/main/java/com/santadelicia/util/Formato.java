package com.santadelicia.util;

import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Formatos de presentación para la interfaz. */
public final class Formato {

    private static final NumberFormat PESOS = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-CL"));
    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    static {
        PESOS.setMaximumFractionDigits(0);
    }

    private Formato() {
    }

    public static String pesos(double monto) {
        return PESOS.format(monto);
    }

    public static String fecha(LocalDate fecha) {
        return fecha.format(FECHA);
    }
}
