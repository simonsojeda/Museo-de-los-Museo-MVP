package cl.duoc.museo.usuarios.service;

import cl.duoc.museo.usuarios.dto.UsuarioDto.Notice;
import cl.duoc.museo.usuarios.dto.UsuarioDto.NoticeInput;
import cl.duoc.museo.usuarios.entity.Aviso;
import cl.duoc.museo.usuarios.repository.AvisoRepository;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class AvisoService {
    private final AvisoRepository notices;

    public AvisoService(AvisoRepository notices) {
        this.notices = notices;
    }

    public List<Notice> list() {
        return notices.findAllByOrderByCreatedAtDesc().stream().map(this::dto).toList();
    }

    public Notice publish(NoticeInput input) {
        Aviso notice = new Aviso();
        notice.title = input.title().trim();
        notice.message = input.message().trim();
        return dto(notices.save(notice));
    }

    private Notice dto(Aviso notice) {
        return new Notice(notice.id, 0, notice.title, notice.message, "notifications", notice.createdAt);
    }
}
