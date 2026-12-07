package finditunsa.modelos;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * RESPONSABLE: INTEGRANTE 2
 * MODULO: Gestión de Objetos y Reportes
 * DESCRIPCION: Clase especializada que hereda de Reporte. Representa un objeto 
 *              hallado, diferenciándose del perdido mediante el polimorfismo.
 */
public class ReporteEncontrado extends Reporte implements Serializable {
    private static final long serialVersionUID = 1L;

    // Constructor vacío para instanciación por defecto
    public ReporteEncontrado() {
        super();
    }

    // Constructor que delega la inicialización a la clase base Reporte
    public ReporteEncontrado(int id, Usuario usuario, Objeto objeto, Area area, LocalDateTime fechaRegistro, EstadoReporte estado) {
        super(id, usuario, objeto, area, fechaRegistro, estado);
    }

    //Sobrescritura del método abstracto. Retorna el string "ENCONTRADO" que se usa para clasificar en la base de datos y UI.
    
    @Override
    public String getTipoReporte() {
        return "ENCONTRADO";
    }
}
