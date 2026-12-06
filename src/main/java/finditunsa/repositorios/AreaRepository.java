package finditunsa.repositorios;

import finditunsa.modelos.Area;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * PROYECTO: FindIt UNSA
 * RESPONSABLE: INTEGRANTE 1
 * MODULO: Acceso a datos de Áreas Universitarias
 */
public class AreaRepository {

    // Devuelve solo las áreas activas (se usa en los JComboBox de registro de reportes)
    public List<Area> listarActivas() {
        List<Area> lista = new ArrayList<>();
        String sql = "SELECT * FROM areas WHERE activo = true ORDER BY nombre";
        // try-with-resources cierra la conexión y el statement automáticamente
        try (Connection conn = ConexionBD.getConexion();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            // Convertimos cada fila de la tabla en un objeto Area
            while (rs.next()) {
                lista.add(new Area(rs.getInt("id"), rs.getString("nombre"), rs.getBoolean("activo")));
            }
        } catch (SQLException e) {
            // Si falla, se muestra el error y se devuelve una lista vacía
            System.err.println(e.getMessage());
        }
        return lista;
    }

    // Devuelve todas las áreas, activas e inactivas (se usa en el panel de administración)
    public List<Area> listarTodas() {
        List<Area> lista = new ArrayList<>();
        String sql = "SELECT * FROM areas ORDER BY nombre";
        try (Connection conn = ConexionBD.getConexion();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                lista.add(new Area(rs.getInt("id"), rs.getString("nombre"), rs.getBoolean("activo")));
            }
        } catch (SQLException e) {
            System.err.println(e.getMessage());
        }
        return lista;
    }

    // Inserta un área nueva; la columna "activo" queda en true por defecto en la BD
    public void guardar(String nombre) {
        String sql = "INSERT INTO areas (nombre) VALUES (?)";
        try (Connection conn = ConexionBD.getConexion();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, nombre);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            // Se relanza para que la interfaz pueda mostrar el mensaje al usuario
            throw new RuntimeException("Error: " + e.getMessage());
        }
    }

    // Activa o desactiva un área sin borrarla (así se conservan los reportes antiguos)
    public void cambiarEstado(int id, boolean activo) {
        String sql = "UPDATE areas SET activo = ? WHERE id = ?";
        try (Connection conn = ConexionBD.getConexion();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setBoolean(1, activo);
            pstmt.setInt(2, id);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println(e.getMessage());
        }
    }
}
