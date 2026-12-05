package finditunsa.servicios;

import finditunsa.archivos.GestorArchivosTexto;
import finditunsa.modelos.*;
import finditunsa.repositorios.ReporteRepository;
import java.util.List;
import java.util.Optional;

 //RESPONSABLE: INTEGRANTE 2
 //MODULO: Integración de ReporteService con BD y Sprint 3
 //DESCRIPCION: Capa de servicio que conecta la interfaz gráfica con el repositorio de la base de datos, manteniendo el registro local en texto.

public class ReporteService {
    private final ReporteRepository reporteRepository;

    public ReporteService(ReporteRepository repo) {
        this.reporteRepository = repo;
    }

    public ReportePerdido registrarReportePerdido(Usuario usuario, Objeto objeto) {
        ReportePerdido r = (ReportePerdido) reporteRepository.guardar(usuario, objeto, "PERDIDO");
        
        // CONSERVACIÓN DEL SPRINT 3: Escribe en el archivo historial.txt local
        GestorArchivosTexto.registrarActividad("BD: Registro PERDIDO: " + objeto.getNombre());
        
        return r;
    }

    public ReporteEncontrado registrarReporteEncontrado(Usuario usuario, Objeto objeto) {
        ReporteEncontrado r = (ReporteEncontrado) reporteRepository.guardar(usuario, objeto, "ENCONTRADO");
        
        // CONSERVACIÓN DEL SPRINT 3: Escribe en el archivo historial.txt local
        GestorArchivosTexto.registrarActividad("BD: Registro ENCONTRADO: " + objeto.getNombre());
        
        return r;
    }

    public List<Reporte> listarReportes() { 
        return reporteRepository.listarTodos(); 
    }
    
    public List<ReportePerdido> listarPerdidos() {
        return reporteRepository.listarTodos().stream()
                .filter(r -> r instanceof ReportePerdido).map(r -> (ReportePerdido) r).toList();
    }
    
    public List<ReporteEncontrado> listarEncontrados() {
        return reporteRepository.listarTodos().stream()
                .filter(r -> r instanceof ReporteEncontrado).map(r -> (ReporteEncontrado) r).toList();
    }

    public Optional<Reporte> buscarPorId(int id) { 
        return reporteRepository.buscarPorId(id); 
    }

    public Reporte actualizarEstado(int id, EstadoReporte estado) {
        reporteRepository.actualizarEstado(id, estado);
        
        // CONSERVACIÓN DEL SPRINT 3: Deja rastro del cambio de estado
        GestorArchivosTexto.registrarActividad("BD: Estado actualizado reporte #" + id + " a " + estado);
        
        return buscarPorId(id).get();
    }

    public List<Reporte> listarPorUsuario(Usuario usuario) {
        return reporteRepository.listarTodos().stream()
                .filter(r -> r.getUsuario().getId() == usuario.getId()).toList();
    }
}
