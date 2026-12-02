package cl.duoc.vitairos.citas;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Tabla CITA (ficticia). Los nombres de los campos coinciden con la data class Cita de la app. */
@Entity
public class Cita {

    /** Estados del ciclo de vida de una cita. */
    public static final String SOLICITADA = "Solicitada";
    public static final String CONFIRMADA = "Confirmada";
    public static final String REPROGRAMADA = "Reprogramada";
    public static final String CANCELADA = "Cancelada";
    public static final String REALIZADA = "Realizada";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El usuario es obligatorio")
    private String usuarioEmail;

    @NotNull(message = "El profesional es obligatorio")
    private Long profesionalId;

    /** Texto del horario elegido (ej. "Tarde 16:00"). */
    @NotBlank(message = "El horario es obligatorio")
    private String bloque;

    /** Fecha y hora de la cita en milisegundos. */
    private long fechaMs;

    @NotBlank(message = "El motivo es obligatorio")
    @Size(min = 5, max = 200, message = "El motivo debe tener entre 5 y 200 caracteres")
    private String motivo;

    /** El usuario autoriza asociar una guía de contexto (resumen de check-ins) a la cita. */
    private boolean autorizaGuia;

    private String estado = SOLICITADA;

    public Cita() {
    }

    public static boolean estadoValido(String estado) {
        return SOLICITADA.equals(estado) || CONFIRMADA.equals(estado) || REPROGRAMADA.equals(estado)
                || CANCELADA.equals(estado) || REALIZADA.equals(estado);
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getUsuarioEmail() { return usuarioEmail; }
    public void setUsuarioEmail(String usuarioEmail) { this.usuarioEmail = usuarioEmail; }
    public Long getProfesionalId() { return profesionalId; }
    public void setProfesionalId(Long profesionalId) { this.profesionalId = profesionalId; }
    public String getBloque() { return bloque; }
    public void setBloque(String bloque) { this.bloque = bloque; }
    public long getFechaMs() { return fechaMs; }
    public void setFechaMs(long fechaMs) { this.fechaMs = fechaMs; }
    public String getMotivo() { return motivo; }
    public void setMotivo(String motivo) { this.motivo = motivo; }
    public boolean isAutorizaGuia() { return autorizaGuia; }
    public void setAutorizaGuia(boolean autorizaGuia) { this.autorizaGuia = autorizaGuia; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
}
