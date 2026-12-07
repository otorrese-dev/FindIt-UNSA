package finditunsa.servicios;

import finditunsa.archivos.GestorArchivosTexto;
import finditunsa.modelos.*;
import finditunsa.repositorios.ReporteRepository;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * RESPONSABLE: INTEGRANTE 2
 * MODULO: Servicios de Reportes
 * DESCRIPCION: Capa de negocio intermedia entre la interfaz gráfica y el repositorio. 
 *              Aplica el principio de responsabilidad única: la UI no sabe de SQL, 
 *              y el repositorio no sabe de reglas de negocio ni de logs.
 */
public class ReporteService {
    
    // Dependencia inyectada (Composición)
    private final ReporteRepository reporteRepository;

    public ReporteService(ReporteRepository repo) {
        this.reporteRepository = repo;
    }

    public ReportePerdido registrarReportePerdido(Usuario usuario, Objeto objeto, int idArea) {
        // 1. Llama al repositorio para guardar en la base de datos en la nube
        ReportePerdido r = (ReportePerdido) reporteRepository.guardar(usuario, objeto, "PERDIDO", idArea);
        
        // 2. Mantiene la lógica de auditoría en archivos de texto local (Sprint 3)
        GestorArchivosTexto.registrarActividad("BD: Registro PERDIDO: " + objeto.getNombre());
        
        return r;
    }

    public ReporteEncontrado registrarReporteEncontrado(Usuario usuario, Objeto objeto, int idArea) {
        ReporteEncontrado r = (ReporteEncontrado) reporteRepository.guardar(usuario, objeto, "ENCONTRADO", idArea);
        GestorArchivosTexto.registrarActividad("BD: Registro ENCONTRADO: " + objeto.getNombre());
        return r;
    }

    public List<Reporte> listarReportes() { 
        return reporteRepository.listarTodos(); 
    }

    /**
     * Filtra la lista completa para obtener solo los objetos perdidos.
     * Utiliza un bucle for tradicional y el operador instanceof (Polimorfismo).
     */
    public List<ReportePerdido> listarPerdidos() {
        List<ReportePerdido> perdidos = new ArrayList<>();
        List<Reporte> todos = reporteRepository.listarTodos();
        
        for (Reporte r : todos) {
            if (r instanceof ReportePerdido) {
                perdidos.add((ReportePerdido) r);
            }
        }
        return perdidos;
    }

    /**
     * Filtra la lista completa para obtener solo los objetos encontrados.
     */
    public List<ReporteEncontrado> listarEncontrados() {
        List<ReporteEncontrado> encontrados = new ArrayList<>();
        List<Reporte> todos = reporteRepository.listarTodos();
        
        for (Reporte r : todos) {
            if (r instanceof ReporteEncontrado) {
                encontrados.add((ReporteEncontrado) r);
            }
        }
        return encontrados;
    }

    public Optional<Reporte> buscarPorId(int id) { 
        return reporteRepository.buscarPorId(id); 
    }

    public Reporte actualizarEstado(int id, EstadoReporte estado) {
        reporteRepository.actualizarEstado(id, estado);
        GestorArchivosTexto.registrarActividad("BD: Estado actualizado reporte #" + id + " a " + estado);
        return buscarPorId(id).get();
    }

    /**
     * Filtra la lista completa para obtener solo los reportes del usuario logueado.
     */
    public List<Reporte> listarPorUsuario(Usuario usuario) {
        List<Reporte> filtrados = new ArrayList<>();
        List<Reporte> todos = reporteRepository.listarTodos();
        
        for (Reporte r : todos) {
            if (r.getUsuario().getId() == usuario.getId()) {
                filtrados.add(r);
            }
        }
        return filtrados;
    }
}
