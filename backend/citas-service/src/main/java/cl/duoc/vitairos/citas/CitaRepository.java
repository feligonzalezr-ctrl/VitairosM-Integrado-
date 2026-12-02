package cl.duoc.vitairos.citas;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CitaRepository extends JpaRepository<Cita, Long> {

    /** Citas de una persona, de la más próxima a la más lejana. */
    List<Cita> findByUsuarioEmailOrderByFechaMsAsc(String usuarioEmail);

    List<Cita> findAllByOrderByFechaMsAsc();
}
