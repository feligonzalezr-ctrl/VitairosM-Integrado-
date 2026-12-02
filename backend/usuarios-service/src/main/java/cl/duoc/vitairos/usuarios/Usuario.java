package cl.duoc.vitairos.usuarios;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

/** Tabla USUARIO. El correo (en minúsculas) es la clave primaria. Solo datos ficticios de demostración. */
@Entity
public class Usuario {

    @Id
    private String email;

    private String alias;

    /** Contraseña cifrada con BCrypt (nunca se guarda en texto plano). */
    private String claveHash;

    /** PERSONA o PROFESIONAL (decide a qué flujo entra la app). */
    private String rol;

    /** Teléfono de la persona de confianza (protocolo de ayuda urgente). */
    private String contacto;

    // Preferencias de recordatorios (simulados)
    private boolean recCheckinOn = true;
    private int recHora = 20;
    private int recMinuto = 0;
    private boolean recCitaOn = true;

    public Usuario() {
    }

    public Usuario(String email, String alias, String claveHash, String rol, String contacto) {
        this.email = email;
        this.alias = alias;
        this.claveHash = claveHash;
        this.rol = rol;
        this.contacto = contacto;
    }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getAlias() { return alias; }
    public void setAlias(String alias) { this.alias = alias; }
    public String getClaveHash() { return claveHash; }
    public void setClaveHash(String claveHash) { this.claveHash = claveHash; }
    public String getRol() { return rol; }
    public void setRol(String rol) { this.rol = rol; }
    public String getContacto() { return contacto; }
    public void setContacto(String contacto) { this.contacto = contacto; }
    public boolean isRecCheckinOn() { return recCheckinOn; }
    public void setRecCheckinOn(boolean recCheckinOn) { this.recCheckinOn = recCheckinOn; }
    public int getRecHora() { return recHora; }
    public void setRecHora(int recHora) { this.recHora = recHora; }
    public int getRecMinuto() { return recMinuto; }
    public void setRecMinuto(int recMinuto) { this.recMinuto = recMinuto; }
    public boolean isRecCitaOn() { return recCitaOn; }
    public void setRecCitaOn(boolean recCitaOn) { this.recCitaOn = recCitaOn; }
}
