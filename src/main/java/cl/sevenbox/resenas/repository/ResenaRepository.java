package cl.sevenbox.resenas.repository;

import cl.sevenbox.resenas.model.Resena;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ResenaRepository extends JpaRepository<Resena, Long> {
    List<Resena> findByPeliculaIdOrderByFechaCreacionDesc(Long peliculaId);
    void deleteByPeliculaId(Long peliculaId);
    void deleteByAutorUsernameIgnoreCase(String autorUsername);
}
