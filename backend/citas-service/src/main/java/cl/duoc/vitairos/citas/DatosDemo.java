package cl.duoc.vitairos.citas;

import java.util.Calendar;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Catálogo de profesionales FICTICIOS y una cita de ejemplo (dataset sintético; se crean solos si las tablas están vacías). */
@Configuration
public class DatosDemo {

    @Bean
    CommandLineRunner cargarCitasDemo(ProfesionalRepository profesionales, CitaRepository citas) {
        return args -> {
            if (profesionales.count() == 0) {
                Bloque b1 = new Bloque(1, "Mañana 10:00", 1, 10);
                Bloque b2 = new Bloque(2, "Tarde 16:00", 2, 16);
                Bloque b3 = new Bloque(3, "Noche 19:00", 3, 19);
                Bloque b4 = new Bloque(4, "Mañana 11:00", 4, 11);
                profesionales.save(new Profesional("Dra. Camila Fuentes (demo)", "Psicóloga", "Estrés,Sueño",
                        "Acompaña situaciones de estrés académico y laboral. Perfil ficticio de demostración.",
                        List.of(b1, b2, b3, b4)));
                profesionales.save(new Profesional("Ps. Matías Soto (demo)", "Psicólogo", "Relaciones,Organización",
                        "Orientación sobre vínculos y organización ante la sobrecarga. Perfil ficticio de demostración.",
                        List.of(b1, b2, b3)));
                profesionales.save(new Profesional("Tutora Valentina Rojas (demo)", "Tutora de bienestar", "Organización,Estrés",
                        "Apoyo en hábitos, rutinas y autocuidado general. Perfil ficticio de demostración.",
                        List.of(b2, b3, b4)));
                profesionales.save(new Profesional("Ps. Daniela Pino (demo)", "Psicóloga", "Sueño,Relaciones",
                        "Trabaja rutinas de descanso y comunicación. Perfil ficticio de demostración.",
                        List.of(b1, b2, b3, b4)));
            }
            if (citas.count() == 0) {
                Long primero = profesionales.findAll().stream().map(Profesional::getId).sorted().findFirst().orElse(null);
                if (primero != null) {
                    Calendar c = Calendar.getInstance();
                    c.add(Calendar.DAY_OF_YEAR, 1);
                    c.set(Calendar.HOUR_OF_DAY, 10);
                    c.set(Calendar.MINUTE, 0);
                    c.set(Calendar.SECOND, 0);
                    c.set(Calendar.MILLISECOND, 0);
                    Cita demo = new Cita();
                    demo.setUsuarioEmail("demo@vitairos.cl");
                    demo.setProfesionalId(primero);
                    demo.setBloque("Mañana 10:00");
                    demo.setFechaMs(c.getTimeInMillis());
                    demo.setMotivo("Quiero conversar sobre el estrés de fin de semestre.");
                    demo.setAutorizaGuia(true);
                    demo.setEstado(Cita.SOLICITADA);
                    citas.save(demo);
                }
            }
        };
    }
}
