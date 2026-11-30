package cl.duoc.museo.usuarios.controller;

import cl.duoc.museo.usuarios.dto.UsuarioDto.*;
import cl.duoc.museo.usuarios.service.UsuarioService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class UsuarioController {
    private final UsuarioService users;

    public UsuarioController(UsuarioService users) {
        this.users = users;
    }

    @PostMapping("/auth/register")
    @ResponseStatus(HttpStatus.CREATED)
    Session register(@Valid @RequestBody Register input) {
        return users.register(input);
    }

    @PostMapping("/auth/login")
    Session login(@Valid @RequestBody Login input) {
        return users.login(input);
    }

    @GetMapping("/profile")
    @SecurityRequirement(name = "bearerAuth")
    Profile profile(@AuthenticationPrincipal Jwt jwt) {
        return users.profile(id(jwt));
    }

    @PutMapping("/profile")
    @SecurityRequirement(name = "bearerAuth")
    Profile rename(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody Rename input) {
        return users.rename(id(jwt), input);
    }

    @GetMapping("/profile/preferences")
    @SecurityRequirement(name = "bearerAuth")
    Preferences preferences(@AuthenticationPrincipal Jwt jwt) {
        return users.preferences(id(jwt));
    }

    @PutMapping("/profile/preferences")
    @SecurityRequirement(name = "bearerAuth")
    Preferences savePreferences(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody Preferences input) {
        return users.savePreferences(id(jwt), input);
    }

    private int id(Jwt jwt) {
        return Integer.parseInt(jwt.getSubject());
    }
}
