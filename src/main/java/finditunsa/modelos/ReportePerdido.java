package finditunsa.modelos;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * RESPONSABLE: INTEGRANTE 2
 * MODULO: Gestión de Objetos y Reportes
 * DESCRIPCION: Clase especializada que hereda de Reporte. Representa un objeto 
 *              extraviado y aplica polimorfismo al definir su tipo específico.
 */
public class ReportePerdido extends Reporte implements Serializable {
    private static final long serialVersionUID = 1L;

    // Constructor vacío necesario para frameworks de persistencia o serialización
    public ReportePerdido() {
        super();
    }

    // Constructor que hereda la estructura del padre (usuario, objeto, area, fecha, estado)
    public ReportePerdido(int id, Usuario usuario, Objeto objeto, Area area, LocalDateTime fechaRegistro, EstadoReporte estado) {
        super(id, usuario, objeto, area, fechaRegistro, estado);
    }

     //Sobrescritura del método abstracto. Permite que el sistema (y la base de datos) identifiquen este reporte unívocamente.
    
    @Override
    public String getTipoReporte() {
        return "PERDIDO";
    }
}
