package finditunsa.servicios;

import finditunsa.archivos.GestorArchivosBinarios;
import finditunsa.archivos.GestorArchivosTexto;
import finditunsa.modelos.*;
import finditunsa.repositorios.DevolucionRepository;
import java.util.List;
import java.util.Optional;

/**
 * RESPONSABLE: INTEGRANTE 3
 * MODULO: Servicios de Devoluciones
 * DESCRIPCION: Gestiona el flujo de las devoluciones (Solicitar -> Verificar -> Autorizar -> Entregar).
 *              Aplica persistencia dual: Base de Datos (Sprint 4) y Archivos de respaldo (Sprint 3).
 */
public class DevolucionService {
    private final ReporteService reporteService;
    private final DevolucionRepository devolucionRepository;

    // Inyección de dependencias por constructor
    public DevolucionService(ReporteService reporteService, DevolucionRepository repo) {
        this.reporteService = reporteService;
        this.devolucionRepository = repo;
    }

    public Devolucion solicitar(int idPerdido, int idEncontrado, Usuario solicitante, String obs) {
        // Validación: Buscamos ambos reportes en la base de datos
        Optional<Reporte> optPerdido = reporteService.buscarPorId(idPerdido);
        Optional<Reporte> optEncontrado = reporteService.buscarPorId(idEncontrado);

        // Sin funciones flecha: validación tradicional
        if (!optPerdido.isPresent() || !optEncontrado.isPresent()) {
            throw new IllegalArgumentException("Uno o ambos IDs de reporte no existen.");
        }

        Reporte p = optPerdido.get();
        Reporte e = optEncontrado.get();

        // Verificamos que el tipo de reporte coincida con lo solicitado (Polimorfismo)
        if (!(p instanceof ReportePerdido) || !(e instanceof ReporteEncontrado)) {
            throw new IllegalArgumentException("Los IDs no corresponden al tipo de reporte correcto (Perdido/Encontrado).");
        }

        // 1. Guarda en la Base de Datos (Sprint 4)
        Devolucion dev = new Devolucion(0, (ReportePerdido) p, (ReporteEncontrado) e, solicitante, obs);
        dev = devolucionRepository.guardar(dev);

        // 2. Mantiene el registro en el archivo de texto de auditoría (Sprint 3)
        GestorArchivosTexto.registrarActividad("Solicitud de devolución registrada en BD ID: " + dev.getId());

        return dev;
    }

    public void verificar(int id) {
        devolucionRepository.actualizarEstado(id, EstadoDevolucion.VERIFICADA);
        GestorArchivosTexto.registrarActividad("Devolución ID: " + id + " VERIFICADA");
    }

    public void autorizar(int id) {
        devolucionRepository.actualizarEstado(id, EstadoDevolucion.AUTORIZADA);
        GestorArchivosTexto.registrarActividad("Devolución ID: " + id + " AUTORIZADA");
    }

    public void entregar(int id) {
        // 1. Actualiza el estado en la Base de Datos (Sprint 4)
        devolucionRepository.actualizarEstado(id, EstadoDevolucion.ENTREGADA);
        
        Optional<Devolucion> optDevolucion = devolucionRepository.buscarPorId(id);
        if (!optDevolucion.isPresent()) {
            throw new IllegalArgumentException("No se encontró la devolución con ID: " + id);
        }
        
        Devolucion d = optDevolucion.get();
        
        // Al entregar el objeto, actualizamos el estado de AMBOS reportes a DEVUELTO
        reporteService.actualizarEstado(d.getReportePerdido().getId(), EstadoReporte.DEVUELTO);
        reporteService.actualizarEstado(d.getReporteEncontrado().getId(), EstadoReporte.DEVUELTO);

        // 2. Mantiene los archivos de respaldo del Sprint 3
        GestorArchivosTexto.registrarActividad("Devolución ENTREGADA ID: " + id);

        // Actualiza el archivo binario con las nuevas estadísticas del sistema
        GestorArchivosBinarios.guardarEstadisticas(
                0, // Contador de usuarios (se puede ajustar)
                reporteService.listarReportes().size(),
                devolucionRepository.listarTodas().size()
        );
    }

    public List<Devolucion> listarTodas() { 
        return devolucionRepository.listarTodas(); 
    }
    
    public List<Devolucion> listarPorSolicitante(Usuario u) { 
        return devolucionRepository.listarPorSolicitante(u.getId()); 
    }
}
