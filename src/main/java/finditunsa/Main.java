package finditunsa;

import finditunsa.archivos.GestorArchivosBinarios;
import finditunsa.archivos.GestorArchivosTexto;
import finditunsa.interfaz.LoginFrame;
import finditunsa.repositorios.*;
import finditunsa.servicios.*;
import javax.swing.*;

public class Main {
    public static void main(String[] args) {

        try {
            ConexionBD.getConexion().close();
            System.out.println("Conexión exitosa a Supabase");
        } catch (Exception e) {
            System.err.println("Error de conexión: " + e.getMessage());
        }

        // Lectura de archivos del Sprint 3 al iniciar
        GestorArchivosBinarios.leerEstadisticas();
        GestorArchivosTexto.leerHistorial();

        // 1. Repositorios
        UsuarioRepository usuarioRepo = new UsuarioRepository();
        ReporteRepository reporteRepo = new ReporteRepository();
        DevolucionRepository devolucionRepo = new DevolucionRepository(reporteRepo, usuarioRepo);
        CoincidenciaRepository coincidenciaRepo = new CoincidenciaRepository(reporteRepo);

        // 2. Servicios
        AutenticacionService autenticacion = new AutenticacionService(usuarioRepo);
        ReporteService reporteService = new ReporteService(reporteRepo);
        BusquedaService busquedaService = new BusquedaService(reporteService);
        CoincidenciaService coincidenciaService = new CoincidenciaService(reporteService, coincidenciaRepo);
        DevolucionService devolucionService = new DevolucionService(reporteService, devolucionRepo);

        // 3. Iniciar Interfaz
        LoginFrame login = new LoginFrame(
                autenticacion, reporteService, busquedaService,
                coincidenciaService, devolucionService, usuarioRepo
        );
        login.setVisible(true);
    }
}
