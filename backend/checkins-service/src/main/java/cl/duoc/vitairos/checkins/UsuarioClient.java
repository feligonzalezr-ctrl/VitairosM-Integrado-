package cl.duoc.vitairos.checkins;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

/** Cliente HTTP hacia usuarios-service (comunicación entre microservicios). */
@Component
public class UsuarioClient {

    private final RestClient http;

    public UsuarioClient(@Value("${usuarios.service.url}") String baseUrl) {
        this.http = RestClient.create(baseUrl);
    }

    /** true si el usuario existe en usuarios-service. */
    public boolean existe(String email) {
        try {
            http.get().uri("/api/usuarios/{email}", email).retrieve().toBodilessEntity();
            return true;
        } catch (HttpClientErrorException.NotFound e) {
            return false;
        } catch (ResourceAccessException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "usuarios-service no está disponible (puerto 8081)");
        }
    }
}
