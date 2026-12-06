package finditunsa.repositorios;

import finditunsa.modelos.Rol;
import finditunsa.modelos.Usuario;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * PROYECTO: FindIt UNSA
 * RESPONSABLE: INTEGRANTE 1
 * MODULO: Migración de usuarios a Supabase
 */
public class UsuarioRepository {

    public Usuario guardar(Usuario usuario) {
        // No se envía "activo": la BD lo deja en true por defecto
        String sql = "INSERT INTO usuarios (nombre, correo, contrasena, rol) VALUES (?, ?, ?, ?) RETURNING id";
        try (Connection conn = ConexionBD.getConexion();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, usuario.getNombre());
            pstmt.setString(2, usuario.getCorreo().trim().toLowerCase());
            pstmt.setString(3, usuario.getContrasena());
            pstmt.setString(4, usuario.getRol().name());

            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                usuario.setId(rs.getInt("id"));
            }
            return usuario;
        } catch (SQLException e) {
            throw new IllegalArgumentException("Error al registrar en BD: " + e.getMessage());
        }
    }

    public Optional<Usuario> buscarPorCorreo(String correo) {
        String sql = "SELECT * FROM usuarios WHERE correo = ?";
        try (Connection conn = ConexionBD.getConexion();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, correo.trim().toLowerCase());
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) return Optional.of(mapearUsuario(rs));
            return Optional.empty();
        } catch (SQLException e) {
            return Optional.empty();
        }
    }

    public Optional<Usuario> buscarPorId(int id) {
        String sql = "SELECT * FROM usuarios WHERE id = ?";
        try (Connection conn = ConexionBD.getConexion();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) return Optional.of(mapearUsuario(rs));
            return Optional.empty();
        } catch (SQLException e) {
            return Optional.empty();
        }
    }

    public List<Usuario> listar() {
        List<Usuario> lista = new ArrayList<>();
        String sql = "SELECT * FROM usuarios ORDER BY id";
        try (Connection conn = ConexionBD.getConexion();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) lista.add(mapearUsuario(rs));
        } catch (SQLException e) {
            System.err.println("Error al listar: " + e.getMessage());
        }
        return lista;
    }

    public void actualizar(Usuario u) {
        String sql = "UPDATE usuarios SET nombre=?, correo=?, contrasena=? WHERE id=?";
        try (Connection conn = ConexionBD.getConexion();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, u.getNombre());
            pstmt.setString(2, u.getCorreo());
            pstmt.setString(3, u.getContrasena());
            pstmt.setInt(4, u.getId());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Error al actualizar: " + e.getMessage());
        }
    }

    // Convierte una fila de la tabla usuarios en un objeto Usuario
    private Usuario mapearUsuario(ResultSet rs) throws SQLException {
        Usuario u = new Usuario();
        u.setId(rs.getInt("id"));
        u.setNombre(rs.getString("nombre"));
        u.setCorreo(rs.getString("correo"));
        u.setContrasena(rs.getString("contrasena"));
        u.setRol(Rol.valueOf(rs.getString("rol")));
        //se lee el estado de la cuenta desde la columna "activo"
        u.setActivo(rs.getBoolean("activo"));
        return u;
    }
}
