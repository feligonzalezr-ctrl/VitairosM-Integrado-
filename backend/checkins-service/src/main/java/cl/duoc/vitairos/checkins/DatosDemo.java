package cl.duoc.vitairos.checkins;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Registros emocionales SINTÉTICOS para el usuario demo (se crean solos si la tabla está vacía). */
@Configuration
public class DatosDemo {

    private static final long DIA = 24L * 3600 * 1000;

    @Bean
    CommandLineRunner cargarCheckinsDemo(CheckInRepository repo) {
        return args -> {
            if (repo.count() > 0) {
                return;
            }
            long ahora = System.currentTimeMillis();
            repo.save(crear(ahora - 3 * DIA, 3, "Estudios", "Cansancio", 2, "Semana de entregas, mucho por ordenar."));
            repo.save(crear(ahora - 2 * DIA, 4, "Sueño", "Calma", 4, "Dormí mejor con una rutina corta."));
            repo.save(crear(ahora - 1 * DIA, 2, "Trabajo", "Ansiedad,Frustración", 2, "Día largo. Mañana pruebo una pausa."));
        };
    }

    private static CheckIn crear(long fecha, int animo, String categoria, String etiquetas, int energia, String nota) {
        CheckIn c = new CheckIn();
        c.setUsuarioEmail("demo@vitairos.cl");
        c.setFecha(fecha);
        c.setAnimo(animo);
        c.setCategoria(categoria);
        c.setEtiquetas(etiquetas);
        c.setEnergia(energia);
        c.setNota(nota);
        return c;
    }
}
