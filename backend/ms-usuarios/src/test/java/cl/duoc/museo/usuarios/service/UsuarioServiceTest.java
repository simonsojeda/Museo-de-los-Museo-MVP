package cl.duoc.museo.usuarios.service;

import cl.duoc.museo.usuarios.dto.UsuarioDto.Login;
import cl.duoc.museo.usuarios.entity.Usuario;
import cl.duoc.museo.usuarios.entity.Usuario.Role;
import cl.duoc.museo.usuarios.repository.UsuarioRepository;
import java.security.SecureRandom;
import java.util.Optional;
import javax.crypto.spec.SecretKeySpec;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class UsuarioServiceTest {
    @Test
    void autenticaCuradorYRechazaElMismoUsuarioComoAdministrador() {
        var users = mock(UsuarioRepository.class);
        var user = new Usuario();
        user.id = 1;
        user.displayName = "Curador de prueba";
        user.email = "curador@demo.cl";
        user.role = Role.CURADOR;
        String password = java.util.UUID.randomUUID().toString();
        user.passwordHash = new BCryptPasswordEncoder().encode(password);
        when(users.findByEmail(user.email)).thenReturn(Optional.of(user));

        byte[] secret = new byte[32];
        new SecureRandom().nextBytes(secret);
        var service = new UsuarioService(users, new SecretKeySpec(secret, "HmacSHA256"));
        var session = service.login(new Login(user.email, password, Role.CURADOR));
        assertEquals(Role.CURADOR, session.user().role());
        assertFalse(session.token().isBlank());
        var error = assertThrows(ResponseStatusException.class,
            () -> service.login(new Login(user.email, password, Role.ADMIN)));
        assertEquals(HttpStatus.UNAUTHORIZED, error.getStatusCode());
    }
}
