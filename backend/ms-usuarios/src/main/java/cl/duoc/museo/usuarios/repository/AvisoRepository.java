package cl.duoc.museo.usuarios.repository;

import cl.duoc.museo.usuarios.entity.Aviso;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AvisoRepository extends JpaRepository<Aviso, Integer> {
    List<Aviso> findAllByOrderByCreatedAtDesc();
}
