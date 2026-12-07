package finditunsa.servicios;

import finditunsa.archivos.GestorArchivosTexto;
import finditunsa.modelos.*;
import finditunsa.repositorios.CoincidenciaRepository;
import java.util.ArrayList;
import java.util.List;

/**
 * PROYECTO: FindIt UNSA
 * RESPONSABLE: INTEGRANTE 3
 * MODULO: Coincidencias con lógica ponderada (0-100)
 */
public class CoincidenciaService {
    // Solo se guardan las coincidencias de nivel "Media" hacia arriba
    private static final int PUNTAJE_MINIMO = 40;

    private final ReporteService reporteService;
    private final CoincidenciaRepository coincidenciaRepository;

    public CoincidenciaService(ReporteService reporteService, CoincidenciaRepository repo) {
        this.reporteService = reporteService;
        this.coincidenciaRepository = repo;
    }

    // Recalcula todas las coincidencias comparando cada reporte perdido con cada encontrado
    public List<Coincidencia> generarCoincidencias() {
        // Se borran las anteriores y el contador de ids vuelve a empezar en 1
        coincidenciaRepository.eliminarTodas();
        int secuenciaId = 1;
        List<Coincidencia> nuevas = new ArrayList<>();

        for (ReportePerdido p : reporteService.listarPerdidos()) {
            for (ReporteEncontrado e : reporteService.listarEncontrados()) {
                // Validación 1: se ignoran los reportes que ya fueron devueltos
                if (p.getEstado() == EstadoReporte.DEVUELTO || e.getEstado() == EstadoReporte.DEVUELTO) continue;
                // Validación 2: un usuario no puede coincidir con sus propios reportes
                if (p.getUsuario().getId() == e.getUsuario().getId()) continue;

                ResultadoCoincidencia resultado = evaluar(p, e);

                // Solo se guarda si el puntaje alcanza el mínimo
                if (resultado.puntaje >= PUNTAJE_MINIMO) {
                    Coincidencia c = new Coincidencia(secuenciaId++, p, e, resultado.puntaje, resultado.caracteristicas);
                    coincidenciaRepository.guardar(c);
                    nuevas.add(c);
                }
            }
        }

        GestorArchivosTexto.registrarActividad("Se recalcularon " + nuevas.size() + " coincidencias (Escala 0-100).");
        return nuevas;
    }

    public List<Coincidencia> listarCoincidencias() {
        return coincidenciaRepository.listarTodas();
    }

    /**
     * Calcula el porcentaje de compatibilidad (máximo 100 puntos):
     * categoría 40 + área 20 + sitio 15 + color 15 + marca 10.
     */
    private ResultadoCoincidencia evaluar(ReportePerdido perdido, ReporteEncontrado encontrado) {
        Objeto a = perdido.getObjeto();
        Objeto b = encontrado.getObjeto();
        int puntaje = 0;
        // Aquí se guarda el motivo de cada punto sumado, para mostrarlo en la interfaz
        List<String> caracteristicas = new ArrayList<>();

        // 1. Categoría (40 puntos): es el criterio más importante
        if (a.getCategoria() == b.getCategoria()) {
            puntaje += 40;
            caracteristicas.add("Misma categoría (+40)");
        }

        // 2. Área universitaria (20 puntos): se verifica que ambas áreas existan antes de comparar
        if (perdido.getArea() != null && encontrado.getArea() != null &&
                perdido.getArea().getId() == encontrado.getArea().getId()) {
            puntaje += 20;
            caracteristicas.add("Misma área universitaria (+20)");
        }

        // 3. Sitio específico (15 puntos): basta con que una ubicación contenga a la otra
        if (esValido(a.getUbicacion()) && esValido(b.getUbicacion()) &&
                a.getUbicacion().toLowerCase().contains(b.getUbicacion().toLowerCase())) {
            puntaje += 15;
            caracteristicas.add("Sitio específico similar (+15)");
        }

        // 4. Color (15 puntos): se compara sin distinguir mayúsculas
        if (esValido(a.getColor()) && esValido(b.getColor()) && a.getColor().equalsIgnoreCase(b.getColor())) {
            puntaje += 15;
            caracteristicas.add("Mismo color (+15)");
        }

        // 5. Marca (10 puntos)
        if (esValido(a.getMarca()) && esValido(b.getMarca()) && a.getMarca().equalsIgnoreCase(b.getMarca())) {
            puntaje += 10;
            caracteristicas.add("Misma marca (+10)");
        }

        return new ResultadoCoincidencia(puntaje, caracteristicas);
    }

    // Un valor sirve para comparar solo si no es nulo, no está vacío y no es "Otro"
    // (dos objetos con "Otro" no significan que tengan el mismo color o marca)
    private boolean esValido(String s) {
        return s != null && !s.trim().isEmpty() && !s.equalsIgnoreCase("Otro");
    }

    // Clase auxiliar para devolver el puntaje y sus motivos juntos
    private static class ResultadoCoincidencia {
        private final int puntaje;
        private final List<String> caracteristicas;

        private ResultadoCoincidencia(int puntaje, List<String> caracteristicas) {
            this.puntaje = puntaje;
            this.caracteristicas = caracteristicas;
        }
    }
}
