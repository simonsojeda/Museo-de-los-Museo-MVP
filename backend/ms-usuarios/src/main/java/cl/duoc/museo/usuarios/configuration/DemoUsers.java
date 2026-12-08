package cl.duoc.museo.usuarios.configuration;

import cl.duoc.museo.usuarios.entity.Usuario.Role;
import cl.duoc.museo.usuarios.service.UsuarioService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DemoUsers {
    @Bean
    ApplicationRunner demoAccounts(UsuarioService users, @Value("${museo.demo-password}") String password) {
        return args -> {
            if (password.isBlank()) return;
            if (password.length() < 8) throw new IllegalArgumentException("MUSEO_DEMO_PASSWORD requiere al menos 8 caracteres");
            users.seed("Admin Demo", "admin@demo.cl", password, Role.ADMIN);
            users.seed("Investigador Demo", "investigador@demo.cl", password, Role.INVESTIGADOR);
            users.seed("Curador Demo", "curador@demo.cl", password, Role.CURADOR);
            users.seed("Cliente Demo", "cliente@demo.cl", password, Role.CLIENTE);
        };
    }
}
