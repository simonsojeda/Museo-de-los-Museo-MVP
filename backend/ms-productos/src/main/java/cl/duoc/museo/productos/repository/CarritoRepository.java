package cl.duoc.museo.productos.repository;

import cl.duoc.museo.productos.entity.Carrito;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;

public interface CarritoRepository extends JpaRepository<Carrito, Integer> {
    @Modifying
    @Query(value = """
        INSERT INTO carritos (user_id) VALUES (:userId)
        ON DUPLICATE KEY UPDATE user_id = user_id
        """, nativeQuery = true)
    void createIfMissing(int userId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from Carrito c where c.userId = :userId")
    Carrito lockCart(int userId);
}
