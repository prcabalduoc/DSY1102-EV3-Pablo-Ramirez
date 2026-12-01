package cl.duoc.viviendas.dao;

import cl.duoc.viviendas.conexion.ConexionBD;
import cl.duoc.viviendas.model.Casa;
import cl.duoc.viviendas.model.Departamento;
import cl.duoc.viviendas.model.Vivienda;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class ViviendaDAOImpl implements ViviendaDAO {

    private static final int TIPO_DEPARTAMENTO = 1;
    private static final int TIPO_CASA = 2;

    private static final String SQL_OBTENER_TODOS = """
            SELECT id, id_tipo, codigo, superficie, habitaciones,
                piso, gasto_comun_al_dia, estacionamiento, patio
            FROM vivienda
            ORDER BY id
            """;

    private static final String SQL_INSERTAR = """
            INSERT INTO vivienda (
                id_tipo, codigo, superficie, habitaciones,
                piso, gasto_comun_al_dia, estacionamiento, patio
            ) VALUES (?, ?, ?, ?, ?, ?, ?, ?)
            """;

    private static final String SQL_ACTUALIZAR = """
            UPDATE vivienda
            SET id_tipo = ?, codigo = ?, superficie = ?, habitaciones = ?,
                piso = ?, gasto_comun_al_dia = ?, estacionamiento = ?, patio = ?
            WHERE id = ?
            """;

    private static final String SQL_ELIMINAR = """
            DELETE FROM vivienda
            WHERE id = ?
            """;

    @Override
    public List<Vivienda> obtenerTodos() throws PersistenciaException {
        List<Vivienda> viviendas = new ArrayList<>();

        try (Connection conn = ConexionBD.getConnection();
                PreparedStatement ps = conn.prepareStatement(SQL_OBTENER_TODOS);
                ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                viviendas.add(mapearVivienda(rs));
            }
            return viviendas;
        } catch (SQLException | IllegalArgumentException e) {
            throw new PersistenciaException("Error al obtener las viviendas: " + e.getMessage(), e);
        }
    }

    @Override
    public void insertar(Vivienda vivienda) throws PersistenciaException {
        if (vivienda == null) {
            throw new PersistenciaException("Error al insertar vivienda: el registro no puede ser nulo.");
        }

        try (Connection conn = ConexionBD.getConnection();
                PreparedStatement ps = conn.prepareStatement(SQL_INSERTAR, Statement.RETURN_GENERATED_KEYS)) {

            rellenarParametrosComunesYTipo(ps, vivienda);
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("Error al insertar vivienda: no se insertó ningún registro.");
            }

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    vivienda.setId(keys.getInt(1));
                } else {
                    throw new PersistenciaException("Error al insertar vivienda: no se obtuvo el ID generado.");
                }
            }
        } catch (SQLException | IllegalArgumentException e) {
            throw new PersistenciaException("Error al insertar vivienda: " + e.getMessage(), e);
        }
    }

    @Override
    public void actualizar(Vivienda vivienda) throws PersistenciaException {
        if (vivienda == null) {
            throw new PersistenciaException("Error al actualizar vivienda: el registro no puede ser nulo.");
        }
        if (vivienda.getId() <= 0) {
            throw new PersistenciaException("Error al actualizar vivienda: el ID debe ser mayor que cero.");
        }

        try (Connection conn = ConexionBD.getConnection();
                PreparedStatement ps = conn.prepareStatement(SQL_ACTUALIZAR)) {

            rellenarParametrosComunesYTipo(ps, vivienda);
            ps.setInt(9, vivienda.getId());

            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException(
                        "Error al actualizar vivienda: no existe el ID " + vivienda.getId() + ".");
            }
        } catch (SQLException | IllegalArgumentException e) {
            throw new PersistenciaException("Error al actualizar vivienda: " + e.getMessage(), e);
        }
    }

    @Override
    public void eliminar(int id) throws PersistenciaException {
        if (id <= 0) {
            throw new PersistenciaException("Error al eliminar vivienda: el ID debe ser mayor que cero.");
        }

        try (Connection conn = ConexionBD.getConnection();
                PreparedStatement ps = conn.prepareStatement(SQL_ELIMINAR)) {

            ps.setInt(1, id);
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("Error al eliminar vivienda: no existe el ID " + id + ".");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar vivienda: " + e.getMessage(), e);
        }
    }

    private void rellenarParametrosComunesYTipo(PreparedStatement ps, Vivienda vivienda) throws SQLException {
        ps.setString(2, vivienda.getCodigo());
        ps.setDouble(3, vivienda.getSuperficie());
        ps.setInt(4, vivienda.getHabitaciones());

        if (vivienda instanceof Departamento dep) {
            ps.setInt(1, TIPO_DEPARTAMENTO);
            ps.setInt(5, dep.getPiso());
            ps.setInt(6, dep.isGastoComunAlDia() ? 1 : 0);
            ps.setInt(7, dep.isEstacionamiento() ? 1 : 0);
            ps.setNull(8, Types.NUMERIC);
        } else if (vivienda instanceof Casa casa) {
            ps.setInt(1, TIPO_CASA);
            ps.setNull(5, Types.INTEGER);
            ps.setNull(6, Types.NUMERIC);
            ps.setNull(7, Types.NUMERIC);
            ps.setInt(8, casa.isPatio() ? 1 : 0);
        } else {
            throw new IllegalArgumentException("Tipo de vivienda no soportado: " + vivienda.getClass().getName());
        }
    }

    private Vivienda mapearVivienda(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        int idTipo = rs.getInt("id_tipo");
        String codigo = rs.getString("codigo");
        double superficie = rs.getDouble("superficie");
        int habitaciones = rs.getInt("habitaciones");

        Vivienda vivienda;
        if (idTipo == TIPO_DEPARTAMENTO) {
            int piso = rs.getInt("piso");
            boolean gastoComunAlDia = rs.getBoolean("gasto_comun_al_dia");
            boolean estacionamiento = rs.getBoolean("estacionamiento");
            vivienda = new Departamento(codigo, superficie, habitaciones, piso, gastoComunAlDia, estacionamiento);
        } else if (idTipo == TIPO_CASA) {
            boolean patio = rs.getBoolean("patio");
            vivienda = new Casa(codigo, superficie, habitaciones, patio);
        } else {
            throw new SQLException("Tipo de vivienda desconocido en BD: " + idTipo);
        }

        vivienda.setId(id);
        return vivienda;
    }
}
