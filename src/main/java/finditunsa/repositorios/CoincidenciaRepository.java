package finditunsa.repositorios;

import finditunsa.modelos.Coincidencia;
import finditunsa.modelos.ReporteEncontrado;
import finditunsa.modelos.ReportePerdido;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Arrays;

/**
 * RESPONSABLE: INTEGRANTE 3
 * MODULO: Repositorio de Coincidencias
 * DESCRIPCION: Gestiona las operaciones de base de datos para la tabla 'coincidencias'.
 *              Aplica el patrón DAO y utiliza PreparedStatement para evitar inyecciones SQL.
 */
public class CoincidenciaRepository {
    private final ReporteRepository reporteRepository;

    public CoincidenciaRepository(ReporteRepository reporteRepository) {
        this.reporteRepository = reporteRepository;
    }

    /**
     * Elimina todas las coincidencias de la base de datos.
     * Se utiliza antes de recalcular las coincidencias para evitar datos duplicados o desactualizados.
     */
    public void eliminarTodas() {
        String sql = "DELETE FROM coincidencias";
        // try-with-resources asegura el cierre de la conexión y el statement
        try (Connection conn = ConexionBD.getConexion();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Error al limpiar coincidencias: " + e.getMessage());
        }
    }

    /**
     * Guarda una nueva coincidencia calculada por el CoincidenciaService.
     */
    public void guardar(Coincidencia c) {
        String sql = "INSERT INTO coincidencias (id_reporte_perdido, id_reporte_encontrado, puntaje, caracteristicas) VALUES (?,?,?,?)";
        try (Connection conn = ConexionBD.getConexion();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, c.getReportePerdido().getId());
            pstmt.setInt(2, c.getReporteEncontrado().getId());
            pstmt.setInt(3, c.getPuntaje());
            // Guardamos la lista de características (String) separada por comas en un solo campo de la BD
            pstmt.setString(4, String.join(", ", c.getCaracteristicasCoincidentes()));
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Error al guardar coincidencia: " + e.getMessage());
        }
    }

    /**
     * Recupera todas las coincidencias de la base de datos.
     * Realiza un proceso de "hidratación": como la BD solo guarda los IDs (claves foráneas),
     * este método busca los reportes completos usando el ReporteRepository.
     */
    public List<Coincidencia> listarTodas() {
        List<Coincidencia> lista = new ArrayList<>();
        String sql = "SELECT * FROM coincidencias";

        try (Connection conn = ConexionBD.getConexion();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                int id = rs.getInt("id");
                int idPerdido = rs.getInt("id_reporte_perdido");
                int idEncontrado = rs.getInt("id_reporte_encontrado");
                int puntaje = rs.getInt("puntaje");
                // Convertimos el String separado por comas de vuelta a un Arreglo
                String[] caractArray = rs.getString("caracteristicas").split(", ");

                // Buscamos los reportes en la base de datos para armar el objeto Java completo
                ReportePerdido perdido = (ReportePerdido) reporteRepository.buscarPorId(idPerdido).orElse(null);
                ReporteEncontrado encontrado = (ReporteEncontrado) reporteRepository.buscarPorId(idEncontrado).orElse(null);

                // Solo agregamos a la lista si ambos reportes existen (integridad referencial)
                if (perdido != null && encontrado != null) {
                    Coincidencia c = new Coincidencia(id, perdido, encontrado, puntaje, new ArrayList<>(Arrays.asList(caractArray)));
                    lista.add(c);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al listar coincidencias: " + e.getMessage());
        }
        return lista;
    }
}
