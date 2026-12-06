package finditunsa.modelos;

import java.io.Serializable;
import java.time.LocalDate;

//RESPONSABLE: INTEGRANTE 2
//MODULO: Gestión de Objetos y Reportes
//DESCRIPCION: Representa las características físicas y multimedia de un objeto perdido o encontrado. Incluye atributos para catálogos dinámicos, opciones personalizadas ("Otro") y la referencia de la fotografía en la nube.

public class Objeto implements Serializable {
    private static final long serialVersionUID = 1L;

    private String nombre;
    private String descripcion;
    private CategoriaObjeto categoria;
    private String color;
    private String marca;
    private String ubicacion;
    private LocalDate fechaEvento;
    private String caracteristicas;

    //Campos personalizados (Lógica "Otro")
    private String colorCustom;
    private String marcaCustom;
    private String lugarCustom;

    //URL de la imagen almacenada en Supabase Storage
    private String fotoUrl;

    public Objeto() {}

    public Objeto(String nombre, String descripcion, CategoriaObjeto categoria, String color, String marca, String ubicacion, LocalDate fechaEvento, String caracteristicas) {
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.categoria = categoria;
        this.color = color;
        this.marca = marca;
        this.ubicacion = ubicacion;
        this.fechaEvento = fechaEvento;
        this.caracteristicas = caracteristicas;
    }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public CategoriaObjeto getCategoria() { return categoria; }
    public void setCategoria(CategoriaObjeto categoria) { this.categoria = categoria; }

    public String getColor() { return color; }
    public void setColor(String color) { this.color = color; }

    public String getMarca() { return marca; }
    public void setMarca(String marca) { this.marca = marca; }

    public String getUbicacion() { return ubicacion; }
    public void setUbicacion(String ubicacion) { this.ubicacion = ubicacion; }

    public LocalDate getFechaEvento() { return fechaEvento; }
    public void setFechaEvento(LocalDate fechaEvento) { this.fechaEvento = fechaEvento; }

    public String getCaracteristicas() { return caracteristicas; }
    public void setCaracteristicas(String caracteristicas) { this.caracteristicas = caracteristicas; }

    public String getColorCustom() { return colorCustom; }
    public void setColorCustom(String colorCustom) { this.colorCustom = colorCustom; }

    public String getMarcaCustom() { return marcaCustom; }
    public void setMarcaCustom(String marcaCustom) { this.marcaCustom = marcaCustom; }

    public String getLugarCustom() { return lugarCustom; }
    public void setLugarCustom(String lugarCustom) { this.lugarCustom = lugarCustom; }

    public String getFotoUrl() { return fotoUrl; }
    public void setFotoUrl(String fotoUrl) { this.fotoUrl = fotoUrl; }

    @Override
    public String toString() {
        return "Objeto{" +
                "nombre='" + nombre + '\'' +
                ", categoria=" + categoria +
                ", ubicacion='" + ubicacion + '\'' +
                '}';
    }
}
