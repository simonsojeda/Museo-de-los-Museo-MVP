package cl.duoc.museo.catalogo.controller;

import cl.duoc.museo.catalogo.dto.CatalogoDto.*;
import cl.duoc.museo.catalogo.service.CatalogoService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class CatalogoController {
    private final CatalogoService catalog;

    public CatalogoController(CatalogoService catalog) {
        this.catalog = catalog;
    }

    @GetMapping("/catalog")
    List<Product> catalog() {
        return catalog.catalog();
    }

    @GetMapping("/museums")
    List<Museum> museums() {
        return catalog.museums();
    }

    @GetMapping("/museums/{id}")
    Museum museum(@PathVariable int id) {
        return catalog.museum(id);
    }

    @PostMapping("/museums")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN','INVESTIGADOR','CURADOR')")
    @SecurityRequirement(name = "bearerAuth")
    Museum create(@Valid @RequestBody MuseumInput input) {
        return catalog.save(null, input);
    }

    @PutMapping("/museums/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','INVESTIGADOR','CURADOR')")
    @SecurityRequirement(name = "bearerAuth")
    Museum update(@PathVariable int id, @Valid @RequestBody MuseumInput input) {
        return catalog.save(id, input);
    }

    @DeleteMapping("/museums/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAnyRole('ADMIN','INVESTIGADOR','CURADOR')")
    @SecurityRequirement(name = "bearerAuth")
    void delete(@PathVariable int id) {
        catalog.removeMuseum(id);
    }

    @GetMapping("/favorites")
    @PreAuthorize("hasRole('CLIENTE')")
    @SecurityRequirement(name = "bearerAuth")
    List<Favorite> favorites(@AuthenticationPrincipal Jwt jwt) {
        return catalog.favorites(Integer.parseInt(jwt.getSubject()));
    }

    @PutMapping("/favorites/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('CLIENTE')")
    @SecurityRequirement(name = "bearerAuth")
    void addFavorite(@AuthenticationPrincipal Jwt jwt, @PathVariable int id) {
        catalog.addFavorite(Integer.parseInt(jwt.getSubject()), id);
    }

    @DeleteMapping("/favorites/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('CLIENTE')")
    @SecurityRequirement(name = "bearerAuth")
    void removeFavorite(@AuthenticationPrincipal Jwt jwt, @PathVariable int id) {
        catalog.removeFavorite(Integer.parseInt(jwt.getSubject()), id);
    }
}
