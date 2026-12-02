package cl.duoc.vitairos.checkins;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Tabla CHECK_IN: registro emocional subjetivo (no es un puntaje clínico).
 * Solo el ánimo es obligatorio; categoría, etiquetas, energía y nota son opcionales.
 */
@Entity
public class CheckIn {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El usuario es obligatorio")
    private String usuarioEmail;

    @Min(value = 1, message = "El ánimo va de 1 a 5")
    @Max(value = 5, message = "El ánimo va de 1 a 5")
    private int animo;

    /** Categorías fijas del caso (puede omitirse). */
    @Pattern(regexp = "Estudios|Trabajo|Relaciones|Familia|Sueño|Bienestar|Otro", message = "Categoría inválida")
    private String categoria;

    /** Etiquetas emocionales separadas por coma (ej. "Calma,Gratitud"). */
    @Size(max = 120, message = "Demasiadas etiquetas")
    private String etiquetas = "";

    @Min(value = 1, message = "La energía va de 1 a 5")
    @Max(value = 5, message = "La energía va de 1 a 5")
    private Integer energia;

    @Size(max = 280, message = "Máximo 280 caracteres")
    private String nota;

    /** Momento del registro (milisegundos). */
    private long fecha;

    /** Marca de actualización si el registro fue editado (trazabilidad técnica). */
    private Long actualizadoEn;

    public CheckIn() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getUsuarioEmail() { return usuarioEmail; }
    public void setUsuarioEmail(String usuarioEmail) { this.usuarioEmail = usuarioEmail; }
    public int getAnimo() { return animo; }
    public void setAnimo(int animo) { this.animo = animo; }
    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }
    public String getEtiquetas() { return etiquetas; }
    public void setEtiquetas(String etiquetas) { this.etiquetas = etiquetas; }
    public Integer getEnergia() { return energia; }
    public void setEnergia(Integer energia) { this.energia = energia; }
    public String getNota() { return nota; }
    public void setNota(String nota) { this.nota = nota; }
    public long getFecha() { return fecha; }
    public void setFecha(long fecha) { this.fecha = fecha; }
    public Long getActualizadoEn() { return actualizadoEn; }
    public void setActualizadoEn(Long actualizadoEn) { this.actualizadoEn = actualizadoEn; }
}
