package finditunsa.repositorios;

import finditunsa.modelos.*;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * RESPONSABLE: INTEGRANTE 2
 * MODULO: Migración de Reportes y Objetos a Supabase
 * DESCRIPCION: Repositorio encargado de la persistencia en PostgreSQL (Supabase). 
 *              Aplica el patrón DAO (Data Access Object) para aislar las consultas SQL
 *              del resto de la aplicación, utilizando JDBC y transacciones.
 */
public class ReporteRepository {

    /**
     * Guarda un objeto y su respectivo reporte en la base de datos.
     * Aplica el concepto de TRANSACCIÓN: si la inserción del reporte falla,
     * la inserción del objeto se deshace (rollback) para no dejar "datos huérfanos".
     */
    public Reporte guardar(Usuario usuario, Objeto objeto, String tipo, int idArea) {
        // Sentencias preparadas para evitar Inyección SQL y mejorar el rendimiento.
        // RETURNING id nos permite recuperar el ID autogenerado por PostgreSQL.
        String sqlObj = "INSERT INTO objetos (nombre, descripcion, categoria, ubicacion, fecha_evento, caracteristicas, color, marca, color_custom, marca_custom, lugar_custom, foto_url) VALUES (?,?,?,?,?,?,?,?,?,?,?,?) RETURNING id";
        String sqlRep = "INSERT INTO reportes (id_usuario, id_objeto, tipo, estado, id_area) VALUES (?,?,?,?,?) RETURNING id";

        // Usamos try-with-resources para cerrar la conexión automáticamente al terminar
        try (Connection conn = ConexionBD.getConexion()) {
            conn.setAutoCommit(false); // Desactivamos el auto-guardado para iniciar la transacción
            int idObjeto, idReporte;

            // 1. Inserción del Objeto físico
            try (PreparedStatement psObj = conn.prepareStatement(sqlObj)) {
                psObj.setString(1, objeto.getNombre());
                psObj.setString(2, objeto.getDescripcion());
                psObj.setString(3, objeto.getCategoria().name()); // Guardamos el Enum como String
                psObj.setString(4, objeto.getUbicacion());
                psObj.setDate(5, Date.valueOf(objeto.getFechaEvento()));
                psObj.setString(6, objeto.getCaracteristicas());
                
                // Sprint 5: Catálogos y opciones personalizadas ("Otro")
                psObj.setString(7, objeto.getColor());
                psObj.setString(8, objeto.getMarca());
                psObj.setString(9, objeto.getColorCustom());
                psObj.setString(10, objeto.getMarcaCustom());
                psObj.setString(11, objeto.getLugarCustom());
                
                // Sprint 6: URL de la imagen alojada en Supabase Storage
                psObj.setString(12, objeto.getFotoUrl());

                ResultSet rs = psObj.executeQuery();
                rs.next();
                idObjeto = rs.getInt("id"); // Recuperamos el ID generado
            }

            // 2. Inserción del Reporte (vincula al usuario con el objeto recién creado)
            try (PreparedStatement psRep = conn.prepareStatement(sqlRep)) {
                psRep.setInt(1, usuario.getId());
                psRep.setInt(2, idObjeto);
                psRep.setString(3, tipo);
                psRep.setString(4, EstadoReporte.REGISTRADO.name());
                psRep.setInt(5, idArea);

                ResultSet rs = psRep.executeQuery();
                rs.next();
                idReporte = rs.getInt("id");
            }

            conn.commit(); // Si llegamos aquí sin errores, confirmamos todos los cambios en la BD

            // Retornamos la instancia de Java construida con los IDs reales de la BD
            Area area = new Area(idArea, "", true);

            if (tipo.equals("PERDIDO")) {
                return new ReportePerdido(idReporte, usuario, objeto, area, LocalDateTime.now(), EstadoReporte.REGISTRADO);
            } else {
                return new ReporteEncontrado(idReporte, usuario, objeto, area, LocalDateTime.now(), EstadoReporte.REGISTRADO);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error en BD (Transacción fallida): " + e.getMessage());
        }
    }

    public List<Reporte> listarTodos() {
        List<Reporte> lista = new ArrayList<>();
        // JOIN para traer datos de 3 tablas en una sola consulta (Reporte + Objeto + Usuario)
        String sql = "SELECT r.*, o.nombre, o.descripcion, o.categoria, o.ubicacion, o.fecha_evento, o.caracteristicas, " +
                "o.color, o.marca, o.color_custom, o.marca_custom, o.lugar_custom, o.foto_url, " +
                "u.nombre as u_nombre, u.correo, u.rol, a.nombre as area_nombre " +
                "FROM reportes r " +
                "JOIN objetos o ON r.id_objeto = o.id " +
                "JOIN usuarios u ON r.id_usuario = u.id " +
                "LEFT JOIN areas a ON r.id_area = a.id ORDER BY r.id";

        try (Connection conn = ConexionBD.getConexion();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                // Delega la conversión fila->objeto a un método privado (Patrón ORM manual)
                lista.add(mapearReporte(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error listarTodos: " + e.getMessage());
        }
        return lista;
    }

    public Optional<Reporte> buscarPorId(int id) {
        String sql = "SELECT r.*, o.nombre, o.descripcion, o.categoria, o.ubicacion, o.fecha_evento, o.caracteristicas, " +
                "o.color, o.marca, o.color_custom, o.marca_custom, o.lugar_custom, o.foto_url, " +
                "u.nombre as u_nombre, u.correo, u.rol, a.nombre as area_nombre " +
                "FROM reportes r " +
                "JOIN objetos o ON r.id_objeto = o.id " +
                "JOIN usuarios u ON r.id_usuario = u.id " +
                "LEFT JOIN areas a ON r.id_area = a.id WHERE r.id = ?";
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
     * Método auxiliar (Patrón Mapper).
     * Extrae los datos del ResultSet (Tabla de BD) y los inyecta en los objetos de Java.
     * Utiliza Polimorfismo para instanciar ReportePerdido o ReporteEncontrado según el tipo.
     */
    private Reporte mapearReporte(ResultSet rs) throws SQLException {
        Objeto o = new Objeto();
        o.setNombre(rs.getString("nombre"));
        o.setDescripcion(rs.getString("descripcion"));
        o.setCategoria(CategoriaObjeto.valueOf(rs.getString("categoria")));
        o.setUbicacion(rs.getString("ubicacion"));
        o.setFechaEvento(rs.getDate("fecha_evento").toLocalDate());
        o.setCaracteristicas(rs.getString("caracteristicas"));

        o.setColor(rs.getString("color"));
        o.setMarca(rs.getString("marca"));
        o.setColorCustom(rs.getString("color_custom"));
        o.setMarcaCustom(rs.getString("marca_custom"));
        o.setLugarCustom(rs.getString("lugar_custom"));
        o.setFotoUrl(rs.getString("foto_url"));

        Usuario u = new Usuario();
        u.setId(rs.getInt("id_usuario"));
        u.setNombre(rs.getString("u_nombre"));
        u.setCorreo(rs.getString("correo"));
        u.setRol(Rol.valueOf(rs.getString("rol")));

        Area a = null;
        int idArea = rs.getInt("id_area");
        if (idArea > 0) {
            a = new Area(idArea, rs.getString("area_nombre"), true);
        }

        int idRep = rs.getInt("id");
        EstadoReporte estado = EstadoReporte.valueOf(rs.getString("estado"));
        LocalDateTime fecha = rs.getTimestamp("fecha_registro").toLocalDateTime();
        String tipo = rs.getString("tipo");

        // Polimorfismo: Retornamos la subclase específica
        if (tipo.equals("PERDIDO")) {
            return new ReportePerdido(idRep, u, o, a, fecha, estado);
        } else {
            return new ReporteEncontrado(idRep, u, o, a, fecha, estado);
        }
    }
}
