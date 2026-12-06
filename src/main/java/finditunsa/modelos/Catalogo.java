package finditunsa.modelos;

/**
 * PROYECTO: FindIt UNSA
 * RESPONSABLE: INTEGRANTE 1
 * MODULO: Modelo de Catálogos (Color, Marca, Lugar, Categoría)
 */
public class Catalogo {
    private int id;
    private String tipo;     // COLOR, MARCA, LUGAR o CATEGORIA
    private String nombre;
    private boolean activo;

    public Catalogo(int id, String tipo, String nombre, boolean activo) {
        this.id = id;
        this.tipo = tipo;
        this.nombre = nombre;
        this.activo = activo;
    }

    public int getId() { return id; }
    public String getTipo() { return tipo; }
    public String getNombre() { return nombre; }
    public boolean isActivo() { return activo; }

    // Necesario para que los JComboBox muestren el nombre del valor
    @Override
    public String toString() { return nombre; }
}
