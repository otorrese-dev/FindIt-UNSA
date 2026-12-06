package finditunsa.servicios;

import finditunsa.archivos.GestorArchivosTexto;
import finditunsa.modelos.*;
import finditunsa.repositorios.ReporteRepository;
import java.util.List;
import java.util.Optional;

//RESPONSABLE: INTEGRANTE 2
//MODULO: Migración de Objetos y Reportes
//DESCRIPCION: Repositorio encargado de las operaciones CRUD en Supabase para las tablas objetos y reportes utilizando JDBC.

public class ReporteService {
    private final ReporteRepository reporteRepository;

    public ReporteService(ReporteRepository repo) {
        this.reporteRepository = repo;
    }

    public ReportePerdido registrarReportePerdido(Usuario usuario, Objeto objeto) {
        // 1. Guarda en la Base de Datos (Sprint 4)
        ReportePerdido r = (ReportePerdido) reporteRepository.guardar(usuario, objeto, "PERDIDO");
        
        // 2. Mantiene el registro en el historial de Texto (Sprint 3)
        GestorArchivosTexto.registrarActividad("BD: Registro PERDIDO: " + objeto.getNombre());
        
        return r;
    }

    public ReporteEncontrado registrarReporteEncontrado(Usuario usuario, Objeto objeto) {
        // 1. Guarda en la Base de Datos (Sprint 4)
        ReporteEncontrado r = (ReporteEncontrado) reporteRepository.guardar(usuario, objeto, "ENCONTRADO");
        
        // 2. Mantiene el registro en el historial de Texto (Sprint 3)
        GestorArchivosTexto.registrarActividad("BD: Registro ENCONTRADO: " + objeto.getNombre());
        
        return r;
    }

    public List<Reporte> listarReportes() { 
        return reporteRepository.listarTodos(); 
    }
    
    public List<ReportePerdido> listarPerdidos() {
        return reporteRepository.listarTodos().stream()
                .filter(r -> r instanceof ReportePerdido)
                .map(r -> (ReportePerdido) r).toList();
    }
    
    public List<ReporteEncontrado> listarEncontrados() {
        return reporteRepository.listarTodos().stream()
                .filter(r -> r instanceof ReporteEncontrado)
                .map(r -> (ReporteEncontrado) r).toList();
    }

    public Optional<Reporte> buscarPorId(int id) { 
        return reporteRepository.buscarPorId(id); 
    }

    public Reporte actualizarEstado(int id, EstadoReporte estado) {
        // 1. Actualiza en BD (Sprint 4)
        reporteRepository.actualizarEstado(id, estado);
        
        // 2. Deja constancia en el archivo de texto (Sprint 3)
        GestorArchivosTexto.registrarActividad("BD: Estado actualizado reporte #" + id + " a " + estado);
        
        return buscarPorId(id).get();
    }

    public List<Reporte> listarPorUsuario(Usuario usuario) {
        return reporteRepository.listarTodos().stream()
                .filter(r -> r.getUsuario().getId() == usuario.getId()).toList();
    }
}
