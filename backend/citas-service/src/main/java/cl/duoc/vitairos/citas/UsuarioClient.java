package cl.duoc.vitairos.citas;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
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

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record UsuarioInfo(String alias) {
    }

    private final RestClient http;

    public UsuarioClient(@Value("${usuarios.service.url}") String baseUrl) {
        this.http = RestClient.create(baseUrl);
    }

    /** true si el usuario existe en usuarios-service. */
    public boolean existe(String email) {
        return buscar(email) != null;
    }

    /** Alias de la persona, o "Persona usuaria" si ya no existe. */
    public String alias(String email) {
        UsuarioInfo info = buscar(email);
        return info == null || info.alias() == null ? "Persona usuaria" : info.alias();
    }

    private UsuarioInfo buscar(String email) {
        try {
            return http.get().uri("/api/usuarios/{email}", email).retrieve().body(UsuarioInfo.class);
        } catch (HttpClientErrorException.NotFound e) {
            return null;
        } catch (ResourceAccessException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "usuarios-service no está disponible (puerto 8081)");
        }
    }
}
