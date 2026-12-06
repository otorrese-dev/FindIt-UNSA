package finditunsa.modelos;

/**
 * PROYECTO: FindIt UNSA
 * RESPONSABLE: INTEGRANTE 1
 * MODULO: Modelo de Áreas Universitarias
 */
public class Area {
    private int id;
    private String nombre;
    private boolean activo;

    public Area(int id, String nombre, boolean activo) {
        this.id = id;
        this.nombre = nombre;
        this.activo = activo;
    }

    public int getId() { return id; }
    public String getNombre() { return nombre; }
    public boolean isActivo() { return activo; }

    // Necesario para que los JComboBox muestren el nombre del área
    @Override
    public String toString() { return nombre; }
}
