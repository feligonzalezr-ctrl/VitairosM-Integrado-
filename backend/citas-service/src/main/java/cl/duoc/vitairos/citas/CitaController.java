package cl.duoc.vitairos.citas;

import cl.duoc.vitairos.citas.Dtos.CitaAlias;
import cl.duoc.vitairos.citas.Dtos.EstadoRequest;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/citas")
public class CitaController {

    private static final long SIETE_DIAS = 7L * 24 * 3600 * 1000;

    private final CitaRepository repo;
    private final ProfesionalRepository profesionales;
    private final UsuarioClient usuarios;
    private final CheckInClient checkins;

    public CitaController(CitaRepository repo, ProfesionalRepository profesionales,
                          UsuarioClient usuarios, CheckInClient checkins) {
        this.repo = repo;
        this.profesionales = profesionales;
        this.usuarios = usuarios;
        this.checkins = checkins;
    }

    /** GET /api/citas/ping  ->  para comprobar que el servicio está encendido. */
    @GetMapping("/ping")
    public Map<String, String> ping() {
        return Map.of("estado", "ok");
    }

    /** GET /api/citas?usuarioEmail=demo@vitairos.cl  ->  citas de esa persona (la más próxima primero) */
    @GetMapping
    public List<Cita> listar(@RequestParam String usuarioEmail) {
        return repo.findByUsuarioEmailOrderByFechaMsAsc(usuarioEmail.trim().toLowerCase());
    }

    /**
     * GET /api/citas/profesional  ->  vista del profesional de prueba: todas las citas con el alias de la persona.
     * El resumen de check-ins (comunicación con checkins-service) solo se entrega si la persona autorizó la guía.
     */
    @GetMapping("/profesional")
    public List<CitaAlias> vistaProfesional() {
        long desde = System.currentTimeMillis() - SIETE_DIAS;
        return repo.findAllByOrderByFechaMsAsc().stream()
                .map(c -> new CitaAlias(c, usuarios.alias(c.getUsuarioEmail()),
                        c.isAutorizaGuia() ? checkins.conteo(c.getUsuarioEmail(), desde) : 0L))
                .toList();
    }

    /** POST /api/citas  ->  201 con la cita en estado "Solicitada" | 400 datos inválidos, usuario o profesional inexistente */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Cita crear(@Valid @RequestBody Cita cita) {
        cita.setUsuarioEmail(cita.getUsuarioEmail().trim().toLowerCase());
        if (!usuarios.existe(cita.getUsuarioEmail())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El usuario " + cita.getUsuarioEmail() + " no existe");
        }
        if (!profesionales.existsById(cita.getProfesionalId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El profesional no existe");
        }
        cita.setId(null); // la app envía id=0: se fuerza a crear una nueva
        cita.setEstado(Cita.SOLICITADA);
        return repo.save(cita);
    }

    /**
     * PUT /api/citas/{id}  ->  reprogramación: cambia horario y estado.
     * 200 actualizada | 404 no existe | 403 es de otra persona | 400 estado inválido
     */
    @PutMapping("/{id}")
    public ResponseEntity<Cita> actualizar(@PathVariable Long id, @Valid @RequestBody Cita datos) {
        if (!Cita.estadoValido(datos.getEstado())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Estado de cita inválido");
        }
        String email = datos.getUsuarioEmail().trim().toLowerCase();
        return repo.findById(id)
                .map(existente -> {
                    if (!existente.getUsuarioEmail().equals(email)) {
                        return ResponseEntity.status(HttpStatus.FORBIDDEN).<Cita>build();
                    }
                    existente.setBloque(datos.getBloque());
                    existente.setFechaMs(datos.getFechaMs());
                    existente.setEstado(datos.getEstado());
                    return ResponseEntity.ok(repo.save(existente));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * PUT /api/citas/{id}/estado  ->  cambia solo el estado (cancelar, confirmar, marcar realizada).
     * Lo usan la persona y el profesional de prueba. 200 | 404 | 400 estado inválido
     */
    @PutMapping("/{id}/estado")
    public ResponseEntity<Cita> cambiarEstado(@PathVariable Long id, @Valid @RequestBody EstadoRequest req) {
        if (!Cita.estadoValido(req.estado())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Estado de cita inválido");
        }
        return repo.findById(id)
                .map(existente -> {
                    existente.setEstado(req.estado());
                    return ResponseEntity.ok(repo.save(existente));
                })
                .orElse(ResponseEntity.notFound().build());
    }
}
