package cl.duoc.vitairos.citas;

import cl.duoc.vitairos.citas.Dtos.ProfesionalDto;
import java.util.Arrays;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/profesionales")
public class ProfesionalController {

    private final ProfesionalRepository repo;

    public ProfesionalController(ProfesionalRepository repo) {
        this.repo = repo;
    }

    /** GET /api/profesionales[?area=Sueño]  ->  catálogo de perfiles ficticios (opcionalmente filtrado por área). */
    @GetMapping
    public List<ProfesionalDto> listar(@RequestParam(required = false) String area) {
        return repo.findAll().stream()
                .filter(p -> area == null || area.isBlank()
                        || (p.getAreas() != null && Arrays.asList(p.getAreas().split(",")).contains(area)))
                .map(ProfesionalDto::de)
                .toList();
    }
}
