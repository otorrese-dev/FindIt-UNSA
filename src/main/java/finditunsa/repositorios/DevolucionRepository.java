package finditunsa.repositorios;

import finditunsa.modelos.*;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * RESPONSABLE: INTEGRANTE 3
 * MODULO: Repositorio de Devoluciones
 * DESCRIPCION: Gestiona las operaciones de base de datos para la tabla 'devoluciones'.
 *              Implementa transacciones con PreparedStatement y mapeo relacional a objetos.
 */
public class DevolucionRepository {
    private final ReporteRepository reporteRepository;
    private final UsuarioRepository usuarioRepository;

    public DevolucionRepository(ReporteRepository reporteRepository, UsuarioRepository usuarioRepository) {
        this.reporteRepository = reporteRepository;
        this.usuarioRepository = usuarioRepository;
    }

    /**
     * Registra una nueva solicitud de devolución en la base de datos.
     * Usa 'RETURNING id' para recuperar el ID autogenerado por PostgreSQL.
     */
    public Devolucion guardar(Devolucion d) {
        String sql = "INSERT INTO devoluciones (id_reporte_perdido, id_reporte_encontrado, id_solicitante, estado, observaciones) VALUES (?,?,?,?,?) RETURNING id";

        try (Connection conn = ConexionBD.getConexion();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, d.getReportePerdido().getId());
            pstmt.setInt(2, d.getReporteEncontrado().getId());
            pstmt.setInt(3, d.getSolicitante().getId());
            pstmt.setString(4, d.getEstado().name());
            pstmt.setString(5, d.getObservaciones());

            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                d.setId(rs.getInt("id")); // Actualizamos el objeto Java con el ID de la BD
            }
            return d;
        } catch (SQLException e) {
            throw new RuntimeException("Error al registrar devolución en BD: " + e.getMessage());
        }
    }

    /**
     * Actualiza el estado de una devolución (Flujo de 4 pasos).
     * Si el estado cambia a ENTREGADA, también registra la fecha exacta de la entrega.
     */
    public void actualizarEstado(int id, EstadoDevolucion estado) {
        String sql = "UPDATE devoluciones SET estado = ? WHERE id = ?";
        
        // Lógica de negocio: Al entregar, se sella la fecha automáticamente usando CURRENT_TIMESTAMP
        if (estado == EstadoDevolucion.ENTREGADA) {
            sql = "UPDATE devoluciones SET estado = ?, fecha_entrega = CURRENT_TIMESTAMP WHERE id = ?";
        }

        try (Connection conn = ConexionBD.getConexion();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, estado.name());
            pstmt.setInt(2, id);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Error al actualizar estado devolución: " + e.getMessage());
        }
    }

    public Optional<Devolucion> buscarPorId(int id) {
        String sql = "SELECT * FROM devoluciones WHERE id = ?";
        try (Connection conn = ConexionBD.getConexion();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) return Optional.of(mapearDevolucion(rs));
        } catch (SQLException e) {}
        return Optional.empty();
    }

    public List<Devolucion> listarTodas() {
        List<Devolucion> lista = new ArrayList<>();
        // Ordenamos descendentemente para que las solicitudes más nuevas salgan primero en la interfaz
        String sql = "SELECT * FROM devoluciones ORDER BY fecha_solicitud DESC";
        try (Connection conn = ConexionBD.getConexion();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) lista.add(mapearDevolucion(rs));
        } catch (SQLException e) {}
        return lista;
    }

    public List<Devolucion> listarPorSolicitante(int idUsuario) {
        List<Devolucion> lista = new ArrayList<>();
        String sql = "SELECT * FROM devoluciones WHERE id_solicitante = ? ORDER BY fecha_solicitud DESC";
        try (Connection conn = ConexionBD.getConexion();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, idUsuario);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) lista.add(mapearDevolucion(rs));
        } catch (SQLException e) {}
        return lista;
    }

    /**
     * Convierte una fila del ResultSet (BD) a un objeto Java.
     * Hidrata los objetos relacionados (Reportes y Usuario) buscándolos por su ID.
     */
    private Devolucion mapearDevolucion(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        int idPerdido = rs.getInt("id_reporte_perdido");
        int idEncontrado = rs.getInt("id_reporte_encontrado");
        int idSolicitante = rs.getInt("id_solicitante");
        String estadoStr = rs.getString("estado");
        String obs = rs.getString("observaciones");

        // Búsqueda de las entidades relacionadas
        ReportePerdido perdido = (ReportePerdido) reporteRepository.buscarPorId(idPerdido).orElse(null);
        ReporteEncontrado encontrado = (ReporteEncontrado) reporteRepository.buscarPorId(idEncontrado).orElse(null);
        Usuario solicitante = usuarioRepository.buscarPorId(idSolicitante).orElse(null);

        // Si falta alguna referencia, se retorna null para evitar errores en la interfaz (NullPointerException)
        if (perdido == null || encontrado == null || solicitante == null) {
            return null; 
        }

        Devolucion d = new Devolucion(id, perdido, encontrado, solicitante, obs);
        d.setEstado(EstadoDevolucion.valueOf(estadoStr));

        // Manejo de fecha opcional: solo se asigna si la BD no devuelve null
        Timestamp fechaEntrega = rs.getTimestamp("fecha_entrega");
        if (fechaEntrega != null) {
            d.setFechaEntrega(fechaEntrega.toLocalDateTime());
        }
        return d;
    }
}
