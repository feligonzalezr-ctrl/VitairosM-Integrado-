package cl.duoc.vitairos.usuarios;

import cl.duoc.vitairos.usuarios.Dtos.LoginRequest;
import cl.duoc.vitairos.usuarios.Dtos.PerfilRequest;
import cl.duoc.vitairos.usuarios.Dtos.RegistroRequest;
import cl.duoc.vitairos.usuarios.Dtos.UsuarioResponse;
import jakarta.validation.Valid;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    private final UsuarioRepository repo;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public UsuarioController(UsuarioRepository repo) {
        this.repo = repo;
    }

    /** GET /api/usuarios/ping  ->  para comprobar que el servicio está encendido. */
    @GetMapping("/ping")
    public Map<String, String> ping() {
        return Map.of("estado", "ok");
    }

    /** POST /api/usuarios/registro  ->  201 creado | 409 correo repetido | 400 datos inválidos */
    @PostMapping("/registro")
    public ResponseEntity<UsuarioResponse> registrar(@Valid @RequestBody RegistroRequest req) {
        String email = req.email().trim().toLowerCase();
        if (repo.existsById(email)) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
        Usuario guardado = repo.save(new Usuario(email, req.alias().trim(), encoder.encode(req.clave()),
                req.rol(), req.contacto().trim()));
        return ResponseEntity.status(HttpStatus.CREATED).body(UsuarioResponse.de(guardado));
    }

    /** POST /api/usuarios/login  ->  200 ok | 401 credenciales incorrectas */
    @PostMapping("/login")
    public ResponseEntity<UsuarioResponse> login(@Valid @RequestBody LoginRequest req) {
        return repo.findById(req.email().trim().toLowerCase())
                .filter(u -> encoder.matches(req.clave(), u.getClaveHash()))
                .map(u -> ResponseEntity.ok(UsuarioResponse.de(u)))
                .orElse(ResponseEntity.status(HttpStatus.UNAUTHORIZED).build());
    }

    /** GET /api/usuarios/{email}  ->  200 | 404 (también lo usan checkins-service y citas-service). */
    @GetMapping("/{email:.+}")
    public ResponseEntity<UsuarioResponse> obtener(@PathVariable String email) {
        return repo.findById(email.trim().toLowerCase())
                .map(u -> ResponseEntity.ok(UsuarioResponse.de(u)))
                .orElse(ResponseEntity.notFound().build());
    }

    /** PUT /api/usuarios/{email}  ->  200 perfil actualizado | 404 no existe | 400 datos inválidos */
    @PutMapping("/{email:.+}")
    public ResponseEntity<UsuarioResponse> actualizar(@PathVariable String email, @Valid @RequestBody PerfilRequest req) {
        return repo.findById(email.trim().toLowerCase())
                .map(u -> {
                    u.setAlias(req.alias().trim());
                    u.setContacto(req.contacto().trim());
                    u.setRecCheckinOn(req.recCheckinOn());
                    u.setRecHora(req.recHora());
                    u.setRecMinuto(req.recMinuto());
                    u.setRecCitaOn(req.recCitaOn());
                    return ResponseEntity.ok(UsuarioResponse.de(repo.save(u)));
                })
                .orElse(ResponseEntity.notFound().build());
    }
}
