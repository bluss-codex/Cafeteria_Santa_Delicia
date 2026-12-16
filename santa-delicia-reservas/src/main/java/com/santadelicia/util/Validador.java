package com.santadelicia.util;

import com.santadelicia.exception.ValidacionException;
import com.santadelicia.model.TipoReserva;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.regex.Pattern;

/** Validaciones reutilizables (C7). Cada error indica qué debe corregir el usuario. */
public final class Validador {

    public static final int DIAS_MAXIMOS_ANTICIPACION = 60;

    private static final Pattern RUT = Pattern.compile("^\\d{2}\\.\\d{3}\\.\\d{3}-[0-9K]$");
    private static final Pattern TELEFONO = Pattern.compile("^\\d{9}$");
    private static final Pattern CODIGO = Pattern.compile("^R[MET]-\\d{4}$");
    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private Validador() {
    }

    public static String textoObligatorio(String valor, String campo, int maximo) throws ValidacionException {
        if (valor == null || valor.isBlank()) {
            throw new ValidacionException("El campo \"" + campo + "\" es obligatorio.");
        }
        String limpio = valor.trim();
        if (limpio.length() > maximo) {
            throw new ValidacionException("El campo \"" + campo + "\" admite como máximo " + maximo + " caracteres.");
        }
        return limpio;
    }

    public static int rango(int valor, String campo, int minimo, int maximo) throws ValidacionException {
        if (valor < minimo || valor > maximo) {
            throw new ValidacionException("\"" + campo + "\" debe estar entre " + minimo + " y " + maximo + ".");
        }
        return valor;
    }

    /** Convierte un texto a entero y verifica que esté dentro del rango. */
    public static int entero(String texto, String campo, int minimo, int maximo) throws ValidacionException {
        if (texto == null || texto.isBlank()) {
            throw new ValidacionException("El campo \"" + campo + "\" es obligatorio.");
        }
        int valor;
        try {
            valor = Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new ValidacionException("\"" + campo + "\" debe ser un número entero entre " + minimo + " y " + maximo + ".");
        }
        return rango(valor, campo, minimo, maximo);
    }

    /** Verifica que se haya elegido una opción de una lista cerrada. */
    public static <T> T seleccion(T valor, String descripcion) throws ValidacionException {
        if (valor == null) {
            throw new ValidacionException("Seleccione " + descripcion + ".");
        }
        return valor;
    }

    /** C5: formato R + M/E/T + guion + 4 dígitos, y la letra debe corresponder al tipo. */
    public static String codigo(String codigo, TipoReserva tipo) throws ValidacionException {
        if (codigo == null || codigo.isBlank()) {
            throw new ValidacionException("El campo \"Código\" es obligatorio.");
        }
        String limpio = codigo.trim();
        if (!CODIGO.matcher(limpio).matches()) {
            throw new ValidacionException("El código debe tener el formato R + M, E o T + guion + 4 dígitos (ej.: RM-0021).");
        }
        if (limpio.charAt(1) != tipo.getLetra()) {
            throw new ValidacionException("La letra del código (" + limpio.charAt(1) + ") no corresponde al tipo \""
                    + tipo + "\"; debe ser " + tipo.getLetra() + " (ej.: R" + tipo.getLetra() + "-0021).");
        }
        return limpio;
    }

    public static String rut(String rut) throws ValidacionException {
        if (rut == null || rut.isBlank()) {
            throw new ValidacionException("El campo \"RUT\" es obligatorio.");
        }
        String limpio = rut.trim().toUpperCase(Locale.ROOT);
        if (!RUT.matcher(limpio).matches()) {
            throw new ValidacionException("El RUT debe tener el formato NN.NNN.NNN-D, con puntos y guion (ej.: 11.111.111-1).");
        }
        return limpio;
    }

    public static String telefono(String telefono) throws ValidacionException {
        if (telefono == null || telefono.isBlank()) {
            throw new ValidacionException("El campo \"Teléfono\" es obligatorio.");
        }
        String limpio = telefono.trim();
        if (!TELEFONO.matcher(limpio).matches()) {
            throw new ValidacionException("El teléfono debe tener exactamente 9 dígitos, sin espacios ni símbolos.");
        }
        return limpio;
    }

    /** La fecha solo se restringe al CREAR la reserva (hoy hasta 60 días más); al editar no se aplica. */
    public static void fechaDeCreacion(LocalDate fecha) throws ValidacionException {
        LocalDate hoy = LocalDate.now();
        LocalDate limite = hoy.plusDays(DIAS_MAXIMOS_ANTICIPACION);
        if (fecha.isBefore(hoy) || fecha.isAfter(limite)) {
            throw new ValidacionException("La fecha debe estar entre hoy (" + hoy.format(FORMATO_FECHA)
                    + ") y " + limite.format(FORMATO_FECHA) + ".");
        }
    }
}
