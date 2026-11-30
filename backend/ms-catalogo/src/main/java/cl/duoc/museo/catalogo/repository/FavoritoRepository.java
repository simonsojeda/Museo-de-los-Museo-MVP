package cl.duoc.museo.catalogo.repository;

import cl.duoc.museo.catalogo.entity.Favorito;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface FavoritoRepository extends JpaRepository<Favorito, Integer> {
    List<Favorito> findAllByUserIdOrderByMuseumId(int userId);
    void deleteByUserIdAndMuseumId(int userId, int museumId);

    @Modifying
    @Query(value = """
        INSERT INTO favoritos (user_id, museum_id) VALUES (:userId, :museumId)
        ON DUPLICATE KEY UPDATE id = id
        """, nativeQuery = true)
    void insertIfMissing(int userId, int museumId);
}
