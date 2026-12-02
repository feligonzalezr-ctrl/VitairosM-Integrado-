package cl.duoc.vitairos.checkins;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CheckInRepository extends JpaRepository<CheckIn, Long> {

    List<CheckIn> findByUsuarioEmailOrderByFechaDesc(String usuarioEmail);

    long countByUsuarioEmailAndFechaGreaterThanEqual(String usuarioEmail, long desde);
}
