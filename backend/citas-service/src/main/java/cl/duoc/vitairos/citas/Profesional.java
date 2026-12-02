package cl.duoc.vitairos.citas;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import java.util.ArrayList;
import java.util.List;

/** Tabla PROFESIONAL: catálogo de perfiles FICTICIOS de demostración. */
@Entity
public class Profesional {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nombre;
    private String rol;

    /** Áreas de atención separadas por coma (ej. "Estrés,Sueño"). */
    private String areas;

    private String descripcion;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "profesional_bloque", joinColumns = @JoinColumn(name = "profesional_id"))
    private List<Bloque> bloques = new ArrayList<>();

    public Profesional() {
    }

    public Profesional(String nombre, String rol, String areas, String descripcion, List<Bloque> bloques) {
        this.nombre = nombre;
        this.rol = rol;
        this.areas = areas;
        this.descripcion = descripcion;
        this.bloques = new ArrayList<>(bloques);
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getRol() { return rol; }
    public void setRol(String rol) { this.rol = rol; }
    public String getAreas() { return areas; }
    public void setAreas(String areas) { this.areas = areas; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public List<Bloque> getBloques() { return bloques; }
    public void setBloques(List<Bloque> bloques) { this.bloques = bloques; }
}
