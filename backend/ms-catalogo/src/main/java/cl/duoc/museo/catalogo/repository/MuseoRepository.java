package cl.duoc.museo.catalogo.repository;

import cl.duoc.museo.catalogo.entity.Museo;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MuseoRepository extends JpaRepository<Museo, Integer> {
    List<Museo> findAllByOrderByNameAsc();
}
