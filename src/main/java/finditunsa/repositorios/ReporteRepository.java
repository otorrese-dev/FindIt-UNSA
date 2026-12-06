package finditunsa.repositorios;

import finditunsa.modelos.*;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

//RESPONSABLE: INTEGRANTE 2
//MODULO: Migración de Objetos y Reportes
//DESCRIPCION: Repositorio encargado de las operaciones CRUD en Supabase para las tablas objetos y reportes utilizando JDBC.

public class ReporteRepository {

    /**
     * Registra un objeto y un reporte en la base de datos usando Transacciones.
     * Si falla la inserción del reporte, se hace ROLLBACK para no dejar el objeto huérfano.
     */
    public Reporte guardar(Usuario usuario, Objeto objeto, String tipo) {
        String sqlObj = "INSERT INTO objetos (nombre, descripcion, categoria, ubicacion, fecha_evento, caracteristicas) VALUES (?,?,?,?,?,?) RETURNING id";
        String sqlRep = "INSERT INTO reportes (id_usuario, id_objeto, tipo, estado) VALUES (?,?,?,?) RETURNING id";

        // Try-with-resources para cerrar la conexión automáticamente
        try (Connection conn = ConexionBD.getConexion()) {
            conn.setAutoCommit(false); // Iniciar Transacción
            int idObjeto, idReporte;

            // 1. Insertar el Objeto usando PreparedStatement (Evita Inyección SQL)
            try (PreparedStatement psObj = conn.prepareStatement(sqlObj)) {
                psObj.setString(1, objeto.getNombre());
                psObj.setString(2, objeto.getDescripcion());
                psObj.setString(3, objeto.getCategoria().name());
                psObj.setString(4, objeto.getUbicacion());
                psObj.setDate(5, Date.valueOf(objeto.getFechaEvento()));
                psObj.setString(6, objeto.getCaracteristicas());
                ResultSet rs = psObj.executeQuery();
                rs.next();
                idObjeto = rs.getInt("id");
            }

            // 2. Insertar el Reporte vinculado al Usuario y al Objeto
            try (PreparedStatement psRep = conn.prepareStatement(sqlRep)) {
                psRep.setInt(1, usuario.getId());
                psRep.setInt(2, idObjeto);
                psRep.setString(3, tipo);
                psRep.setString(4, EstadoReporte.REGISTRADO.name());
                ResultSet rs = psRep.executeQuery();
                rs.next();
                idReporte = rs.getInt("id");
            }

            conn.commit(); // Confirmar Transacción (todo salió bien)

            if (tipo.equals("PERDIDO")) {
                return new ReportePerdido(idReporte, usuario, objeto, LocalDateTime.now(), EstadoReporte.REGISTRADO);
            } else {
                return new ReporteEncontrado(idReporte, usuario, objeto, LocalDateTime.now(), EstadoReporte.REGISTRADO);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error en BD (Transacción fallida): " + e.getMessage());
        }
    }

    /**
     * Recupera todos los reportes haciendo un JOIN con las tablas de objetos y usuarios.
     */
    public List<Reporte> listarTodos() {
        List<Reporte> lista = new ArrayList<>();
        String sql = "SELECT r.*, o.nombre, o.descripcion, o.categoria, o.ubicacion, o.fecha_evento, o.caracteristicas, " +
                     "u.nombre as u_nombre, u.correo, u.rol " +
                     "FROM reportes r JOIN objetos o ON r.id_objeto = o.id JOIN usuarios u ON r.id_usuario = u.id ORDER BY r.id";
        
        try (Connection conn = ConexionBD.getConexion();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
             
            // Mapeo de cada fila SQL a un objeto Java (Polimorfismo)
            while (rs.next()) {
                lista.add(mapearReporte(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error listarTodos: " + e.getMessage());
        }
        return lista;
    }

    public Optional<Reporte> buscarPorId(int id) {
        String sql = "SELECT r.*, o.nombre, o.descripcion, o.categoria, o.ubicacion, o.fecha_evento, o.caracteristicas, " +
                     "u.nombre as u_nombre, u.correo, u.rol " +
                     "FROM reportes r JOIN objetos o ON r.id_objeto = o.id JOIN usuarios u ON r.id_usuario = u.id WHERE r.id = ?";
        try (Connection conn = ConexionBD.getConexion();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) return Optional.of(mapearReporte(rs));
        } catch (SQLException e) {}
        return Optional.empty();
    }

    public void actualizarEstado(int id, EstadoReporte estado) {
        String sql = "UPDATE reportes SET estado = ? WHERE id = ?";
        try (Connection conn = ConexionBD.getConexion();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, estado.name());
            pstmt.setInt(2, id);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Error actualizarEstado: " + e.getMessage());
        }
    }

    /**
     * Convierte un ResultSet de la BD en una instancia de ReportePerdido o ReporteEncontrado.
     */
    private Reporte mapearReporte(ResultSet rs) throws SQLException {
        Objeto o = new Objeto();
        o.setNombre(rs.getString("nombre"));
        o.setDescripcion(rs.getString("descripcion"));
        o.setCategoria(CategoriaObjeto.valueOf(rs.getString("categoria")));
        o.setUbicacion(rs.getString("ubicacion"));
        o.setFechaEvento(rs.getDate("fecha_evento").toLocalDate());
        o.setCaracteristicas(rs.getString("caracteristicas"));

        Usuario u = new Usuario();
        u.setId(rs.getInt("id_usuario"));
        u.setNombre(rs.getString("u_nombre"));
        u.setCorreo(rs.getString("correo"));
        u.setRol(Rol.valueOf(rs.getString("rol")));

        int idRep = rs.getInt("id");
        EstadoReporte estado = EstadoReporte.valueOf(rs.getString("estado"));
        LocalDateTime fecha = rs.getTimestamp("fecha_registro").toLocalDateTime();
        String tipo = rs.getString("tipo");

        if (tipo.equals("PERDIDO")) return new ReportePerdido(idRep, u, o, fecha, estado);
        else return new ReporteEncontrado(idRep, u, o, fecha, estado);
    }
}
