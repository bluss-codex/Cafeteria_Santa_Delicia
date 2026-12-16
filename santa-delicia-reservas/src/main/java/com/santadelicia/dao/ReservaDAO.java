package com.santadelicia.dao;

import com.santadelicia.exception.PersistenciaException;
import com.santadelicia.model.Reserva;

import java.util.List;

public interface ReservaDAO {

    void insertar(Reserva reserva) throws PersistenciaException;

    void actualizar(Reserva reserva) throws PersistenciaException;

    void eliminar(String codigo) throws PersistenciaException;

    boolean existe(String codigo) throws PersistenciaException;

    List<Reserva> listar() throws PersistenciaException;
}
