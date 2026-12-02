package cl.duoc.vitairos.usuarios;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Objetos que viajan en el JSON (lo que envía y recibe la app). Las reglas replican a Validador.kt de la app. */
public final class Dtos {

    private Dtos() {
    }

    /** Entre 8 y 12 dígitos en total (se permiten +, espacios y guiones). */
    private static final String TELEFONO = "^(?:\\D*\\d){8,12}\\D*$";

    public record RegistroRequest(
            @NotBlank(message = "El alias es obligatorio") @Size(min = 2, max = 20, message = "Entre 2 y 20 caracteres") String alias,
            @NotBlank(message = "El correo es obligatorio") @Email(message = "Correo inválido") String email,
            @NotBlank(message = "La contraseña es obligatoria") @Size(min = 6, message = "Mínimo 6 caracteres")
            @Pattern(regexp = ".*\\d.*", message = "Incluye al menos un número") String clave,
            @NotBlank(message = "El rol es obligatorio") @Pattern(regexp = "PERSONA|PROFESIONAL", message = "Rol inválido") String rol,
            @NotBlank(message = "El contacto de confianza es obligatorio")
            @Size(max = 30, message = "Máximo 30 caracteres")
            @Pattern(regexp = TELEFONO, message = "Ingresa un número de 8 a 12 dígitos") String contacto) {
    }

    public record LoginRequest(
            @NotBlank String email,
            @NotBlank String clave) {
    }

    /** Perfil y preferencias editables (el correo, el rol y la contraseña no cambian). */
    public record PerfilRequest(
            @NotBlank(message = "El alias es obligatorio") @Size(min = 2, max = 20, message = "Entre 2 y 20 caracteres") String alias,
            @NotBlank(message = "El contacto de confianza es obligatorio")
            @Size(max = 30, message = "Máximo 30 caracteres")
            @Pattern(regexp = TELEFONO, message = "Ingresa un número de 8 a 12 dígitos") String contacto,
            boolean recCheckinOn,
            @Min(0) @Max(23) int recHora,
            @Min(0) @Max(59) int recMinuto,
            boolean recCitaOn) {
    }

    /** Respuesta: nunca incluye la contraseña. */
    public record UsuarioResponse(String email, String alias, String rol, String contacto,
                                  boolean recCheckinOn, int recHora, int recMinuto, boolean recCitaOn) {

        public static UsuarioResponse de(Usuario u) {
            return new UsuarioResponse(u.getEmail(), u.getAlias(), u.getRol(), u.getContacto(),
                    u.isRecCheckinOn(), u.getRecHora(), u.getRecMinuto(), u.isRecCitaOn());
        }
    }
}
