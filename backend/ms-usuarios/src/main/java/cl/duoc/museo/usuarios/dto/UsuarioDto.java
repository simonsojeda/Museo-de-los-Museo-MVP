package cl.duoc.museo.usuarios.dto;

import cl.duoc.museo.usuarios.entity.Usuario;
import cl.duoc.museo.usuarios.entity.Usuario.Role;
import jakarta.validation.constraints.*;

public final class UsuarioDto {
    private UsuarioDto() {}

    public record Register(
        @NotBlank @Size(min = 3, max = 100) String displayName,
        @NotBlank @Email @Size(max = 160) String email,
        @NotBlank @Size(min = 8, max = 72) String password,
        @NotNull @Min(0) @Max(3) Integer avatar
    ) {}

    public record Login(
        @NotBlank @Email @Size(max = 160) String email,
        @NotBlank @Size(max = 72) String password,
        @NotNull Role role
    ) {}

    public record Profile(int id, String displayName, String email, Role role, int avatar) {
        public static Profile from(Usuario user) {
            return new Profile(user.id, user.displayName, user.email, user.role, user.avatar);
        }
    }

    public record Session(String token, Profile user) {}
    public record Rename(@NotBlank @Size(min = 3, max = 100) String displayName) {}

    public record Preferences(
        @NotNull Boolean notifications,
        @NotNull Boolean reduceMotion,
        @NotBlank @Size(max = 30) String language
    ) {}

    public record NoticeInput(@NotBlank @Size(max = 120) String title, @NotBlank @Size(max = 1000) String message) {}
    public record Notice(int id, int targetUserId, String title, String message, String route, long createdAt) {}
}
