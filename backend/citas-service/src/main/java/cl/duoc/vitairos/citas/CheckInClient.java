package cl.duoc.vitairos.citas;

import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

/** Cliente HTTP hacia checkins-service (comunicación entre microservicios). */
@Component
public class CheckInClient {

    private final RestClient http;
    private final String baseUrl;

    public CheckInClient(@Value("${checkins.service.url}") String baseUrl) {
        this.baseUrl = baseUrl;
        this.http = RestClient.create(baseUrl);
    }

    /** Cuántos check-ins hizo la persona desde la fecha indicada (ms). */
    public long conteo(String email, long desde) {
        // La URI se arma ya codificada para que un "+" en el correo no se interprete como espacio.
        URI uri = URI.create(baseUrl + "/api/checkins/conteo?usuarioEmail="
                + URLEncoder.encode(email, StandardCharsets.UTF_8) + "&desde=" + desde);
        try {
            Long total = http.get().uri(uri).retrieve().body(Long.class);
            return total == null ? 0L : total;
        } catch (ResourceAccessException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "checkins-service no está disponible (puerto 8082)");
        }
    }
}
