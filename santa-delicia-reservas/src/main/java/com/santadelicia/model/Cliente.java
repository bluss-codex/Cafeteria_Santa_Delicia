package com.santadelicia.model;

import com.santadelicia.exception.ValidacionException;
import com.santadelicia.util.Validador;

import java.util.Objects;

public class Cliente {

    private final String rut;
    private String nombre;
    private String telefono;

    public Cliente(String rut, String nombre, String telefono) throws ValidacionException {
        this.rut = Validador.rut(rut);
        setNombre(nombre);
        setTelefono(telefono);
    }

    public String getRut() {
        return rut;
    }

    public String getNombre() {
        return nombre;
    }

    public final void setNombre(String nombre) throws ValidacionException {
        this.nombre = Validador.textoObligatorio(nombre, "Nombre completo", 80);
    }

    public String getTelefono() {
        return telefono;
    }

    public final void setTelefono(String telefono) throws ValidacionException {
        this.telefono = Validador.telefono(telefono);
    }

    @Override
    public boolean equals(Object otro) {
        return otro instanceof Cliente c && rut.equals(c.rut);
    }

    @Override
    public int hashCode() {
        return Objects.hash(rut);
    }

    @Override
    public String toString() {
        return nombre + " (" + rut + ")";
    }
}
