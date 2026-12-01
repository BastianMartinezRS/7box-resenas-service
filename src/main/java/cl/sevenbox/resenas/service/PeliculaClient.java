package cl.sevenbox.resenas.service;

import cl.sevenbox.resenas.exception.BusinessException;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

/**
 * Verifica contra peliculas-service que una película exista antes de listar o crear reseñas.
 */
@Component
public class PeliculaClient {

    private final RestClient peliculasClient;
    private final String internalSecret;

    public PeliculaClient(
            RestClient.Builder builder,
            @Value("${app.services.peliculas-url:http://localhost:8082}") String peliculasUrl,
            @Value("${app.internal.secret:7box-internal-secret}") String internalSecret) {
        this.peliculasClient = builder.baseUrl(peliculasUrl).build();
        this.internalSecret = internalSecret;
    }

    public boolean existsById(Long peliculaId) {
        try {
            Map<String, Boolean> body = peliculasClient.get()
                    .uri("/internal/peliculas/{id}/exists", peliculaId)
                    .header("X-Internal-Secret", internalSecret)
                    .retrieve()
                    .body(new ParameterizedTypeReference<>() {});
            return body != null && Boolean.TRUE.equals(body.get("exists"));
        } catch (Exception ex) {
            throw new BusinessException(
                    "No se pudo validar la película en peliculas-service.",
                    HttpStatus.SERVICE_UNAVAILABLE
            );
        }
    }
}
