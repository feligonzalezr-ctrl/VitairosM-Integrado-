package cl.duoc.vitairos.citas;

import jakarta.validation.constraints.NotBlank;
import java.util.Comparator;
import java.util.List;

/** Objetos que viajan en el JSON (lo que envía y recibe la app). */
public final class Dtos {

    private Dtos() {
    }

    public record BloqueDto(int id, String label, int dias, int hora) {
    }

    public record ProfesionalDto(Long id, String nombre, String rol, List<String> areas, String descripcion,
                                 List<BloqueDto> bloques) {

        public static ProfesionalDto de(Profesional p) {
            List<String> areas = p.getAreas() == null || p.getAreas().isBlank()
                    ? List.of() : List.of(p.getAreas().split(","));
            List<BloqueDto> bloques = p.getBloques().stream()
                    .sorted(Comparator.comparingInt(Bloque::getBloqueId))
                    .map(b -> new BloqueDto(b.getBloqueId(), b.getLabel(), b.getDias(), b.getHora()))
                    .toList();
            return new ProfesionalDto(p.getId(), p.getNombre(), p.getRol(), areas, p.getDescripcion(), bloques);
        }
    }

    public record EstadoRequest(@NotBlank(message = "El estado es obligatorio") String estado) {
    }

    /** Vista del profesional de prueba: la cita + el alias de la persona + resumen de contexto autorizado. */
    public record CitaAlias(Cita cita, String alias, long checkins7) {
    }
}
