package com.santadelicia.dao;

import com.santadelicia.exception.PersistenciaException;
import com.santadelicia.exception.ValidacionException;
import com.santadelicia.model.Cliente;
import com.santadelicia.model.Estado;
import com.santadelicia.model.EventoPrivado;
import com.santadelicia.model.Reserva;
import com.santadelicia.model.ReservaMesa;
import com.santadelicia.model.TallerPintura;
import com.santadelicia.model.TipoReserva;
import com.santadelicia.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ReservaDAOJdbc implements ReservaDAO {

    private static final String INSERTAR =
            "INSERT INTO reserva (codigo, tipo, descripcion, fecha, personas, estado, rut_cliente, "
                    + "numero_mesa, zona, duracion_horas, tipo_evento, nivel, sesiones) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

    private static final String ACTUALIZAR =
            "UPDATE reserva SET descripcion = ?, fecha = ?, personas = ?, estado = ?, rut_cliente = ?, "
                    + "numero_mesa = ?, zona = ?, duracion_horas = ?, tipo_evento = ?, nivel = ?, sesiones = ? "
                    + "WHERE codigo = ?";

    private static final String ELIMINAR = "DELETE FROM reserva WHERE codigo = ?";

    private static final String EXISTE = "SELECT 1 FROM reserva WHERE codigo = ?";

    private static final String LISTAR =
            "SELECT r.codigo, r.tipo, r.descripcion, r.fecha, r.personas, r.estado, "
                    + "r.numero_mesa, r.zona, r.duracion_horas, r.tipo_evento, r.nivel, r.sesiones, "
                    + "c.rut, c.nombre, c.telefono, "
                    + "(SELECT COUNT(*) FROM reserva x WHERE x.rut_cliente = r.rut_cliente) AS total_cliente "
                    + "FROM reserva r JOIN cliente c ON c.rut = r.rut_cliente "
                    + "ORDER BY r.fecha, r.codigo";

    @Override
    public void insertar(Reserva reserva) throws PersistenciaException {
        try (Connection cn = DatabaseConnection.obtener();
             PreparedStatement ps = cn.prepareStatement(INSERTAR)) {
            ps.setString(1, reserva.getCodigo());
            ps.setString(2, String.valueOf(reserva.getTipo().getLetra()));
            ps.setString(3, reserva.getDescripcion());
            ps.setObject(4, reserva.getFecha());
            ps.setInt(5, reserva.getPersonas());
            ps.setString(6, reserva.getEstado().name());
            ps.setString(7, reserva.getCliente().getRut());
            enlazarDatosPropios(ps, 8, reserva);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo registrar la reserva: " + e.getMessage(), e);
        }
    }

    @Override
    public void actualizar(Reserva reserva) throws PersistenciaException {
        try (Connection cn = DatabaseConnection.obtener();
             PreparedStatement ps = cn.prepareStatement(ACTUALIZAR)) {
            ps.setString(1, reserva.getDescripcion());
            ps.setObject(2, reserva.getFecha());
            ps.setInt(3, reserva.getPersonas());
            ps.setString(4, reserva.getEstado().name());
            ps.setString(5, reserva.getCliente().getRut());
            enlazarDatosPropios(ps, 6, reserva);
            ps.setString(12, reserva.getCodigo());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo actualizar la reserva: " + e.getMessage(), e);
        }
    }

    @Override
    public void eliminar(String codigo) throws PersistenciaException {
        try (Connection cn = DatabaseConnection.obtener();
             PreparedStatement ps = cn.prepareStatement(ELIMINAR)) {
            ps.setString(1, codigo);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo eliminar la reserva: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean existe(String codigo) throws PersistenciaException {
        try (Connection cn = DatabaseConnection.obtener();
             PreparedStatement ps = cn.prepareStatement(EXISTE)) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo verificar el código: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Reserva> listar() throws PersistenciaException {
        List<Reserva> reservas = new ArrayList<>();
        try (Connection cn = DatabaseConnection.obtener();
             PreparedStatement ps = cn.prepareStatement(LISTAR);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                reservas.add(mapear(rs));
            }
        } catch (SQLException | ValidacionException | IllegalArgumentException e) {
            throw new PersistenciaException("No se pudo obtener la lista de reservas: " + e.getMessage(), e);
        }
        return reservas;
    }

    private void enlazarDatosPropios(PreparedStatement ps, int inicio, Reserva reserva) throws SQLException {
        Integer mesa = null;
        String zona = null;
        Integer horas = null;
        String tipoEvento = null;
        String nivel = null;
        Integer sesiones = null;

        if (reserva instanceof ReservaMesa m) {
            mesa = m.getNumeroMesa();
            zona = m.getZona().name();
        } else if (reserva instanceof EventoPrivado e) {
            horas = e.getDuracionHoras();
            tipoEvento = e.getTipoEvento().name();
        } else if (reserva instanceof TallerPintura t) {
            nivel = t.getNivel().name();
            sesiones = t.getSesiones();
        }

        ps.setObject(inicio, mesa, Types.INTEGER);
        ps.setObject(inicio + 1, zona, Types.VARCHAR);
        ps.setObject(inicio + 2, horas, Types.INTEGER);
        ps.setObject(inicio + 3, tipoEvento, Types.VARCHAR);
        ps.setObject(inicio + 4, nivel, Types.VARCHAR);
        ps.setObject(inicio + 5, sesiones, Types.INTEGER);
    }

    private Reserva mapear(ResultSet rs) throws SQLException, ValidacionException {
        Cliente cliente = new Cliente(rs.getString("rut"), rs.getString("nombre"), rs.getString("telefono"));
        String codigo = rs.getString("codigo");
        String descripcion = rs.getString("descripcion");
        LocalDate fecha = rs.getObject("fecha", LocalDate.class);
        int personas = rs.getInt("personas");
        Estado estado = Estado.valueOf(rs.getString("estado"));
        TipoReserva tipo = TipoReserva.desdeLetra(rs.getString("tipo").charAt(0));

        Reserva reserva = switch (tipo) {
            case MESA -> new ReservaMesa(codigo, descripcion, fecha, personas, estado, cliente,
                    rs.getInt("numero_mesa"), ReservaMesa.Zona.valueOf(rs.getString("zona")));
            case EVENTO -> new EventoPrivado(codigo, descripcion, fecha, personas, estado, cliente,
                    rs.getInt("duracion_horas"), EventoPrivado.TipoEvento.valueOf(rs.getString("tipo_evento")));
            case TALLER -> new TallerPintura(codigo, descripcion, fecha, personas, estado, cliente,
                    TallerPintura.Nivel.valueOf(rs.getString("nivel")), rs.getInt("sesiones"));
        };
        reserva.setReservasDelCliente(rs.getInt("total_cliente"));
        return reserva;
    }
}
