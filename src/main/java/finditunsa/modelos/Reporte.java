package finditunsa.modelos;

import java.io.Serializable;
import java.time.LocalDateTime;

//RESPONSABLE: INTEGRANTE 2
//MODULO: Gestión de Objetos y Reportes
//DESCRIPCION: Clase base abstracta que representa un reporte en el sistema.Define la estructura común para los objetos perdidos y encontrados, vinculando al usuario, el objeto físico y el área universitaria.

public abstract class Reporte implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private int id;
    private Usuario usuario;
    private Objeto objeto;
    private Area area; //Nueva relación para categorizar por facultad/área
    private LocalDateTime fechaRegistro;
    private EstadoReporte estado;

    // Constructor vacío (útil para frameworks o instanciación por defecto)
    public Reporte() {
        this.fechaRegistro = LocalDateTime.now();
        this.estado = EstadoReporte.REGISTRADO;
    }

    // Constructor con parámetros para la reconstrucción desde la Base de Datos
    public Reporte(int id, Usuario usuario, Objeto objeto, Area area, LocalDateTime fechaRegistro, EstadoReporte estado) {
        this.id = id;
        this.usuario = usuario;
        this.objeto = objeto;
        this.area = area;
        // Validaciones para asegurar que los datos no se queden nulos
        this.fechaRegistro = fechaRegistro != null ? fechaRegistro : LocalDateTime.now();
        this.estado = estado != null ? estado : EstadoReporte.REGISTRADO;
    }

    // Método abstracto que obliga a los hijos (Perdido/Encontrado) a definirse
    public abstract String getTipoReporte();

    // Método de utilidad para armar cadenas cortas usadas en tablas de la interfaz o logs
    public String getDescripcionCorta() {
        return getTipoReporte() + " #" + id + " - " + (objeto != null ? objeto.getNombre() : "Sin objeto");
    }

    // --- GETTERS Y SETTERS ---
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    
    public Usuario getUsuario() { return usuario; }
    public void setUsuario(Usuario usuario) { this.usuario = usuario; }
    
    public Objeto getObjeto() { return objeto; }
    public void setObjeto(Objeto objeto) { this.objeto = objeto; }
    
    public Area getArea() { return area; }
    public void setArea(Area area) { this.area = area; }
    
    public LocalDateTime getFechaRegistro() { return fechaRegistro; }
    public void setFechaRegistro(LocalDateTime fechaRegistro) { this.fechaRegistro = fechaRegistro; }
    
    public EstadoReporte getEstado() { return estado; }
    public void setEstado(EstadoReporte estado) { this.estado = estado; }

    // Sobrescritura para impresión rápida en consola o depuración
    @Override
    public String toString() {
        return getDescripcionCorta() + " | Estado: " + estado;
    }
}
