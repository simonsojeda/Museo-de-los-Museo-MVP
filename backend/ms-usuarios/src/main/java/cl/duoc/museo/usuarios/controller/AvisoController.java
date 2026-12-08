package cl.duoc.museo.usuarios.controller;

import cl.duoc.museo.usuarios.dto.UsuarioDto.Notice;
import cl.duoc.museo.usuarios.dto.UsuarioDto.NoticeInput;
import cl.duoc.museo.usuarios.service.AvisoService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/notices")
@SecurityRequirement(name = "bearerAuth")
public class AvisoController {
    private final AvisoService notices;

    public AvisoController(AvisoService notices) {
        this.notices = notices;
    }

    @GetMapping
    List<Notice> list() {
        return notices.list();
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','CURADOR')")
    @ResponseStatus(HttpStatus.CREATED)
    Notice publish(@Valid @RequestBody NoticeInput input) {
        return notices.publish(input);
    }
}
