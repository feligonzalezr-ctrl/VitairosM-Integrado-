package cl.duoc.vitairos.usuarios;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/**
 * Datos ficticios de demostración (dataset sintético del caso): se crean solos la primera vez que arranca el servicio.
 *  - demo@vitairos.cl / demo123           -> botón "Ingresar como Usuario Demo"
 *  - profesional@vitairos.cl / demo123    -> perfil profesional de prueba (vista profesional)
 */
@Configuration
public class DatosDemo {

    @Bean
    CommandLineRunner cargarUsuariosDemo(UsuarioRepository repo) {
        return args -> {
            BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
            if (!repo.existsById("demo@vitairos.cl")) {
                repo.save(new Usuario("demo@vitairos.cl", "Demo", encoder.encode("demo123"), "PERSONA", "+56 9 1234 5678"));
            }
            if (!repo.existsById("profesional@vitairos.cl")) {
                repo.save(new Usuario("profesional@vitairos.cl", "Profesional Demo", encoder.encode("demo123"),
                        "PROFESIONAL", "+56 9 8765 4321"));
            }
        };
    }
}
