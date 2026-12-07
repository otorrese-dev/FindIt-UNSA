package finditunsa.modelos;

import java.io.Serializable;

import java.time.LocalDateTime;

public class Devolucion implements Serializable {
    private static final long serialVersionUID = 1L;
    private int id;
    private ReportePerdido reportePerdido;
    private ReporteEncontrado reporteEncontrado;
    private Usuario solicitante;
    private EstadoDevolucion estado;
    private String observaciones;
    private LocalDateTime fechaSolicitud;
    private LocalDateTime fechaEntrega;

    public Devolucion(int id, ReportePerdido reportePerdido, ReporteEncontrado reporteEncontrado,
                      Usuario solicitante, String observaciones) {
        this.id = id;
        this.reportePerdido = reportePerdido;
        this.reporteEncontrado = reporteEncontrado;
        this.solicitante = solicitante;
        this.observaciones = observaciones != null ? observaciones : "";
        this.estado = EstadoDevolucion.SOLICITADA;
        this.fechaSolicitud = LocalDateTime.now();
    }

    public int getId() { return id; }
    public ReportePerdido getReportePerdido() { return reportePerdido; }
    public ReporteEncontrado getReporteEncontrado() { return reporteEncontrado; }
    public Usuario getSolicitante() { return solicitante; }
    public EstadoDevolucion getEstado() { return estado; }
    public void setEstado(EstadoDevolucion estado) { this.estado = estado; }
    public String getObservaciones() { return observaciones; }
    public LocalDateTime getFechaSolicitud() { return fechaSolicitud; }
    public LocalDateTime getFechaEntrega() { return fechaEntrega; }
    public void setFechaEntrega(LocalDateTime fechaEntrega) { this.fechaEntrega = fechaEntrega; }
    public void setId(int id) {
        this.id = id;
    }
}
