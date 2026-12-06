package finditunsa.repositorios;

import finditunsa.modelos.Catalogo;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * PROYECTO: FindIt UNSA
 * SPRINT: 5
 * RESPONSABLE: INTEGRANTE 1
 * MODULO: Acceso a datos de Catálogos (Color, Marca, Lugar, Categoría)
 */
public class CatalogoRepository {

    // Lista los valores de un tipo de catálogo (COLOR, MARCA, LUGAR o CATEGORIA)
    // soloActivos = true  -> para los combos de registro de reportes
    // soloActivos = false -> para el panel de administración
    public List<Catalogo> listarPorTipo(String tipo, boolean soloActivos) {
        List<Catalogo> lista = new ArrayList<>();
        // Elegimos la consulta según si se quieren solo los activos o todos
        String sql = soloActivos
                ? "SELECT * FROM catalogos WHERE tipo = ? AND activo = true ORDER BY nombre"
                : "SELECT * FROM catalogos WHERE tipo = ? ORDER BY nombre";
        try (Connection conn = ConexionBD.getConexion();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, tipo);
            ResultSet rs = pstmt.executeQuery();
            // Convertimos cada fila de la tabla en un objeto Catalogo
            while (rs.next()) {
                lista.add(new Catalogo(rs.getInt("id"), rs.getString("tipo"),
                        rs.getString("nombre"), rs.getBoolean("activo")));
            }
        } catch (SQLException e) {
            // Si falla, se muestra el error y se devuelve una lista vacía
            System.err.println(e.getMessage());
        }
        return lista;
    }

    // Inserta un valor nuevo dentro de un tipo de catálogo
    public void guardar(String tipo, String nombre) {
        String sql = "INSERT INTO catalogos (tipo, nombre) VALUES (?, ?)";
        try (Connection conn = ConexionBD.getConexion();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, tipo);
            pstmt.setString(2, nombre);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            // Se relanza para que la interfaz pueda mostrar el mensaje al usuario
            throw new RuntimeException("Error: " + e.getMessage());
        }
    }

    // Activa o desactiva un valor sin borrarlo (así se conservan los reportes antiguos)
    public void cambiarEstado(int id, boolean activo) {
        String sql = "UPDATE catalogos SET activo = ? WHERE id = ?";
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
