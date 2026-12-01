package cl.sevenbox.resenas.service;

import cl.sevenbox.resenas.exception.BusinessException;
import cl.sevenbox.resenas.exception.ResourceNotFoundException;
import cl.sevenbox.resenas.dto.ResenaDtos.ResenaRequest;
import cl.sevenbox.resenas.dto.ResenaDtos.ResenaResponse;
import cl.sevenbox.resenas.model.Resena;
import cl.sevenbox.resenas.repository.ResenaRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ResenaService {

    private final ResenaRepository resenaRepository;
    private final PeliculaClient peliculaClient;

    public ResenaService(ResenaRepository resenaRepository, PeliculaClient peliculaClient) {
        this.resenaRepository = resenaRepository;
        this.peliculaClient = peliculaClient;
    }

    @Transactional(readOnly = true)
    public List<ResenaResponse> listarPorPelicula(Long peliculaId, String username) {
        validarPeliculaExiste(peliculaId);
        return resenaRepository.findByPeliculaIdOrderByFechaCreacionDesc(peliculaId).stream()
                .map(r -> toResponse(r, username))
                .toList();
    }

    @Transactional
    public ResenaResponse crear(Long peliculaId, String username, ResenaRequest request) {
        validarPeliculaExiste(peliculaId);

        Resena resena = new Resena();
        resena.setPeliculaId(peliculaId);
        resena.setAutorUsername(username);
        resena.setComentario(request.comentario().trim());
        resena.setPuntuacion(request.puntuacion());

        Resena guardada = resenaRepository.save(resena);
        return toResponse(guardada, username);
    }

    @Transactional
    public ResenaResponse actualizar(Long resenaId, String username, ResenaRequest request) {
        Resena resena = resenaRepository.findById(resenaId)
                .orElseThrow(() -> new ResourceNotFoundException("Reseña no encontrada con id: " + resenaId));

        if (!resena.getAutorUsername().equalsIgnoreCase(username)) {
            throw new BusinessException("Solo puedes editar tus propias reseñas.", HttpStatus.FORBIDDEN);
        }

        resena.setComentario(request.comentario().trim());
        resena.setPuntuacion(request.puntuacion());
        Resena guardada = resenaRepository.save(resena);
        return toResponse(guardada, username);
    }

    @Transactional
    public void eliminar(Long resenaId, Authentication authentication) {
        Resena resena = resenaRepository.findById(resenaId)
                .orElseThrow(() -> new ResourceNotFoundException("Reseña no encontrada con id: " + resenaId));

        String username = authentication.getName();
        boolean esAutor = resena.getAutorUsername().equalsIgnoreCase(username);
        boolean esAdmin = authentication.getAuthorities().stream()
                .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));

        if (!esAutor && !esAdmin) {
            throw new BusinessException("No tienes permiso para eliminar esta reseña.", HttpStatus.FORBIDDEN);
        }

        resenaRepository.delete(resena);
    }

    @Transactional
    public void eliminarPorPelicula(Long peliculaId) {
        resenaRepository.deleteByPeliculaId(peliculaId);
    }

    @Transactional
    public void eliminarPorUsuario(String username) {
        resenaRepository.deleteByAutorUsernameIgnoreCase(username);
    }

    private void validarPeliculaExiste(Long peliculaId) {
        if (!peliculaClient.existsById(peliculaId)) {
            throw new ResourceNotFoundException("Película no encontrada con id: " + peliculaId);
        }
    }

    private ResenaResponse toResponse(Resena r, String currentUsername) {
        boolean esMia = r.getAutorUsername().equalsIgnoreCase(currentUsername);
        return new ResenaResponse(
                r.getId(),
                r.getPeliculaId(),
                r.getAutorUsername(),
                r.getComentario(),
                r.getPuntuacion(),
                r.getFechaCreacion(),
                r.getFechaActualizacion(),
                esMia
        );
    }
}
