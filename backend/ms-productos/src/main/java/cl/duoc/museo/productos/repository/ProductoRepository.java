package cl.duoc.museo.productos.repository;

import cl.duoc.museo.productos.entity.Producto;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.*;

public interface ProductoRepository extends JpaRepository<Producto, Integer> {
    List<Producto> findAllByActiveTrueAndDeletedFalseOrderByTitle();
    List<Producto> findAllByDeletedFalseOrderByTitle();
    Optional<Producto> findByIdAndActiveTrueAndDeletedFalse(int id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Producto p where p.id = :id and p.deleted = false")
    Optional<Producto> lockProduct(int id);
}
