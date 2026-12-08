package cl.duoc.museo.usuarios.service;

import cl.duoc.museo.usuarios.dto.UsuarioDto.*;
import cl.duoc.museo.usuarios.entity.Usuario;
import cl.duoc.museo.usuarios.entity.Usuario.Role;
import cl.duoc.museo.usuarios.repository.UsuarioRepository;
import com.nimbusds.jose.jwk.source.ImmutableSecret;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Locale;
import javax.crypto.SecretKey;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class UsuarioService {
    private final UsuarioRepository users;
    private final BCryptPasswordEncoder passwords = new BCryptPasswordEncoder();
    private final JwtEncoder encoder;

    public UsuarioService(UsuarioRepository users, SecretKey key) {
        this.users = users;
        this.encoder = new NimbusJwtEncoder(new ImmutableSecret<>(key));
    }

    @Transactional
    public Session register(Register input) {
        Usuario user = create(input.displayName(), input.email(), input.password(), input.avatar(), Role.CLIENTE);
        try {
            users.saveAndFlush(user);
        } catch (DataIntegrityViolationException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El correo ya está registrado");
        }
        return session(user);
    }

    public Session login(Login input) {
        checkPasswordLength(input.password());
        Usuario user = users.findByEmail(normalize(input.email())).orElseThrow(UsuarioService::invalidLogin);
        if (!passwords.matches(input.password(), user.passwordHash) || user.role != input.role()) {
            throw invalidLogin();
        }
        return session(user);
    }

    public Profile profile(int id) {
        return Profile.from(requireUser(id));
    }

    @Transactional
    public Profile rename(int id, Rename input) {
        Usuario user = requireUser(id);
        user.displayName = cleanName(input.displayName());
        return Profile.from(user);
    }

    public Preferences preferences(int id) {
        Usuario user = requireUser(id);
        return new Preferences(user.notifications, user.reduceMotion, user.language);
    }

    @Transactional
    public Preferences savePreferences(int id, Preferences input) {
        Usuario user = requireUser(id);
        user.notifications = input.notifications();
        user.reduceMotion = input.reduceMotion();
        user.language = input.language().trim();
        return preferences(id);
    }

    @Transactional
    public void seed(String name, String email, String password, Role role) {
        if (users.findByEmail(email).isEmpty()) {
            users.save(create(name, email, password, 0, role));
        }
    }

    private Usuario requireUser(int id) {
        return users.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));
    }

    private Usuario create(String name, String email, String password, int avatar, Role role) {
        checkPasswordLength(password);
        Usuario user = new Usuario();
        user.displayName = cleanName(name);
        user.email = normalize(email);
        user.passwordHash = passwords.encode(password);
        user.role = role;
        user.avatar = avatar;
        return user;
    }

    private Session session(Usuario user) {
        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
            .issuer("museo-usuarios").subject(user.id.toString()).issuedAt(now)
            .expiresAt(now.plus(8, ChronoUnit.HOURS)).claim("role", user.role.name()).build();
        JwtEncoderParameters params = JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims);
        return new Session(encoder.encode(params).getTokenValue(), Profile.from(user));
    }

    private static String normalize(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private static String cleanName(String input) {
        String name = input.trim();
        if (name.length() < 3) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El nombre requiere al menos 3 caracteres");
        }
        return name;
    }

    private static void checkPasswordLength(String password) {
        if (password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La contraseña supera los 72 bytes");
        }
    }

    private static ResponseStatusException invalidLogin() {
        return new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Credenciales o rol incorrectos");
    }
}
