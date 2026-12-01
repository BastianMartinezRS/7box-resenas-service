package cl.sevenbox.resenas.controller;

import cl.sevenbox.resenas.service.ResenaService;
import io.swagger.v3.oas.annotations.Hidden;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@Hidden
@RestController
@RequestMapping("/internal/resenas")
public class InternalResenaController {

    private final ResenaService resenaService;

    public InternalResenaController(ResenaService resenaService) {
        this.resenaService = resenaService;
    }

    @DeleteMapping("/pelicula/{peliculaId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteByPelicula(@PathVariable Long peliculaId) {
        resenaService.eliminarPorPelicula(peliculaId);
    }

    @DeleteMapping("/usuario/{username}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteByUsuario(@PathVariable String username) {
        resenaService.eliminarPorUsuario(username);
    }
}
