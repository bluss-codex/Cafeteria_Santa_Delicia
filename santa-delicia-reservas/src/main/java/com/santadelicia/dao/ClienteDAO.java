package com.santadelicia.dao;

import com.santadelicia.exception.PersistenciaException;
import com.santadelicia.model.Cliente;

import java.util.List;
import java.util.Optional;

public interface ClienteDAO {

    void insertar(Cliente cliente) throws PersistenciaException;

    Optional<Cliente> buscarPorRut(String rut) throws PersistenciaException;

    List<Cliente> listar() throws PersistenciaException;
}
