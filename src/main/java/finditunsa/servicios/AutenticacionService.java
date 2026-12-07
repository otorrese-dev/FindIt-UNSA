package finditunsa.servicios;

import finditunsa.modelos.Rol;
import finditunsa.modelos.Usuario;
import finditunsa.repositorios.UsuarioRepository;
import finditunsa.utilidades.Validador;
import java.util.Optional;

/**
 * RESPONSABLE: INTEGRANTE 1
 * MODULO: Servicios de Autenticación
 * DESCRIPCION: Gestiona el registro, inicio y cierre de sesión, además de la actualización 
 *              de perfiles. Se conecta a la base de datos en Supabase mediante el repositorio.
 */
public class AutenticacionService {
    private final UsuarioRepository usuarioRepository;
    private Usuario usuarioActual;

    public AutenticacionService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    public Usuario registrarUsuario(String nombre, String correo, String contrasena, Rol rol) {
        // Validaciones de formato (Longitud, correo válido, etc.)
        Validador.validarTextoNoVacio(nombre, "nombre");
        Validador.validarCorreo(correo);
        Validador.validarContrasena(contrasena);

        // Creamos el objeto y lo enviamos al repositorio (que lo guardará en PostgreSQL)
        Usuario usuario = new Usuario(0, nombre.trim(), correo.trim(), contrasena, rol);
        return usuarioRepository.guardar(usuario);
    }

    public Usuario iniciarSesion(String correo, String contrasena) {
        Validador.validarCorreo(correo);
        
        // Buscamos al usuario por correo en la Base de Datos
        Optional<Usuario> optUsuario = usuarioRepository.buscarPorCorreo(correo);
        
        // Sin funciones flecha: validación tradicional
        if (!optUsuario.isPresent()) {
            throw new IllegalArgumentException("Credenciales inválidas.");
        }
        
        Usuario usuario = optUsuario.get();

        // Verificamos que la contraseña coincida
        if (!usuario.getContrasena().equals(contrasena)) {
            throw new IllegalArgumentException("Credenciales inválidas.");
        }
        
        // Guardamos al usuario en la sesión actual
        usuarioActual = usuario;
        return usuario;
    }

    public void actualizarPerfil(String nuevoNombre, String nuevoCorreo, String nuevaContrasena) {
        Usuario u = getUsuarioActual();
        u.setNombre(nuevoNombre);
        u.setCorreo(nuevoCorreo);
        
        // Solo actualizamos la contraseña si el usuario escribió una nueva
        if (!nuevaContrasena.isEmpty()) {
            u.setContrasena(nuevaContrasena);
        }
        
        // Actualizamos los cambios en la Base de Datos
        usuarioRepository.actualizar(u);
    }

    public void cerrarSesion() { 
        usuarioActual = null; 
    }
    
    public Usuario getUsuarioActual() { 
        return usuarioActual; 
    }
    
    public boolean estaAutenticado() { 
        return usuarioActual != null; 
    }
    
    public boolean esAdministrador() { 
        return usuarioActual != null && usuarioActual.esAdministrador(); 
    }
}
