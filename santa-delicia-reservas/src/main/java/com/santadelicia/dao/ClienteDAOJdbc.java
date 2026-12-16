package com.santadelicia.dao;

import com.santadelicia.exception.PersistenciaException;
import com.santadelicia.exception.ValidacionException;
import com.santadelicia.model.Cliente;
import com.santadelicia.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ClienteDAOJdbc implements ClienteDAO {

    private static final String INSERTAR = "INSERT INTO cliente (rut, nombre, telefono) VALUES (?, ?, ?)";
    private static final String POR_RUT = "SELECT rut, nombre, telefono FROM cliente WHERE rut = ?";
    private static final String TODOS = "SELECT rut, nombre, telefono FROM cliente ORDER BY nombre";

    @Override
    public void insertar(Cliente cliente) throws PersistenciaException {
        try (Connection cn = DatabaseConnection.obtener();
             PreparedStatement ps = cn.prepareStatement(INSERTAR)) {
            ps.setString(1, cliente.getRut());
            ps.setString(2, cliente.getNombre());
            ps.setString(3, cliente.getTelefono());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo registrar el cliente: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Cliente> buscarPorRut(String rut) throws PersistenciaException {
        try (Connection cn = DatabaseConnection.obtener();
             PreparedStatement ps = cn.prepareStatement(POR_RUT)) {
            ps.setString(1, rut);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        } catch (SQLException | ValidacionException e) {
            throw new PersistenciaException("No se pudo buscar el cliente: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Cliente> listar() throws PersistenciaException {
        List<Cliente> clientes = new ArrayList<>();
        try (Connection cn = DatabaseConnection.obtener();
             PreparedStatement ps = cn.prepareStatement(TODOS);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                clientes.add(mapear(rs));
            }
        } catch (SQLException | ValidacionException e) {
            throw new PersistenciaException("No se pudo obtener la lista de clientes: " + e.getMessage(), e);
        }
        return clientes;
    }

    private Cliente mapear(ResultSet rs) throws SQLException, ValidacionException {
        return new Cliente(rs.getString("rut"), rs.getString("nombre"), rs.getString("telefono"));
    }
}
