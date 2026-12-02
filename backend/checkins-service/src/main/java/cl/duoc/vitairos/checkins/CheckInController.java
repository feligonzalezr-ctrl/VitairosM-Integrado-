package cl.duoc.vitairos.checkins;

import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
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
@RequestMapping("/api/checkins")
public class CheckInController {

    private final CheckInRepository repo;
    private final UsuarioClient usuarios;

    public CheckInController(CheckInRepository repo, UsuarioClient usuarios) {
        this.repo = repo;
        this.usuarios = usuarios;
    }

    /** GET /api/checkins/ping  ->  para comprobar que el servicio está encendido. */
    @GetMapping("/ping")
    public Map<String, String> ping() {
        return Map.of("estado", "ok");
    }

    /** GET /api/checkins?usuarioEmail=demo@vitairos.cl  ->  bitácora de ese usuario (más nuevo primero) */
    @GetMapping
    public List<CheckIn> listar(@RequestParam String usuarioEmail) {
        return repo.findByUsuarioEmailOrderByFechaDesc(usuarioEmail.trim().toLowerCase());
    }

    /** GET /api/checkins/conteo?usuarioEmail=...&desde=ms  ->  cuántos check-ins hizo desde esa fecha (lo usa citas-service). */
    @GetMapping("/conteo")
    public Long conteo(@RequestParam String usuarioEmail, @RequestParam long desde) {
        return repo.countByUsuarioEmailAndFechaGreaterThanEqual(usuarioEmail.trim().toLowerCase(), desde);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CheckIn> obtener(@PathVariable Long id) {
        return repo.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /** POST /api/checkins  ->  201 con el registro creado (con su id) | 400 datos inválidos o usuario inexistente */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CheckIn crear(@Valid @RequestBody CheckIn checkIn) {
        checkIn.setUsuarioEmail(checkIn.getUsuarioEmail().trim().toLowerCase());
        validarUsuario(checkIn.getUsuarioEmail());
        checkIn.setId(null); // la app envía id=0: se fuerza a crear uno nuevo
        checkIn.setActualizadoEn(null);
        if (checkIn.getEtiquetas() == null) {
            checkIn.setEtiquetas("");
        }
        return repo.save(checkIn);
    }

    /** PUT /api/checkins/{id}  ->  200 actualizado | 404 no existe | 403 el registro es de otra persona */
    @PutMapping("/{id}")
    public ResponseEntity<CheckIn> actualizar(@PathVariable Long id, @Valid @RequestBody CheckIn datos) {
        String email = datos.getUsuarioEmail().trim().toLowerCase();
        return repo.findById(id)
                .map(existente -> {
                    if (!existente.getUsuarioEmail().equals(email)) {
                        return ResponseEntity.status(HttpStatus.FORBIDDEN).<CheckIn>build();
                    }
                    existente.setAnimo(datos.getAnimo());
                    existente.setCategoria(datos.getCategoria());
                    existente.setEtiquetas(datos.getEtiquetas() == null ? "" : datos.getEtiquetas());
                    existente.setEnergia(datos.getEnergia());
                    existente.setNota(datos.getNota());
                    existente.setActualizadoEn(datos.getActualizadoEn() != null
                            ? datos.getActualizadoEn() : System.currentTimeMillis());
                    return ResponseEntity.ok(repo.save(existente));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    /** DELETE /api/checkins/{id}?usuarioEmail=...  ->  204 eliminado | 404 no existe | 403 es de otra persona */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id, @RequestParam String usuarioEmail) {
        String email = usuarioEmail.trim().toLowerCase();
        return repo.findById(id)
                .map(existente -> {
                    if (!existente.getUsuarioEmail().equals(email)) {
                        return ResponseEntity.status(HttpStatus.FORBIDDEN).<Void>build();
                    }
                    repo.deleteById(id);
                    return ResponseEntity.noContent().<Void>build();
                })
                .orElse(ResponseEntity.notFound().build());
    }

    private void validarUsuario(String email) {
        if (!usuarios.existe(email)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El usuario " + email + " no existe");
        }
    }
}
