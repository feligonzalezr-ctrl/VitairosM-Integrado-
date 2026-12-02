package cl.duoc.vitairos.citas;

import jakarta.persistence.Embeddable;

/** Horario simulado de un profesional. "dias" = cuántos días desde hoy; "hora" = hora del día (0-23). */
@Embeddable
public class Bloque {

    private int bloqueId;
    private String label;
    private int dias;
    private int hora;

    public Bloque() {
    }

    public Bloque(int bloqueId, String label, int dias, int hora) {
        this.bloqueId = bloqueId;
        this.label = label;
        this.dias = dias;
        this.hora = hora;
    }

    public int getBloqueId() { return bloqueId; }
    public void setBloqueId(int bloqueId) { this.bloqueId = bloqueId; }
    public String getLabel() { return label; }
    public void setLabel(String label) { this.label = label; }
    public int getDias() { return dias; }
    public void setDias(int dias) { this.dias = dias; }
    public int getHora() { return hora; }
    public void setHora(int hora) { this.hora = hora; }
}
